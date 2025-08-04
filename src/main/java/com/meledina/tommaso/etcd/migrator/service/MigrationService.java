package com.meledina.tommaso.etcd.migrator.service;

import ch.qos.logback.classic.Logger;
import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.Client;
import io.etcd.jetcd.KV;
import io.etcd.jetcd.KeyValue;
import io.etcd.jetcd.kv.GetResponse;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

public class MigrationService {

    private static final Logger logger = (Logger) LoggerFactory.getLogger(MigrationService.class);
    private static final int EXECUTOR_SHUTDOWN_WAIT_TIME = 1;
    private static final TimeUnit EXECUTOR_SHUTDOWN_WAIT_TIME_UNIT = TimeUnit.MINUTES;

    private final String[] sourceInstanceEndpoint;
    private final String[] targetInstanceEndpoint;

    public MigrationService(String[] sourceInstanceEndpoint, String[] targetInstanceEndpoint) {
        this.sourceInstanceEndpoint=sourceInstanceEndpoint;
        this.targetInstanceEndpoint=targetInstanceEndpoint;
    }

    public void migrate(String[] keysToBeMigrated, int numberOfThreads) throws InterruptedException {
        try(
                Client sourceClient = Client.builder().endpoints(sourceInstanceEndpoint).build();
                Client targetClient = Client.builder().endpoints(targetInstanceEndpoint).build()) {
            logger.info("About to migrate {} keys", keysToBeMigrated.length);
            KV sourceKeyValueClient = sourceClient.getKVClient();
            KV targetKeyValueClient = targetClient.getKVClient();
            ExecutorService executorService = new ThreadPoolExecutor(
                    numberOfThreads,
                    numberOfThreads,
                    0,
                    TimeUnit.MILLISECONDS,
                    new LinkedBlockingQueue<>(keysToBeMigrated.length),
                    new ThreadPoolExecutor.CallerRunsPolicy()
            );
            for (String key : keysToBeMigrated) {
                if(executorService.isShutdown()) {
                    logger.error("executor service is unexpectedly shut down!");
                    throw new InterruptedException("ExecutorService is unexpectedly shut down!");
                }
                else if(executorService.isTerminated()) {
                    logger.error("executor service is unexpectedly terminated!");
                    throw new InterruptedException("ExecutorService is unexpectedly terminated!");
                }
                else {
                    logger.debug("Migrating property '{}'", key);
                    executorService.execute(()->migrateProperty(
                            key,
                            sourceKeyValueClient.get(ByteSequence.from(key.getBytes(StandardCharsets.UTF_8))),
                            targetKeyValueClient));
                }
            }

            executorService.shutdown();
            boolean terminated = executorService.awaitTermination(EXECUTOR_SHUTDOWN_WAIT_TIME, EXECUTOR_SHUTDOWN_WAIT_TIME_UNIT);
            logger.info("Executor {} correctly within time limit ({} {})", terminated ? "terminated" : "did not terminate", EXECUTOR_SHUTDOWN_WAIT_TIME, EXECUTOR_SHUTDOWN_WAIT_TIME_UNIT.name());
        } catch (Exception e) {
            logger.error("Migration operation failed: {}", e.getMessage());
            throw e;
        }
    }

    private void migrateProperty(String propertyKey, CompletableFuture<GetResponse> getResponseFuture, KV targetKeyValueClient) {
        GetResponse getResponse = null;
        try {
            getResponse = getResponseFuture.get();
        } catch (Exception e) {
            logger.warn("Issues finalizing GET operation for property '{}': {}", propertyKey, e.getMessage());
        }
        try {
            if (getResponse != null) {
                for (KeyValue k : getResponse.getKvs()) {
                    targetKeyValueClient.put(k.getKey(), k.getValue()).get();
                    logger.debug("PUT operation was successful for property '{}'", propertyKey);
                }
            }
        } catch (Exception e) {
            logger.warn("Issues executing PUT operation for property '{}': {}", propertyKey, e.getMessage());
        }
    }
}
