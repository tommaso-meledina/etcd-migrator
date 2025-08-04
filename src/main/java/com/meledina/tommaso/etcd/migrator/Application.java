package com.meledina.tommaso.etcd.migrator;

import ch.qos.logback.classic.Logger;
import com.meledina.tommaso.etcd.migrator.config.ApplicationConfig;
import com.meledina.tommaso.etcd.migrator.config.ConfigReader;
import com.meledina.tommaso.etcd.migrator.service.MigrationService;
import org.slf4j.LoggerFactory;

public class Application {

    private static final Logger logger = (Logger) LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) {
        try {
            ApplicationConfig applicationConfig = ConfigReader.read("application.properties");
            logger.info("### etcd Migrator v {} ####", applicationConfig.getVersion());
            logger.debug(applicationConfig.toString());
            logger.info("Invoking the MigrationService");
            MigrationService migrationService = new MigrationService(
                    applicationConfig.getSourceEtcdEndpoints(),
                    applicationConfig.getTargetEtcdEndpoints()
            );
            migrationService.migrate(applicationConfig.getKeysToBeMigrated(), applicationConfig.getNumberOfThreads());
        }
        catch (Exception e) {
            logger.error("Application execution failed: {}", e.getMessage(), e);
        }
    }
}
