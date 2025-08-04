package com.meledina.tommaso.etcd.migrator.config;

import java.util.Arrays;

public class ApplicationConfig {
    private String version;
    private String[] sourceEtcdEndpoints;
    private String[] targetEtcdEndpoints;
    private String[] keysToBeMigrated;
    private int numberOfThreads;



    public ApplicationConfig(){}

    public ApplicationConfig(String version, String[] sourceEtcdEndpoints, String[] targetEtcdEndpoints, String[] keysToBeMigrated, int numberOfThreads) {
        this.version = version;
        this.sourceEtcdEndpoints = sourceEtcdEndpoints;
        this.targetEtcdEndpoints = targetEtcdEndpoints;
        this.keysToBeMigrated = keysToBeMigrated;
        this.numberOfThreads = numberOfThreads;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String[] getSourceEtcdEndpoints() {
        return sourceEtcdEndpoints;
    }

    public void setSourceEtcdEndpoints(String[] sourceEtcdEndpoints) {
        this.sourceEtcdEndpoints = sourceEtcdEndpoints;
    }

    public String[] getTargetEtcdEndpoints() {
        return targetEtcdEndpoints;
    }

    public void setTargetEtcdEndpoints(String[] targetEtcdEndpoints) {
        this.targetEtcdEndpoints = targetEtcdEndpoints;
    }

    public String[] getKeysToBeMigrated() {
        return keysToBeMigrated;
    }

    public void setKeysToBeMigrated(String[] keysToBeMigrated) {
        this.keysToBeMigrated = keysToBeMigrated;
    }

    public int getNumberOfThreads() {
        return numberOfThreads;
    }

    public void setNumberOfThreads(int numberOfThreads) {
        this.numberOfThreads = numberOfThreads;
    }

    @Override
    public String toString() {
        return "ApplicationConfig{" +
                "version='" + version + '\'' +
                ", sourceEtcdEndpoints=" + Arrays.toString(sourceEtcdEndpoints) +
                ", targetEtcdEndpoints=" + Arrays.toString(targetEtcdEndpoints) +
                ", keysToBeMigrated=" + Arrays.toString(keysToBeMigrated) +
                ", numberOfThreads=" + numberOfThreads +
                '}';
    }

    public static class Keys {
        public static final String VERSION = "version";
        public static final String SOURCE_ETCD_ENDPOINT = "source.etcd.endpoints";
        public static final String TARGET_ETCD_ENDPOINT = "target.etcd.endpoints";
        public static final String KEYS_TO_BE_MIGRATED = "keys.to.be.migrated";
        public static final String NUMBER_OF_THREADS = "threads.number";
    }
}
