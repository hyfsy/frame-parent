package io.github.hyfsy.frame.core.route.shadow.database.mongodb;

import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfig;
import com.mongodb.MongoNamespace;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.internal.OperationExecutor;
import com.mongodb.operation.*;
import org.bson.Document;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OperationExecutorCache {

    private static final Map<String, OperationExecutor> operationExecutorCache = new ConcurrentHashMap<>();

    private static final Map<Class<?>, MongoNamespaceAccessor> mongoNamespaceAccessorMap = new HashMap<>();

    public static OperationExecutor getOperationExecutorV2(Object target, ShadowDataSourceConfig shadowDataSourceConfig) {
        Object mongoClient = MongoClientCache.getMongoClient(target, shadowDataSourceConfig);
        return Reflect.on(mongoClient).getR("delegate").get("operationExecutor");
    }

    public static OperationExecutor getOperationExecutor(Object target, ShadowDataSourceConfig shadowDataSourceConfig, Object operation) {
        Object mongoClient = MongoClientCache.getMongoClient(target, shadowDataSourceConfig);
        MongoNamespaceAccessor mongoNamespaceAccessor = getMongoNamespaceAccessor(operation);
        if (mongoNamespaceAccessor == null) {
            return null;
        }
        MongoNamespace mongoNamespace = mongoNamespaceAccessor.getMongoNamespace(operation);
        if (mongoNamespace == null) {
            return null;
        }
        MongoNamespace shadowMongoNamespace = getShadowMongoNamespace(operation, shadowDataSourceConfig);
        if (shadowMongoNamespace == null) {
            return null;
        }
        String key = mongoNamespace.getFullName();
        String databaseName = shadowMongoNamespace.getDatabaseName();
        String collectionName = shadowMongoNamespace.getCollectionName();
        operationExecutorCache.computeIfAbsent(key, k -> {
            MongoDatabase mongoDatabase = Reflect.on(mongoClient).call("getDatabase", databaseName).get();
            MongoCollection<Document> collection = mongoDatabase.getCollection(collectionName);
            return Reflect.on(collection).get("executor");
        });
        return operationExecutorCache.get(key);
    }

    public static Object shadowMongoNamespace(Object operation, ShadowDataSourceConfig shadowDataSourceConfig) {
        if (shadowDataSourceConfig == null) {
            return operation;
        }
        MongoNamespace shadowMongoNamespace = getShadowMongoNamespace(operation, shadowDataSourceConfig);
        if (shadowMongoNamespace == null) {
            return operation;
        }
        MongoNamespaceAccessor mongoNamespaceAccessor = getMongoNamespaceAccessor(operation);
        if (mongoNamespaceAccessor == null) {
            return null;
        }
        mongoNamespaceAccessor.setMongoNamespace(operation, shadowMongoNamespace);
        return operation;
    }

    private static MongoNamespace getShadowMongoNamespace(Object operation, ShadowDataSourceConfig shadowDataSourceConfig) {
        MongoNamespaceAccessor mongoNamespaceAccessor = getMongoNamespaceAccessor(operation);
        if (mongoNamespaceAccessor == null) {
            return null;
        }
        MongoNamespace mongoNamespace = mongoNamespaceAccessor.getMongoNamespace(operation);
        if (mongoNamespace == null) {
            return null;
        }

        String databaseName = mongoNamespace.getDatabaseName();
        String collectionName = mongoNamespace.getCollectionName();
        if (shadowDataSourceConfig.isShadowTable()) {
            collectionName = getShadowCollectionName(collectionName, shadowDataSourceConfig);
        }
        else {
            if (shadowDataSourceConfig.isShadowDatabaseWithShadowTable()) {
                collectionName = getShadowCollectionName(collectionName, shadowDataSourceConfig);
            }
            databaseName = getShadowDatabase(shadowDataSourceConfig);
        }
        MongoNamespace shadowMongoNamespace = new MongoNamespace(databaseName, collectionName);
        return shadowMongoNamespace;
    }

    private static MongoNamespaceAccessor getMongoNamespaceAccessor(Object operation) {
        MongoNamespaceAccessor mongoNamespaceAccessor = mongoNamespaceAccessorMap.get(operation.getClass());
        if (mongoNamespaceAccessor == null) {
            // return DefaultMongoNamespaceAccessor.INSTANCE;
            return null;
        }
        return mongoNamespaceAccessor;
    }

    private static String getShadowCollectionName(String collectionName, ShadowDataSourceConfig shadowDataSourceConfig) {
        for (Map.Entry<String, String> entry : shadowDataSourceConfig.getShadowTables().entrySet()) {
            if (entry.getKey().equalsIgnoreCase(collectionName)) {
                return entry.getValue();
            }
        }
        return addShadowPrefix(collectionName, shadowDataSourceConfig.getShadowPrefix());
    }

    private static String getShadowDatabase(ShadowDataSourceConfig shadowDataSourceConfig) {
        String shadowUrl = shadowDataSourceConfig.getShadowUrl();
        String[] split = shadowUrl.split("/");
        String temp = split[split.length - 1];
        temp = temp.split("\\?")[0];
        return temp;
    }

    private static String addShadowPrefix(String value, String prefix) {
        if (prefix == null) {
            prefix = ShadowConstants.PREFIX; // DEFAULT
        }
        return prefix + value;
    }

    static {
        mongoNamespaceAccessorMap.put(Reflect.on("com.mongodb.operation.AggregateExplainOperation").type(), new ReflectMongoNamespaceAccessor(true));
        mongoNamespaceAccessorMap.put(CommandReadOperation.class, new ReflectMongoNamespaceAccessor(true) {
            @Override
            public MongoNamespace getMongoNamespace(Object operation) {
                String databaseName = Reflect.on(operation).get("databaseName");
                return new MongoNamespace(databaseName, "SHADOW");
            }

            @Override
            public void setMongoNamespace(Object operation, MongoNamespace namespace) {
                Reflect.on(operation).set("databaseName", namespace.getDatabaseName());
            }
        });
        mongoNamespaceAccessorMap.put(Reflect.on("com.mongodb.client.internal.MapReduceIterableImpl$WrappedMapReduceReadOperation").type(), new ReflectMongoNamespaceAccessor(true) {
            @Override
            public MongoNamespace getMongoNamespace(Object operation) {
                operation = Reflect.on(operation).get("operation");
                return super.getMongoNamespace(operation);
            }

            @Override
            public void setMongoNamespace(Object operation, MongoNamespace namespace) {
                operation = Reflect.on(operation).get("operation");
                super.setMongoNamespace(operation, namespace);
            }
        });
        mongoNamespaceAccessorMap.put(AggregateOperation.class, new ReflectMongoNamespaceAccessor(true) {
            @Override
            public MongoNamespace getMongoNamespace(Object operation) {
                operation = Reflect.on(operation).get("wrapped");
                return super.getMongoNamespace(operation);
            }

            @Override
            public void setMongoNamespace(Object operation, MongoNamespace namespace) {
                operation = Reflect.on(operation).get("wrapped");
                super.setMongoNamespace(operation, namespace);
            }
        });
        mongoNamespaceAccessorMap.put(Reflect.on("com.mongodb.operation.AggregateOperationImpl").type(), new ReflectMongoNamespaceAccessor(true));
        mongoNamespaceAccessorMap.put(CountOperation.class, new ReflectMongoNamespaceAccessor(true));
        mongoNamespaceAccessorMap.put(UserExistsOperation.class, new ReflectMongoNamespaceAccessor(true) {
            @Override
            public MongoNamespace getMongoNamespace(Object operation) {
                String databaseName = Reflect.on(operation).get("databaseName");
                return new MongoNamespace(databaseName, "SHADOW");
            }

            @Override
            public void setMongoNamespace(Object operation, MongoNamespace namespace) {
                Reflect.on(operation).set("databaseName", namespace.getDatabaseName());
            }
        });
        mongoNamespaceAccessorMap.put(FindOperation.class, new ReflectMongoNamespaceAccessor(true));
        mongoNamespaceAccessorMap.put(GroupOperation.class, new ReflectMongoNamespaceAccessor(true));
        mongoNamespaceAccessorMap.put(MapReduceWithInlineResultsOperation.class, new ReflectMongoNamespaceAccessor(true));
        mongoNamespaceAccessorMap.put(ListCollectionsOperation.class, new ReflectMongoNamespaceAccessor(true) {
            @Override
            public MongoNamespace getMongoNamespace(Object operation) {
                String databaseName = Reflect.on(operation).get("databaseName");
                return new MongoNamespace(databaseName, "SHADOW");
            }

            @Override
            public void setMongoNamespace(Object operation, MongoNamespace namespace) {
                Reflect.on(operation).set("databaseName", namespace.getDatabaseName());
            }
        });
        mongoNamespaceAccessorMap.put(ChangeStreamOperation.class, new ReflectMongoNamespaceAccessor(true) {
            @Override
            public MongoNamespace getMongoNamespace(Object operation) {
                operation = Reflect.on(operation).get("wrapped");
                return super.getMongoNamespace(operation);
            }

            @Override
            public void setMongoNamespace(Object operation, MongoNamespace namespace) {
                operation = Reflect.on(operation).get("wrapped");
                super.setMongoNamespace(operation, namespace);
            }
        });
        mongoNamespaceAccessorMap.put(ListIndexesOperation.class, new ReflectMongoNamespaceAccessor(true));
        mongoNamespaceAccessorMap.put(ParallelCollectionScanOperation.class, new ReflectMongoNamespaceAccessor(true));
        mongoNamespaceAccessorMap.put(DistinctOperation.class, new ReflectMongoNamespaceAccessor(true));
        mongoNamespaceAccessorMap.put(CurrentOpOperation.class, null);
        mongoNamespaceAccessorMap.put(Reflect.on("com.mongodb.operation.FindOperation$4").type(), null);
        mongoNamespaceAccessorMap.put(Reflect.on("com.mongodb.operation.FindOperation$5").type(), null);
        mongoNamespaceAccessorMap.put(CommandWriteOperation.class, new ReflectMongoNamespaceAccessor(false) {
            @Override
            public MongoNamespace getMongoNamespace(Object operation) {
                String databaseName = Reflect.on(operation).get("databaseName");
                return new MongoNamespace(databaseName, "SHADOW");
            }

            @Override
            public void setMongoNamespace(Object operation, MongoNamespace namespace) {
                Reflect.on(operation).set("databaseName", namespace.getDatabaseName());
            }
        });
        mongoNamespaceAccessorMap.put(CreateCollectionOperation.class, new ReflectMongoNamespaceAccessor(false) {
            @Override
            public MongoNamespace getMongoNamespace(Object operation) {
                String databaseName = Reflect.on(operation).get("databaseName");
                String collectionName = Reflect.on(operation).get("collectionName");
                return new MongoNamespace(databaseName, collectionName);
            }

            @Override
            public void setMongoNamespace(Object operation, MongoNamespace namespace) {
                Reflect.on(operation).set("databaseName", namespace.getDatabaseName());
                Reflect.on(operation).set("collectionName", namespace.getCollectionName());
            }
        });
        mongoNamespaceAccessorMap.put(DropDatabaseOperation.class, new ReflectMongoNamespaceAccessor(false) {
            @Override
            public MongoNamespace getMongoNamespace(Object operation) {
                String databaseName = Reflect.on(operation).get("databaseName");
                return new MongoNamespace(databaseName, "SHADOW");
            }

            @Override
            public void setMongoNamespace(Object operation, MongoNamespace namespace) {
                Reflect.on(operation).set("databaseName", namespace.getDatabaseName());
            }
        });
        mongoNamespaceAccessorMap.put(MapReduceToCollectionOperation.class, new ReflectMongoNamespaceAccessor(false));
        mongoNamespaceAccessorMap.put(MixedBulkWriteOperation.class, new ReflectMongoNamespaceAccessor(false));
        mongoNamespaceAccessorMap.put(UpdateOperation.class, new ReflectMongoNamespaceAccessor(false));
        mongoNamespaceAccessorMap.put(DeleteOperation.class, new ReflectMongoNamespaceAccessor(false));
        mongoNamespaceAccessorMap.put(InsertOperation.class, new ReflectMongoNamespaceAccessor(false));
        mongoNamespaceAccessorMap.put(DropUserOperation.class, new ReflectMongoNamespaceAccessor(false) {
            @Override
            public MongoNamespace getMongoNamespace(Object operation) {
                String databaseName = Reflect.on(operation).get("databaseName");
                return new MongoNamespace(databaseName, "SHADOW");
            }

            @Override
            public void setMongoNamespace(Object operation, MongoNamespace namespace) {
                Reflect.on(operation).set("databaseName", namespace.getDatabaseName());
            }
        });
        mongoNamespaceAccessorMap.put(FindAndUpdateOperation.class, new ReflectMongoNamespaceAccessor(false));
        mongoNamespaceAccessorMap.put(FindAndReplaceOperation.class, new ReflectMongoNamespaceAccessor(false));
        mongoNamespaceAccessorMap.put(FindAndDeleteOperation.class, new ReflectMongoNamespaceAccessor(false));
        mongoNamespaceAccessorMap.put(UpdateUserOperation.class, null);
        mongoNamespaceAccessorMap.put(DropIndexOperation.class, new ReflectMongoNamespaceAccessor(false));
        mongoNamespaceAccessorMap.put(CommitTransactionOperation.class, null);
        mongoNamespaceAccessorMap.put(AbortTransactionOperation.class, null);
        mongoNamespaceAccessorMap.put(RenameCollectionOperation.class, new ReflectMongoNamespaceAccessor(false) {
            public static final String TEMPLATE_KEY = "${TEMPLATE}";
            @Override
            public MongoNamespace getMongoNamespace(Object operation) {
                return new MongoNamespace(TEMPLATE_KEY, TEMPLATE_KEY);
            }

            @Override
            public void setMongoNamespace(Object operation, MongoNamespace namespace) {
                MongoNamespace originalNamespace = Reflect.on(operation).get("originalNamespace");
                MongoNamespace newNamespace = Reflect.on(operation).get("newNamespace");
                String shadowOriginalDatabaseName = namespace.getDatabaseName().replace(TEMPLATE_KEY, originalNamespace.getDatabaseName());
                String shadowOriginalCollectionName = namespace.getCollectionName().replace(TEMPLATE_KEY, originalNamespace.getCollectionName());
                String shadowNewDatabaseName = namespace.getDatabaseName().replace(TEMPLATE_KEY, newNamespace.getDatabaseName());
                String shadowNewCollectionName = namespace.getCollectionName().replace(TEMPLATE_KEY, newNamespace.getCollectionName());
                MongoNamespace shadowOriginalMongoNamespace = new MongoNamespace(shadowOriginalDatabaseName, shadowOriginalCollectionName);
                MongoNamespace shadowNewMongoNamespace = new MongoNamespace(shadowNewDatabaseName, shadowNewCollectionName);
                Reflect.on(operation).set("originalNamespace", shadowOriginalMongoNamespace);
                Reflect.on(operation).set("newNamespace", shadowNewMongoNamespace);
            }
        });
        mongoNamespaceAccessorMap.put(DropCollectionOperation.class, new ReflectMongoNamespaceAccessor(false));
        mongoNamespaceAccessorMap.put(FsyncUnlockOperation.class, null);
        mongoNamespaceAccessorMap.put(CreateUserOperation.class, null);
        mongoNamespaceAccessorMap.put(AggregateToCollectionOperation.class, new ReflectMongoNamespaceAccessor(false));
        mongoNamespaceAccessorMap.put(CreateIndexesOperation.class, new ReflectMongoNamespaceAccessor(false));
        mongoNamespaceAccessorMap.put(CreateViewOperation.class, new ReflectMongoNamespaceAccessor(false) {
            @Override
            public MongoNamespace getMongoNamespace(Object operation) {
                String databaseName = Reflect.on(operation).get("databaseName");
                return new MongoNamespace(databaseName, "SHADOW");
            }

            @Override
            public void setMongoNamespace(Object operation, MongoNamespace namespace) {
                Reflect.on(operation).set("databaseName", namespace.getDatabaseName());
            }
        });

    }

    private static interface MongoNamespaceAccessor {
        boolean isRead(Object operation);
        MongoNamespace getMongoNamespace(Object operation);
        void setMongoNamespace(Object operation, MongoNamespace namespace);
    }

    private static class DefaultMongoNamespaceAccessor implements MongoNamespaceAccessor {

        public static MongoNamespaceAccessor INSTANCE = new DefaultMongoNamespaceAccessor();

        @Override
        public boolean isRead(Object operation) {
            throw new UnsupportedOperationException(operation.getClass().getName());
        }

        @Override
        public MongoNamespace getMongoNamespace(Object operation) {
            throw new UnsupportedOperationException(operation.getClass().getName());
        }

        @Override
        public void setMongoNamespace(Object operation, MongoNamespace namespace) {
            throw new UnsupportedOperationException(operation.getClass().getName());
        }
    }

    private static class ReflectMongoNamespaceAccessor implements MongoNamespaceAccessor {

        public boolean isRead;

        public ReflectMongoNamespaceAccessor(boolean isRead) {
            this.isRead = isRead;
        }

        @Override
        public boolean isRead(Object operation) {
            return isRead;
        }

        @Override
        public MongoNamespace getMongoNamespace(Object operation) {
            return Reflect.on(operation).get("namespace");
        }

        @Override
        public void setMongoNamespace(Object operation, MongoNamespace namespace) {
            Reflect.on(operation).set("namespace", namespace);
        }
    }

}
