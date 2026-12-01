package io.github.hyfsy.frame.core.route.shadow.database.mongodb;

import io.github.hyfsy.frame.common.enhance.*;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfigs;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.internal.MongoClientDelegate;
import com.mongodb.client.internal.OperationExecutor;

import java.util.List;

public class MongoClientEnhancer {

    public static Enhance getEnhance(ShadowDataSourceConfigs shadowDataSourceConfigs) {
        MongoClientEnhanceBehavior mongoClientEnhanceBehavior = new MongoClientEnhanceBehavior(shadowDataSourceConfigs);
        return new Enhance()
                .addEnhanceClass(new EnhanceClass(MongoClient.class) // old
                        .addEnhanceMethod(EnhanceMethod.CONSTRUCTOR, mongoClientEnhanceBehavior)
                )
                .addEnhanceClass(new EnhanceClass(com.mongodb.client.MongoClient.class) // new
                        .addEnhanceMethod(EnhanceMethod.CONSTRUCTOR, mongoClientEnhanceBehavior)
                )
                ;
    }

    private static class MongoClientEnhanceBehavior implements EnhanceBehavior {

        private ShadowDataSourceConfigs shadowDataSourceConfigs;

        public MongoClientEnhanceBehavior(ShadowDataSourceConfigs shadowDataSourceConfigs) {
            this.shadowDataSourceConfigs = shadowDataSourceConfigs;
        }

        @Override
        public Object invoke(Invocation invocation) throws Throwable {
            Object target = invocation.invoke();
            MongoClientDelegate delegate = Reflect.on(target).get("delegate");
            List<ServerAddress> hosts = delegate.getCluster().getSettings().getHosts();
            OperationExecutor operationExecutor = Reflect.on(delegate).get("operationExecutor");
            Reflect.on(delegate).set("operationExecutor", new ShadowOperationExecutor(operationExecutor, target, shadowDataSourceConfigs, hosts));
            return target;
        }
    }
}
