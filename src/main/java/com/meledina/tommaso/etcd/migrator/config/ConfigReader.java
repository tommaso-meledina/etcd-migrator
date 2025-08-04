package com.meledina.tommaso.etcd.migrator.config;

import ch.qos.logback.classic.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConfigReader {

    private static final String ENV_VARIABLE_PATTERN_STRING = "(\\$\\{)(.*)(\\})";
    private static final Pattern ENV_VARIABLE_PATTERN = Pattern.compile(ENV_VARIABLE_PATTERN_STRING);
    private static final Logger logger = (Logger) LoggerFactory.getLogger(ConfigReader.class);
    public static ApplicationConfig read(String configFileName) throws Exception {
        Properties properties = new Properties();
        try (InputStream inputStream = ConfigReader.class.getClassLoader().getResourceAsStream(configFileName)) {
            if(inputStream!=null) {
                properties.load(inputStream);
                return new ApplicationConfig(
                        getStringPropertyOrThrowIfAbsent(properties, ApplicationConfig.Keys.VERSION),
                        getStringPropertyOrThrowIfAbsent(properties, ApplicationConfig.Keys.SOURCE_ETCD_ENDPOINT).split(","),
                        getStringPropertyOrThrowIfAbsent(properties, ApplicationConfig.Keys.TARGET_ETCD_ENDPOINT).split(","),
                        getStringPropertyOrThrowIfAbsent(properties, ApplicationConfig.Keys.KEYS_TO_BE_MIGRATED).split(","),
                        getIntPropertyOrThrowIfAbsent(properties, ApplicationConfig.Keys.NUMBER_OF_THREADS));
            }
            else {
                throw new IOException(String.format("Could not read file %s", configFileName));
            }
        } catch (Exception e) {
            logger.error("Could not read configuration from file {}", configFileName, e);
            throw e;
        }
    }

    private static String getStringPropertyOrThrowIfAbsent(Properties properties, String propertyKey) throws Exception {
        Object propertyValue = properties.get(propertyKey);
        if(propertyValue!=null) {
            propertyValue= processEnvPropertyIfPresent(propertyValue);
            return (String)propertyValue;
        }
        else {
            throw new Exception(String.format("Missing property '%s'", propertyKey));
        }
    }

    private static int getIntPropertyOrThrowIfAbsent(Properties properties, String propertyKey) throws Exception {
        Object propertyValue = properties.get(propertyKey);
        if(propertyValue!=null) {
            propertyValue= processEnvPropertyIfPresent(propertyValue);
            return Integer.parseInt((String) propertyValue);
        }
        else {
            throw new Exception(String.format("Missing property '%s'", propertyKey));
        }
    }

    private static Object processEnvPropertyIfPresent(Object candidatePropertyValue) {
        if(candidatePropertyValue instanceof String) {
            Matcher matcher = ENV_VARIABLE_PATTERN.matcher((String)candidatePropertyValue);
            if(matcher.find()) {
                String variableKey = matcher.group(2);
                if(variableKey!=null && !variableKey.isEmpty()) {
                    logger.debug("Found env property '{}'", variableKey);
                    String systemPropertyByKey = System.getProperty(variableKey);
                    String envVariableByKey = System.getenv(variableKey);
                    if(systemPropertyByKey!=null && !systemPropertyByKey.isEmpty()) {
                        logger.debug("Found a system property by the name of '{}', returning its value", variableKey);
                        return systemPropertyByKey;
                    }
                    else if (envVariableByKey!=null && !envVariableByKey.isEmpty()) {
                        logger.debug("Found an env variable by the name of '{}', returning its value", variableKey);
                        return  envVariableByKey;
                    }
                    else {
                        return candidatePropertyValue;
                    }
                }
                else {
                    return candidatePropertyValue;
                }
            }
            else {
                return candidatePropertyValue;
            }
        }
        else {
            return candidatePropertyValue;
        }
    }
}
