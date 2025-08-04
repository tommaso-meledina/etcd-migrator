# etcd Migrator

The purpose of this batch application is to `get` a certain set of properties from a _source_ `etcd` instance, and `put`
those properties on a _target_ `etcd` instance.

## Local test

1. **Open two shell windows**

2. **In each shell, navigate to a dedicated test directory (it can be the same for both)**
    ```bash
    cd ~/dedicated/test/directory
    ```
 
3. **Within each shell, set the necessary environment variables so that the two `etcd` instances won't clash with each
other, e.g.**

   ```bash
   export INSTANCE_INDEX=1
   export ETCD_CLIENT_PORT=2379
   export ETCD_PEER_PORT=2380
   ```

   ```bash
   export INSTANCE_INDEX=2
   export ETCD_CLIENT_PORT=2389
   export ETCD_PEER_PORT=2390
   ```
   
4. **Within each shell, launch an `etcd` container**

   ```bash
   echo INSTANCE_INDEX=$INSTANCE_INDEX && \
   echo ETCD_CLIENT_PORT=$ETCD_CLIENT_PORT && \
   echo ETCD_PEER_PORT=$ETCD_PEER_PORT && \
   rm -rf ./etcd-data-$INSTANCE_INDEX.tmp && mkdir -p ./etcd-data-$INSTANCE_INDEX.tmp && \
   docker network rm etcd-instance-$INSTANCE_INDEX-nw || true && \
   docker network create etcd-instance-$INSTANCE_INDEX-nw && \
   docker rmi gcr.io/etcd-development/etcd:v3.5.10 || true && \
   docker run \
   --network etcd-instance-$INSTANCE_INDEX-nw \
   -p $ETCD_CLIENT_PORT:2379 \
   -p $ETCD_PEER_PORT:2380 \
   --mount type=bind,source=./etcd-data-$INSTANCE_INDEX.tmp,destination=/etcd-data \
   --name etcd-instance-$INSTANCE_INDEX \
   --rm \
   gcr.io/etcd-development/etcd:v3.5.10 \
   /usr/local/bin/etcd \
   --name instance-$INSTANCE_INDEX \
   --data-dir /etcd-data \
   --listen-client-urls http://0.0.0.0:2379 \
   --advertise-client-urls http://0.0.0.0:2379 \
   --listen-peer-urls http://0.0.0.0:2380 \
   --initial-advertise-peer-urls http://0.0.0.0:2380 \
   --initial-cluster instance-$INSTANCE_INDEX=http://0.0.0.0:2380 \
   --initial-cluster-token tkn$INSTANCE_INDEX \
   --initial-cluster-state new \
   --log-level info \
   --logger zap \
   --log-outputs stderr
   ```
   
5. **From a third shell window, verify that both instances are alive and healthy**

   ```bash
   docker exec etcd-instance-1 /usr/local/bin/etcdctl endpoint health
   127.0.0.1:2379 is healthy: successfully committed proposal: took = 1.435375ms

   docker exec etcd-instance-2 /usr/local/bin/etcdctl endpoint health
   127.0.0.1:2389 is healthy: successfully committed proposal: took = 1.435375ms
   ```
   
6. **From the third shell window, `put` a property in only one of the instances**

   ```bash
   docker exec etcd-instance-1 /usr/local/bin/etcdctl put foo bar
   ```
   
7. **From the third shell window, `get` the property you just `put` from both instances**

   ```bash
   docker exec etcd-instance-1 /usr/local/bin/etcdctl get foo
   foo
   bar
   
   docker exec etcd-instance-2 /usr/local/bin/etcdctl get foo
   
   ```
   it should only be present in one of the instances

8. **Run the `etcd-migrator` batch application**

   Make sure to set the correct values within the `application.properties` file:
 
   ```properties
    source.etcd.endpoints=http://localhost:2379
    target.etcd.endpoints=http://localhost:2389
    keys.to.be.migrated=foo
   ```

9. **Verify that the `foo` key has been migrated to the instance**

   ```bash
   docker exec etcd-instance-2 /usr/local/bin/etcdctl get foo
   foo
   bar
   ```