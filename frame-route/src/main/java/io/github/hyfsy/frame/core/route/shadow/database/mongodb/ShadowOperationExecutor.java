package io.github.hyfsy.frame.core.route.shadow.database.mongodb;

import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfig;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfigs;
import com.mongodb.ReadConcern;
import com.mongodb.ReadPreference;
import com.mongodb.ServerAddress;
import com.mongodb.client.ClientSession;
import com.mongodb.client.internal.OperationExecutor;
import com.mongodb.operation.ReadOperation;
import com.mongodb.operation.WriteOperation;

import java.util.List;
import java.util.Map;

public class ShadowOperationExecutor implements OperationExecutor {

    private OperationExecutor delegate;
    private Object mongoClient;
    private ShadowDataSourceConfigs shadowDataSourceConfigs;
    private List<ServerAddress> hosts;

    public ShadowOperationExecutor(OperationExecutor delegate, Object mongoClient, ShadowDataSourceConfigs shadowDataSourceConfigs, List<ServerAddress> hosts) {
        this.delegate = delegate;
        this.mongoClient = mongoClient;
        this.shadowDataSourceConfigs = shadowDataSourceConfigs;
        this.hosts = hosts;
    }

    @Override
    public <T> T execute(ReadOperation<T> operation, ReadPreference readPreference, ReadConcern readConcern) {
        operation = (ReadOperation<T>) OperationExecutorCache.shadowMongoNamespace(operation, getShadowDataSourceConfig());
        return getRealOperationExecutor(operation).execute(operation, readPreference, readConcern);
    }

    @Override
    public <T> T execute(WriteOperation<T> operation, ReadConcern readConcern) {
        operation = (WriteOperation<T>) OperationExecutorCache.shadowMongoNamespace(operation, getShadowDataSourceConfig());
        return getRealOperationExecutor(operation).execute(operation, readConcern);
    }

    @Override
    public <T> T execute(ReadOperation<T> operation, ReadPreference readPreference, ReadConcern readConcern, ClientSession session) {
        operation = (ReadOperation<T>) OperationExecutorCache.shadowMongoNamespace(operation, getShadowDataSourceConfig());
        return getRealOperationExecutor(operation).execute(operation, readPreference, readConcern, session);
    }

    @Override
    public <T> T execute(WriteOperation<T> operation, ReadConcern readConcern, ClientSession session) {
        operation = (WriteOperation<T>) OperationExecutorCache.shadowMongoNamespace(operation, getShadowDataSourceConfig());
        return getRealOperationExecutor(operation).execute(operation, readConcern, session);
    }

    private OperationExecutor getRealOperationExecutor(Object operation) {
        ShadowDataSourceConfig shadowDataSourceConfig = getShadowDataSourceConfig();
        if (shadowDataSourceConfig == null) {
            return delegate;
        }
        if (!shadowDataSourceConfig.isShadowDatabase()) {
            return delegate;
        }
        // OperationExecutor operationExecutor = OperationExecutorCache.getOperationExecutor(mongoClient, shadowDataSourceConfig, operation);
        OperationExecutor operationExecutor = OperationExecutorCache.getOperationExecutorV2(mongoClient, shadowDataSourceConfig);
        if (operationExecutor == null) {
            return delegate;
        }
        return operationExecutor;
    }

    private ShadowDataSourceConfig getShadowDataSourceConfig() {
        if (!shadowDataSourceConfigs.isEnabled()) {
            return null;
        }
        for (Map.Entry<String, ShadowDataSourceConfig> entry : shadowDataSourceConfigs.getShadowConfigMap().entrySet()) {
            String url = entry.getKey();
            for (ServerAddress host : hosts) {
                if (url.contains(host.toString())) {
                    return entry.getValue();
                }
            }
        }
        return null;
    }
}
