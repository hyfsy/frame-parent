package io.github.hyfsy.frame.core.route.shadow.cache.redis.redisson;

import io.github.hyfsy.frame.common.enhance.Enhance;
import io.github.hyfsy.frame.common.enhance.EnhanceBehavior;
import io.github.hyfsy.frame.common.enhance.EnhanceClass;
import io.github.hyfsy.frame.common.enhance.Invocation;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.redisson.RedissonShadowRedisConnectionFactoryProxy;
import io.github.hyfsy.frame.core.route.spring.ProxyUtils;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowInfoSupplier;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;
import org.redisson.*;
import org.redisson.api.*;
import org.redisson.api.listener.MessageListener;
import org.redisson.api.listener.PatternMessageListener;
import org.redisson.api.listener.PatternStatusListener;
import org.redisson.api.listener.StatusListener;
import org.redisson.api.mapreduce.RMapReduceExecutor;
import org.redisson.client.codec.Codec;
import org.redisson.client.codec.LongCodec;
import org.redisson.client.codec.StringCodec;
import org.redisson.command.CommandAsyncExecutor;
import org.redisson.config.Config;
import org.redisson.misc.RedissonPromise;
import org.slf4j.Logger;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 *
 */
public class RedissonClientEnhancer {

    public static Enhance getEnhance(ShadowRedisConfigs shadowRedisConfigs) {
        // 对象作为成员变量的形式缓存着，这种方式就会有问题，暂时不考虑，开发者用的时候不能编写这种形式的代码
        ShadowNameEnhanceBehavior shadowNameEnhanceBehavior = new ShadowNameEnhanceBehavior(shadowRedisConfigs);
        EnhanceClass enhanceClass1 = new EnhanceClass(RedissonClient.class)
                .addEnhanceMethod("getStream", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getRateLimiter", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getBinaryStream", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getGeo", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getSetCache", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getMapCache", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getBucket", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getBuckets", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getHyperLogLog", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getList", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getListMultimap", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getListMultimapCache", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getLocalCachedMap", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getMap", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getSetMultimap", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getSetMultimapCache", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getSemaphore", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getPermitExpirableSemaphore", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getLock", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getMultiLock", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getRedLock", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getFairLock", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getReadWriteLock", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getSet", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getSortedSet", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getScoredSortedSet", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getLexSortedSet", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getTopic", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getPatternTopic", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getQueue", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getDelayedQueue", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getRingBuffer", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getPriorityQueue", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getPriorityBlockingQueue", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getPriorityBlockingDeque", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getPriorityDeque", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getBlockingQueue", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getBoundedBlockingQueue", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getDeque", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getBlockingDeque", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getAtomicLong", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getAtomicDouble", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getLongAdder", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getDoubleAdder", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getCountDownLatch", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getBitSet", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getBloomFilter", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getScript", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getExecutorService", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getRemoteService", shadowNameEnhanceBehavior)
                .addEnhanceMethod("createTransaction", shadowNameEnhanceBehavior)
                .addEnhanceMethod("createBatch", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getKeys", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getLiveObjectService", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getConfig", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getNodesGroup", shadowNameEnhanceBehavior)
                .addEnhanceMethod("getClusterNodesGroup", shadowNameEnhanceBehavior)
                ;

        EnhanceClass enhanceClass2 = new EnhanceClass(RedissonReactiveClient.class);
        EnhanceClass enhanceClass3 = new EnhanceClass(RedissonRxClient.class);
        enhanceClass2.setEnhanceMethods(enhanceClass1.getEnhanceMethods());
        enhanceClass3.setEnhanceMethods(enhanceClass1.getEnhanceMethods());
        return new Enhance()
                .addEnhanceClass(enhanceClass1)
                .addEnhanceClass(enhanceClass2)
                .addEnhanceClass(enhanceClass3)
        ;

    }

    private static class ShadowNameEnhanceBehavior implements EnhanceBehavior {

        private final ShadowRedisConfigs shadowRedisConfigs;

        public ShadowNameEnhanceBehavior(ShadowRedisConfigs shadowRedisConfigs) {
            this.shadowRedisConfigs = shadowRedisConfigs;
        }

        @Override
        public Object invoke(Invocation invocation) throws Throwable {
            if (!shadowRedisConfigs.isEnabled()) {
                return invocation.invoke();
            }
            // shadow db
            if (shadowRedisConfigs.isShadowRedisServer()) {
                Object target = invocation.getTarget();
                Object shadowClient = getShadowClient(target, shadowRedisConfigs);
                return Reflect.on(shadowClient).call(invocation.getBehavior().getName(), invocation.getArgs()).get();
            }
            // shadow key
            Object[] args = invocation.getArgs();
            if (args != null && args.length > 0) {
                Object arg = args[0];
                if (arg instanceof String) {
                    String name = (String) arg;
                    args[0] = RedissonShadowTable.shadow(name);
                }
            }

            // shadow ttl, 参数有ttl，特殊处理
            if (invocation.getBehavior().getName().equals("getLocalCachedMap")) {
                long shadowMillisTTL = ShadowInfoSupplier.getShadowMillisTTL();
                if (shadowMillisTTL != -1) {
                    if (args.length == 2 && args[1] instanceof LocalCachedMapOptions) {
                        LocalCachedMapOptions<?, ?> arg = (LocalCachedMapOptions<?, ?>) args[1];
                        args[1] = RedissonShadowTable.shadowTTL(arg, shadowMillisTTL);
                    } else if (args.length == 3 && args[2] instanceof LocalCachedMapOptions) {
                        LocalCachedMapOptions<?, ?> arg = (LocalCachedMapOptions<?, ?>) args[2];
                        args[2] = RedissonShadowTable.shadowTTL(arg, shadowMillisTTL);
                    }
                }
            }

            Object invoke = invocation.invoke();

            // 修复redisson引用
            fixRedissonReference(invoke, invocation.getTarget());

            Class<?> returnType = invocation.getBehavior().getReturnType();
            boolean notInterested = returnType == Void.class || returnType == boolean.class
            || returnType == Config.class || returnType == NodesGroup.class
            || returnType == ClusterNodesGroup.class;
            if (!notInterested) {
                invoke = createShadowObjectProxy(invoke);
            }
            return invoke;
        }
    }

    private static void fixRedissonReference(Object result, Object target) {

        // 只有redisson对象需要修复，其他两个客户端没有对应的功能，无需设置
        if (!(target instanceof RedissonClient)) {
            return;
        }

        // 修复redisson引用
        if (RedissonTypeMapper.is(result, RList.class) // RedissonList
                || RedissonTypeMapper.is(result, RSetCache.class) // RedissonSetCache
                || RedissonTypeMapper.is(result, RMap.class) // RedissonMap
                || RedissonTypeMapper.is(result, RSet.class) // RedissonSet
                || RedissonTypeMapper.is(result, RScheduledExecutorService.class) // RedissonExecutorService
                || RedissonTypeMapper.is(result, RSortedSet.class) // RedissonSortedSet
                || RedissonTypeMapper.is(result, RScoredSortedSet.class) // RedissonScoredSortedSet
                || RedissonTypeMapper.is(result, RBlockingDeque.class) // RedissonBlockingDeque
                || RedissonTypeMapper.is(result, RedissonBaseAdder.class) // RedissonBaseAdder
                || RedissonTypeMapper.is(result, RLiveObjectService.class) // RedissonLiveObjectService
                || RedissonTypeMapper.is(result, RPriorityQueue.class) // RedissonPriorityQueue
                || RedissonTypeMapper.is(result, RPriorityBlockingDeque.class) // RedissonPriorityBlockingDeque
        ) {

            Object originReturnObj = result;

            // // ProxyBuilder for rx and reactive
            // if (Proxy.isProxyClass(result.getClass())) {
            //     InvocationHandler invocationHandler = Proxy.getInvocationHandler(result);
            //     Object instance = Reflect.on(invocationHandler).getSilence("val$instance");
            //     if (instance != null) {
            //         originReturnObj = instance;
            //     }
            // }

            Reflect.on(originReturnObj).set("redisson", target);

            if (RedissonTypeMapper.is(originReturnObj, RScheduledExecutorService.class)) { // RedissonExecutorService
                // terminationTopic = redisson.getTopic(objectName + ":termination-topic", LongCodec.INSTANCE);
                // workersTopic = redisson.getTopic(workersChannelName);
                Reflect reflect = Reflect.on(originReturnObj);
                String requestQueueName = reflect.get("requestQueueName");
                String workersChannelName = reflect.get("workersChannelName");
                reflect.set("terminationTopic", Reflect.on(target).call("getTopic", requestQueueName + ":termination-topic", LongCodec.INSTANCE).get());
                reflect.set("workersTopic", Reflect.on(target).call("getTopic", workersChannelName).get());
            }
            if (RedissonTypeMapper.is(originReturnObj, RSortedSet.class)) { // RedissonSortedSet
                // comparatorHolder = redisson.getBucket(getComparatorKeyName(), StringCodec.INSTANCE);
                // lock = redisson.getLock("redisson_sortedset_lock:{" + getName() + "}");
                // list = (RedissonList<V>) redisson.getList(getName());
                Reflect reflect = Reflect.on(originReturnObj);
                String comparatorKeyName = reflect.call("getComparatorKeyName").get();
                reflect.set("comparatorHolder", Reflect.on(target).call("getBucket", comparatorKeyName, StringCodec.INSTANCE).get());
                String name = reflect.call("getName").get();
                reflect.set("lock", Reflect.on(target).call("getLock", "redisson_sortedset_lock:{" + name + "}", StringCodec.INSTANCE).get());
                reflect.set("list", Reflect.on(target).call("getList", name).get());
            }
            if (RedissonTypeMapper.is(originReturnObj, RBlockingDeque.class)) { // RedissonBlockingDeque
                // blockingQueue = new RedissonBlockingQueue<V>(codec, commandExecutor, name, redisson);
                Reflect reflect = Reflect.on(originReturnObj);
                Object redissonBlockingQueue = reflect.get("blockingQueue");
                Codec codec = Reflect.on(redissonBlockingQueue).get("codec");
                CommandAsyncExecutor commandExecutor = Reflect.on(redissonBlockingQueue).get("commandExecutor");
                String name = Reflect.on(redissonBlockingQueue).get("name");
                RedissonBlockingQueue<Object> objects = new RedissonBlockingQueue<>(codec, commandExecutor, name, null);
                reflect.set("blockingQueue", objects);
                Reflect.on(originReturnObj).set("redisson", target);
            }
            if (RedissonTypeMapper.is(originReturnObj, RedissonBaseAdder.class)) {
                // topic = redisson.getTopic(suffixName(getName(), "topic"), LongCodec.INSTANCE);
                // semaphore = redisson.getSemaphore(suffixName(getName(), "semaphore"));
                // listenerId = topic.addListener(Long.class, new MessageListener<Long>() {
                //
                //     @Override
                //     public void onMessage(CharSequence channel, Long msg) {
                //         if (msg == SUM_MSG) {
                //             RFuture<T> addAndGetFuture = addAndGetAsync();
                //             addAndGetFuture.onComplete((res, e) -> {
                //                 if (e != null) {
                //                     log.error("Can't increase sum", e);
                //                     return;
                //                 }
                //
                //                 semaphore.releaseAsync().onComplete((r, ex) -> {
                //                     if (ex != null) {
                //                         log.error("Can't release semaphore", ex);
                //                         return;
                //                     }
                //                 });
                //             });
                //         }
                //
                //         if (msg == CLEAR_MSG) {
                //             doReset();
                //             semaphore.releaseAsync().onComplete((res, e) -> {
                //                 if (e != null) {
                //                     log.error("Can't release semaphore", e);
                //                 }
                //             });
                //         }
                //     }
                //
                // });
                Reflect reflect = Reflect.on(originReturnObj);
                String name = reflect.call("getName").get();
                String topicName = reflect.call("suffixName", name, "topic").get();
                Object topic = Reflect.on(target).call("getTopic", topicName, LongCodec.INSTANCE).get();
                reflect.set("topic", topic);
                String semaphoreName = reflect.call("suffixName", name, "semaphore").get();
                RSemaphore semaphore = Reflect.on(target).call("getSemaphore", semaphoreName).get();
                reflect.set("semaphore", semaphore);
                reflect.set("listenerId", Reflect.on(topic).call("addListener", Long.class, new MessageListener<Long>() {
                    @Override
                    public void onMessage(CharSequence channel, Long msg) {
                        if (msg == reflect.get("SUM_MSG")) {
                            RFuture<?> addAndGetFuture = reflect.call("addAndGetAsync").get();
                            addAndGetFuture.onComplete((res, e) -> {
                                if (e != null) {
                                    Logger log = reflect.get("log");
                                    log.error("Can't increase sum", e);
                                    return;
                                }

                                semaphore.releaseAsync().onComplete((r, ex) -> {
                                    if (ex != null) {
                                        Logger log = reflect.get("log");
                                        log.error("Can't release semaphore", ex);
                                        return;
                                    }
                                });
                            });
                        }

                        if (msg == reflect.get("CLEAR_MSG")) {
                            reflect.call("doReset");
                            semaphore.releaseAsync().onComplete((res, e) -> {
                                if (e != null) {
                                    Logger log = reflect.get("log");
                                    log.error("Can't release semaphore", e);
                                }
                            });
                        }
                    }
                }).get());
            }
            if (RedissonTypeMapper.is(originReturnObj, RPriorityQueue.class)) { // RedissonPriorityQueue
                // comparatorHolder = redisson.getBucket(getComparatorKeyName(), StringCodec.INSTANCE);
                // lock = redisson.getLock("redisson_sortedset_lock:{" + getName() + "}");
                // loadComparator();
                Reflect reflect = Reflect.on(originReturnObj);
                String comparatorKeyName = reflect.call("getComparatorKeyName").get();
                reflect.set("comparatorHolder", Reflect.on(target).call("getBucket", comparatorKeyName, StringCodec.INSTANCE).get());
                String name = reflect.call("getName").get();
                reflect.set("lock", Reflect.on(target).call("getLock", "redisson_sortedset_lock:{" + name + "}").get());
                reflect.call("loadComparator");
            }
            if (RedissonTypeMapper.is(originReturnObj, RPriorityBlockingDeque.class)) { // RedissonPriorityBlockingDeque
                // blockingQueue = (RedissonPriorityBlockingQueue<V>) redisson.getPriorityBlockingQueue(name, codec);
                Reflect reflect = Reflect.on(originReturnObj);
                Object redissonBlockingQueue = reflect.get("blockingQueue");
                String name = Reflect.on(redissonBlockingQueue).get("name");
                Codec codec = Reflect.on(redissonBlockingQueue).get("codec");
                reflect.set("blockingQueue", Reflect.on(target).call("getPriorityBlockingQueue", name, codec).get());
            }

        }
    }

    public static <T> T createShadowObjectProxy(T target) {
        if (target instanceof ShadowRedissonProxy) {
            return target;
        }
        Set<Class<?>> interfaces = new LinkedHashSet<>();
        Class<?> clazz = target.getClass();
        while (clazz != null && clazz != Object.class) {
            interfaces.addAll(Arrays.asList(clazz.getInterfaces()));
            clazz = clazz.getSuperclass();
        }
        interfaces.add(ShadowRedissonProxy.class);
        return (T) Proxy.newProxyInstance(target.getClass().getClassLoader(), interfaces.toArray(new Class[0]), new ShadowObjectInvocationHandler(target));
    }

    public static class ShadowObjectInvocationHandler implements InvocationHandler {

        private Object target;

        public ShadowObjectInvocationHandler(Object target) {
            this.target = target;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            Class<?> returnType = method.getReturnType();
            Class<?> declaringClass = method.getDeclaringClass();
            if (RedissonTypeMapper.is(target, RObject.class) && RedissonTypeMapper.is(declaringClass, RObject.class)) {
                switch (name) {
                    // 对象内部自调用，用jdk的就不支持了
                    case "getName":
                        return RedissonShadowTable.shadow(method.invoke(target, args));
                    case "restore":
                    case "restoreAndReplace":
                    case "restoreAsync":
                    case "restoreAndReplaceAsync":
                        if (args.length == 3) {
                            shadowTTLByTimeUnit(args, 1, 2);
                        }
                        break;
                    case "migrate":
                    case "copy":
                    case "migrateAsync":
                    case "copyAsync":
                        // TODO shadow db
                        break;
                    case "rename":
                    case "renamenx":
                    case "renameAsync":
                    case "renamenxAsync":
                        shadowKeyByIndex(args, 0);
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RExpirable.class) && RedissonTypeMapper.is(declaringClass, RExpirable.class)) {
                switch (name) {
                    case "expire":
                    case "expireAsync":
                        shadowTTLByTimeUnit(args, 0, 1);
                        break;
                    case "expireAt":
                    case "expireAtAsync":
                        shadowTTLByCurrentMillisTTL(args, 0);
                        break;
                    case "clearExpire":
                        return true;
                    case "clearExpireAsync":
                        return RedissonPromise.newSucceededFuture(true);
                }
            }
            else if (RedissonTypeMapper.is(target, RGeo.class) && RedissonTypeMapper.is(declaringClass, RGeo.class)) {
                switch (name) {
                    case "radiusStoreTo":
                    case "radiusStoreSortedTo":
                    case "radiusStoreToAsync":
                    case "radiusStoreSortedToAsync":
                        shadowKeyByIndex(args, 0);
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RSetCache.class) && RedissonTypeMapper.is(declaringClass, RSetCache.class)) {
                switch (name) {
                    case "mapReduce":
                        return createShadowObjectProxy(method.invoke(target, args));
                    case "add":
                    case "addAsync":
                        shadowTTLByTimeUnit(args, 1, 2);
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RMapReduceExecutor.class) && RedissonTypeMapper.is(declaringClass, RMapReduceExecutor.class)) {
                switch (name) {
                    case "execute":
                    case "executeAsync":
                        if (args[0] instanceof String) {
                            shadowKeyByIndex(args, 0);
                        }
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RMapCache.class) && RedissonTypeMapper.is(declaringClass, RMapCache.class)) {
                switch (name) {
                    case "putIfAbsent":
                    case "put":
                    case "fastPut":
                    case "fastPutIfAbsent":
                    case "putIfAbsentAsync":
                    case "putAsync":
                    case "fastPutAsync":
                    case "fastPutIfAbsentAsync":
                        shadowTTLByTimeUnit(args, 2, 3);
                        break;
                    case "putAll":
                    case "putAllAsync":
                        shadowTTLByTimeUnit(args, 1, 2);
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RBucket.class) && RedissonTypeMapper.is(declaringClass, RBucket.class)) {
                switch (name) {
                    case "trySet":
                    case "getAndSet":
                    case "set":
                    case "trySetAsync":
                    case "getAndSetAsync":
                    case "setAsync":
                        if (args.length == 3) {
                            shadowTTLByTimeUnit(args, 1, 2);
                        }
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RBuckets.class) && RedissonTypeMapper.is(declaringClass, RBuckets.class)) {
                switch (name) {
                    case "get":
                    case "trySet":
                    case "set":
                    case "delete":
                    case "getAsync":
                    case "trySetAsync":
                    case "setAsync":
                    case "deleteAsync":
                        shadowKeyByIndex(args, 0);
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RHyperLogLog.class) && RedissonTypeMapper.is(declaringClass, RHyperLogLog.class)) {
                switch (name) {
                    case "countWith":
                    case "mergeWith":
                    case "countWithAsync":
                    case "mergeWithAsync":
                        shadowKeyByIndex(args, 0);
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RList.class) && RedissonTypeMapper.is(declaringClass, RList.class)) {
                switch (name) {
                    case "mapReduce":
                        return createShadowObjectProxy(method.invoke(target, args));
                }
            }
            else if (RedissonTypeMapper.is(target, RSortable.class) && RedissonTypeMapper.is(declaringClass, RSortable.class)) {
                switch (name) {
                    case "readSort":
                    case "readSortAlpha":
                    case "readSortAsync":
                    case "readSortAlphaAsync":
                        if (args[0] instanceof String) {
                            shadowKeyByIndex(args, 0);
                        }
                        if (args[1] instanceof List) {
                            shadowKeyByIndex(args, 1);
                        }
                        break;
                    case "sortTo":
                    case "sortToAsync":
                        if (args[0] instanceof String) {
                            shadowKeyByIndex(args, 0);
                        }
                        if (args[1] instanceof String) {
                            shadowKeyByIndex(args, 1);
                        }
                        if (args[2] instanceof List) {
                            shadowKeyByIndex(args, 2);
                        }
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RMultimapCache.class) && RedissonTypeMapper.is(declaringClass, RMultimapCache.class)) {
                switch (name) {
                    case "expireKey":
                    case "expireKeyAsync":
                        shadowTTLByTimeUnit(args, 1, 2);
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RMap.class) && RedissonTypeMapper.is(declaringClass, RMap.class)) {
                switch (name) {
                    case "mapReduce":
                        return createShadowObjectProxy(method.invoke(target, args));
                    case "getAndSet":
                    case "set":
                        if (args.length == 3) {
                            shadowTTLByTimeUnit(args, 1, 2);
                        }
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RSet.class) && RedissonTypeMapper.is(declaringClass, RSet.class)) {
                switch (name) {
                    case "mapReduce":
                        return createShadowObjectProxy(method.invoke(target, args));
                    case "move":
                    case "moveAsync":
                        shadowKeyByIndex(args, 0);
                    case "union":
                    case "readUnion":
                    case "diff":
                    case "readDiff":
                    case "intersection":
                    case "readIntersection":
                    case "unionAsync":
                    case "readUnionAsync":
                    case "diffAsync":
                    case "readDiffAsync":
                    case "intersectionAsync":
                    case "readIntersectionAsync":
                        if (args[0] instanceof String[]) {
                            shadowKeyByIndex(args, 0);
                        }
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RSortedSet.class) && RedissonTypeMapper.is(declaringClass, RSortedSet.class)) {
                switch (name) {
                    case "mapReduce":
                        return createShadowObjectProxy(method.invoke(target, args));
                }
            }
            else if (RedissonTypeMapper.is(target, RScoredSortedSet.class) && RedissonTypeMapper.is(declaringClass, RScoredSortedSet.class)) {
                switch (name) {
                    case "mapReduce":
                        return createShadowObjectProxy(method.invoke(target, args));
                    case "pollLastFromAny":
                    case "pollFirstFromAny":
                    case "pollLastFromAnyAsync":
                    case "pollFirstFromAnyAsync":
                        if (args[2] instanceof String[]) {
                            shadowKeyByIndex(args, 2);
                        }
                    case "intersection":
                    case "union":
                    case "intersectionAsync":
                    case "unionAsync":
                        int keysIdx = 0;
                        if (args[keysIdx] instanceof RScoredSortedSet.Aggregate) {
                            keysIdx = 1;
                        }
                        shadowKeyByIndex(args, keysIdx);
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RTopic.class) && RedissonTypeMapper.is(declaringClass, RTopic.class)) {
                switch (name) {
                    case "getChannelNames":
                        return RedissonShadowTable.shadow(method.invoke(target, args));
                    case "addListener":
                    case "addListenerAsync":
                        if (args.length == 2 && args[1] instanceof MessageListener) {
                            args[1] = new ShadowRedissonMessageListener<>((MessageListener<?>) args[1]);
                        }
                        else if (args.length == 1 && args[0] instanceof StatusListener) {
                            args[0] = new ShadowRedissonStatusListener((StatusListener) args[0]);
                        }
                        break;
                    case "removeListener":
                    case "removeListenerAsync":
                        if (args.length == 1 && args[0] instanceof MessageListener) {
                            args[0] = new ShadowRedissonMessageListener<>((MessageListener<?>) args[0]);
                        }
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RPatternTopic.class) && RedissonTypeMapper.is(declaringClass, RPatternTopic.class)) {
                switch (name) {
                    case "getPatternNames":
                        return RedissonShadowTable.shadow(method.invoke(target, args));
                    case "addListener":
                    case "addListenerAsync":
                        if (args.length == 2 && args[1] instanceof PatternMessageListener) {
                            args[1] = new ShadowRedissonPatternMessageListener<>((PatternMessageListener<?>) args[1]);
                        }
                        else if (args.length == 1 && args[0] instanceof PatternStatusListener) {
                            args[0] = new ShadowRedissonPatternStatusListener((PatternStatusListener) args[0]);
                        }
                        break;
                    case "removeListener":
                        if (args.length == 1 && args[0] instanceof PatternMessageListener) {
                            args[0] = new ShadowRedissonPatternMessageListener<>((PatternMessageListener<?>) args[0]);
                        }
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RQueue.class) && RedissonTypeMapper.is(declaringClass, RQueue.class)) {
                switch (name) {
                    case "pollLastAndOfferFirstTo":
                    case "pollLastAndOfferFirstToAsync":
                        shadowKeyByIndex(args, 0);
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RPriorityQueue.class) && RedissonTypeMapper.is(declaringClass, RPriorityQueue.class)) {
                switch (name) {
                    case "pollLastAndOfferFirstTo":
                        shadowKeyByIndex(args, 0);
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RBlockingQueue.class) && RedissonTypeMapper.is(declaringClass, RBlockingQueue.class)) {
                switch (name) {
                    case "pollFromAny":
                    case "pollFromAnyAsync":
                        if (args[2] instanceof String[]) {
                            shadowKeyByIndex(args, 2);
                        }
                        break;
                    case "pollLastAndOfferFirstTo":
                    case "takeLastAndOfferFirstTo":
                    case "pollLastAndOfferFirstToAsync":
                    case "takeLastAndOfferFirstToAsync":
                        shadowKeyByIndex(args, 0);
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RBlockingDeque.class) && RedissonTypeMapper.is(declaringClass, RBlockingDeque.class)) {
                switch (name) {
                    case "pollFirstFromAny":
                    case "pollLastFromAny":
                        if (args[2] instanceof String[]) {
                            shadowKeyByIndex(args, 2);
                        }
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RBitSet.class) && RedissonTypeMapper.is(declaringClass, RBitSet.class)) {
                switch (name) {
                    case "or":
                    case "and":
                    case "xor":
                    case "orAsync":
                    case "andAsync":
                    case "xorAsync":
                        if (args[0] instanceof String[]) {
                            shadowKeyByIndex(args, 0);
                        }
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RScript.class) && RedissonTypeMapper.is(declaringClass, RScript.class)) {
                switch (name) {
                    case "evalSha":
                    case "eval":
                    case "evalShaAsync":
                    case "evalAsync":
                        int keysIdx = args.length - 2;
                        if (args[keysIdx] instanceof List) {
                            shadowKeyByIndex(args, keysIdx);
                        }
                        break;
                }
            }
            else if (RedissonTypeMapper.is(target, RTransaction.class) && RedissonTypeMapper.is(declaringClass, RTransaction.class)) {
                if (args[0] instanceof String) {
                    shadowKeyByIndex(args, 0);
                }
            }
            else if (RedissonTypeMapper.is(target, RBatch.class) && RedissonTypeMapper.is(declaringClass, RBatch.class)) {
                if (args[0] instanceof String) {
                    shadowKeyByIndex(args, 0);
                }
            }
            else if (RedissonTypeMapper.is(target, RKeys.class) && RedissonTypeMapper.is(declaringClass, RKeys.class)) {
                switch (name) {
                    case "move":
                        shadowKeyByIndex(args, 0);
                        break;
                    case "migrate": // TODO shadow db
                    case "copy": // TODO shadow db
                        shadowKeyByIndex(args, 0);
                        break;
                    case "expire":
                        shadowKeyByIndex(args, 0);
                        shadowTTLByTimeUnit(args, 1, 2);
                        break;
                    case "expireAt":
                        shadowKeyByIndex(args, 0);
                        shadowTTLByCurrentMillisTTL(args, 1);
                        break;
                    case "clearExpire":
                        return true; // return directly
                    case "renamenx":
                    case "rename":
                        shadowKeyByIndex(args, 0, 1);
                        break;
                    case "remainTimeToLive":
                        shadowKeyByIndex(args, 0);
                    case "touch":
                    case "countExists":
                        shadowKeyByIndex(args, 0);
                        break;
                    case "getType":
                    case "getSlot":
                    case "getKeysByPattern":
                    case "getKeysStreamByPattern":
                    case "findKeysByPattern":
                    case "deleteByPattern":
                        shadowKeyByIndex(args, 0);
                        break;
                    case "delete":
                        if (args[0] instanceof String[]) {
                            shadowKeyByIndex(args, 0);
                        }
                        else if (args[0] instanceof RObject[]) {
                            shadowKeyByIndex(args, 0);
                        }
                        break;
                    case "unlink":
                        shadowKeyByIndex(args, 0);
                        break;
                }
            }
            Object invoke = method.invoke(target, args);
            // 实例对象+特殊对象，递归包装
            if (RedissonTypeMapper.is(invoke, RObject.class)
                    || RedissonTypeMapper.is(invoke, RExpirable.class)
                    || RedissonTypeMapper.is(invoke, RBuckets.class)
                    || RedissonTypeMapper.is(invoke, RScript.class)
                    || RedissonTypeMapper.is(invoke, RExecutorService.class)
                    || RedissonTypeMapper.is(invoke, RRemoteService.class)
                    || RedissonTypeMapper.is(invoke, RTransaction.class)
                    || RedissonTypeMapper.is(invoke, RBatch.class)
                    || RedissonTypeMapper.is(invoke, RKeys.class)
                    || RedissonTypeMapper.is(invoke, RLiveObjectService.class)) {
                return createShadowObjectProxy(invoke);
            }
            if (RedissonTypeMapper.is(invoke, Config.class)
            || RedissonTypeMapper.is(invoke, NodesGroup.class)
            || RedissonTypeMapper.is(invoke, ClusterNodesGroup.class)) {
                // TODO shadow db
            }
            return invoke;
        }
    }

    private static void shadowKeyByIndex(Object[] args, int... idxes) {
        for (int idx : idxes) {
            args[idx] = RedissonShadowTable.shadow(args[idx]);
        }
    }

    private static void shadowTTLByTimeUnit(Object[] args, int timeToLiveIdx, int timeUnitIdx) {
        long shadowMillisTTL = ShadowInfoSupplier.getShadowMillisTTL();
        if (shadowMillisTTL != -1) {
            shadowTTLByTimeUnit(args, timeToLiveIdx, timeUnitIdx, shadowMillisTTL);
        }
    }

    private static void shadowTTLByTimeUnit(Object[] args, int timeToLiveIdx, int timeUnitIdx, long shadowMillisTTL) {
        args[timeToLiveIdx] = RedissonShadowTable.shadowTTL(((TimeUnit) args[timeUnitIdx]).toMillis((long) args[timeToLiveIdx]), shadowMillisTTL);
        args[timeUnitIdx] = TimeUnit.MILLISECONDS;
    }

    private static void shadowTTLByCurrentMillisTTL(Object[] args, int timestampIdx) {
        long shadowMillisTTL = ShadowInfoSupplier.getShadowMillisTTL();
        if (shadowMillisTTL != -1) {
            shadowTTLByCurrentMillisTTL(args, timestampIdx, shadowMillisTTL);
        }
    }

    private static void shadowTTLByCurrentMillisTTL(Object[] args, int timestampIdx, long deltaMillisTTL) {
        args[timestampIdx] = RedissonShadowTable.shadowTTL(args[timestampIdx], System.currentTimeMillis() + deltaMillisTTL);
    }

    private static final Map<Object, Object> clientMap = new ConcurrentHashMap<>();

    private static Object getShadowClient(Object client, ShadowRedisConfigs shadowRedisConfigs) {
        clientMap.computeIfAbsent(client, (k) -> createShadowClient(client, shadowRedisConfigs));
        return clientMap.get(client);
    }

    private static Object createShadowClient(Object client, ShadowRedisConfigs shadowRedisConfigs) {
        Object target = ProxyUtils.getOriginTarget(client);
        Config config = Reflect.on(target).call("getConfig").get();
        Config shadowConfig = Reflect.on(RedissonShadowRedisConnectionFactoryProxy.class).createR((Object) null, shadowRedisConfigs)
                .call("copyConfig", config).get();

        if (client instanceof RedissonClient) {
            return Redisson.create(shadowConfig);
        }
        else if (client instanceof RedissonReactiveClient) {
            return Redisson.createReactive(shadowConfig);
        }
        else if (client instanceof RedissonRxClient) {
            return Redisson.createRx(shadowConfig);
        }
        else {
            throw new UnsupportedOperationException(client.getClass().getName());
        }
    }

}
