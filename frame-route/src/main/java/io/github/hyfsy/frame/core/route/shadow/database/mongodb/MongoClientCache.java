package io.github.hyfsy.frame.core.route.shadow.database.mongodb;

import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfig;
import com.mongodb.*;
import com.mongodb.client.internal.MongoClientImpl;
import com.mongodb.client.internal.OperationExecutor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MongoClientCache {

    private static final Map<Object, Object> mongoClientCache = new ConcurrentHashMap<>();

    public static Object getMongoClient(Object target, ShadowDataSourceConfig shadowDataSourceConfig) {
        mongoClientCache.computeIfAbsent(target, k -> createMongoClient(k, shadowDataSourceConfig));
        return mongoClientCache.get(target);
    }

    private static Object createMongoClient(Object target, ShadowDataSourceConfig shadowDataSourceConfig) {
        if (target instanceof MongoClient) {
            MongoClientOptions options = Reflect.on(target).get("options");
            MongoClientOptions.Builder shadowOptionsBuilder = MongoClientOptions.builder(options);
            // 只支持url包含用户名密码等信息
            return new MongoClient(new MongoClientURI(shadowDataSourceConfig.getShadowUrl(), shadowOptionsBuilder));
        }
        else if (target instanceof com.mongodb.client.MongoClient) {
            MongoClientSettings settings = Reflect.on(target).get("settings");
            OperationExecutor operationExecutor = Reflect.on(target).getR("delegate").get("operationExecutor");
            if (operationExecutor instanceof ShadowOperationExecutor) {
                operationExecutor = Reflect.on(operationExecutor).get("delegate");
            }
            MongoDriverInformation mongoDriverInformation = Reflect.on(target).getR("delegate").getR("cluster").getR("serverFactory").get("mongoDriverInformation");
            com.mongodb.client.MongoClient mongoClient = new MongoClientImpl(MongoClientSettings.builder(settings).applyConnectionString(new ConnectionString(shadowDataSourceConfig.getShadowUrl())).build(), mongoDriverInformation);
            Reflect.on(mongoClient).getR("delegate").set("operationExecutor", operationExecutor);
            return mongoClient;
        }
        throw new UnsupportedOperationException(target.getClass().getName());
    }
}
