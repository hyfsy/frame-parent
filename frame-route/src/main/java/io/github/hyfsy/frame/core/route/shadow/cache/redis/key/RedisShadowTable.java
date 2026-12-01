package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.ShadowConnectionInvocationHandler;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.ShadowRedisConnectionProxy;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.ShadowExecutor;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.ShadowKeyRedisCommandsInvocationHandlerExecutor;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.ShadowResult;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.RedisNodeInfo;
import org.reactivestreams.Publisher;
import org.springframework.data.redis.connection.*;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.data.redis.core.types.RedisClientInfo;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

public class RedisShadowTable {

    // key
    public static final Map<Class<?>, Map<String, int[]>> KEY_TABLE = new LinkedHashMap<>();
    public static final Map<Class<?>, Map<String, TargetAwareInvocationHandler>> KEY_SPECIAL_TABLE = new LinkedHashMap<>();

    // ttl
    public static final Map<Class<?>, Map<String, int[]>> TTL_TABLE = new LinkedHashMap<>();
    public static final Map<Class<?>, Map<String, TargetAwareInvocationHandler>> TTL_SPECIAL_TABLE = new LinkedHashMap<>();

    // cluster
    public static final Map<Class<?>, Map<String, int[]>> CLUSTER_TABLE = new LinkedHashMap<>();
    public static final Map<Class<?>, Map<String, TargetAwareInvocationHandler>> CLUSTER_SPECIAL_TABLE = new LinkedHashMap<>();

    // markers

    public static final int IDX_RETURN = -1;

    public static final int TTL_FLAG_SECONDS = 1000; // second
    public static final int TTL_FLAG_CURRENT = 2000; // current

    static {
        put(RedisKeyCommands.class, "exists", 0);
        put(RedisKeyCommands.class, "exists", 0);
        put(RedisKeyCommands.class, "del", 0);
        put(RedisKeyCommands.class, "unlink", 0);
        put(RedisKeyCommands.class, "type", 0);
        put(RedisKeyCommands.class, "touch", 0);
        put(RedisKeyCommands.class, "keys", 0);
        put(RedisKeyCommands.class, "scan", 0);
        put(RedisKeyCommands.class, "randomKey");
        put(RedisKeyCommands.class, "rename", 0, 1);
        put(RedisKeyCommands.class, "renameNX", 0, 1);
        put(RedisKeyCommands.class, "expire", 0); // ttl
        put(RedisKeyCommands.class, "pExpire", 0); // ttl
        put(RedisKeyCommands.class, "expireAt", 0); // ttl
        put(RedisKeyCommands.class, "pExpireAt", 0); // ttl
        put(RedisKeyCommands.class, "persist", 0); // ttl remove?
        put(RedisKeyCommands.class, "move", 0);
        put(RedisKeyCommands.class, "ttl", 0);
        put(RedisKeyCommands.class, "ttl", 0);
        put(RedisKeyCommands.class, "pTtl", 0);
        put(RedisKeyCommands.class, "pTtl", 0);
        put(RedisKeyCommands.class, "sort", 0, 1);
        put(RedisKeyCommands.class, "sort", 0, 1, 2);
        put(RedisKeyCommands.class, "dump", 0);
        put(RedisKeyCommands.class, "restore", 0); // ttl
        put(RedisKeyCommands.class, "restore", 0); // ttl
        put(RedisKeyCommands.class, "encodingOf", 0);
        put(RedisKeyCommands.class, "idletime", 0);
        put(RedisKeyCommands.class, "refcount", 0);
        putTTL(RedisKeyCommands.class, "expire", 1 + TTL_FLAG_SECONDS); // seconds
        putTTL(RedisKeyCommands.class, "pExpire", 1); // millis
        putTTL(RedisKeyCommands.class, "expireAt", 1 + TTL_FLAG_CURRENT + TTL_FLAG_SECONDS); // unixTime
        putTTL(RedisKeyCommands.class, "pExpireAt", 1 + TTL_FLAG_CURRENT); // unixTimeInMillis
        putTTL(RedisKeyCommands.class, "persist", IDX_RETURN); // ttl remove?
        putTTL(RedisKeyCommands.class, "restore", 1); // ttlInMillis
        putTTL(RedisKeyCommands.class, "restore", 1); // ttlInMillis
        putTTLSpecial(RedisKeyCommands.class, "persist", new TargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                // ignore invoke
                return true;
            }
        });

        put(RedisStringCommands.class, "get", 0);
        put(RedisStringCommands.class, "getSet", 0);
        put(RedisStringCommands.class, "mGet", 0);
        put(RedisStringCommands.class, "set", 0);
        put(RedisStringCommands.class, "set", 0); // ttl Expiration
        put(RedisStringCommands.class, "setNX", 0);
        put(RedisStringCommands.class, "setEx", 0); // ttl
        put(RedisStringCommands.class, "pSetEx", 0); // ttl
        put(RedisStringCommands.class, "mSet", 0);
        put(RedisStringCommands.class, "mSetNX", 0);
        put(RedisStringCommands.class, "incr", 0);
        put(RedisStringCommands.class, "incrBy", 0);
        put(RedisStringCommands.class, "incrBy", 0);
        put(RedisStringCommands.class, "decr", 0);
        put(RedisStringCommands.class, "decrBy", 0);
        put(RedisStringCommands.class, "append", 0);
        put(RedisStringCommands.class, "getRange", 0);
        put(RedisStringCommands.class, "setRange", 0);
        put(RedisStringCommands.class, "getBit", 0);
        put(RedisStringCommands.class, "setBit", 0);
        put(RedisStringCommands.class, "bitCount", 0);
        put(RedisStringCommands.class, "bitCount", 0);
        put(RedisStringCommands.class, "bitField", 0);
        put(RedisStringCommands.class, "bitOp", 1, 2);
        put(RedisStringCommands.class, "bitPos", 0);
        put(RedisStringCommands.class, "bitPos", 0);
        put(RedisStringCommands.class, "strLen", 0);
        putTTL(RedisStringCommands.class, "set", 2); // ttl Expiration
        putTTL(RedisStringCommands.class, "setEx", 1 + TTL_FLAG_SECONDS); // seconds
        putTTL(RedisStringCommands.class, "pSetEx", 1); // milliseconds

        put(RedisListCommands.class, "rPush", 0);
        put(RedisListCommands.class, "lPush", 0);
        put(RedisListCommands.class, "rPushX", 0);
        put(RedisListCommands.class, "lPushX", 0);
        put(RedisListCommands.class, "lLen", 0);
        put(RedisListCommands.class, "lRange", 0);
        put(RedisListCommands.class, "lTrim", 0);
        put(RedisListCommands.class, "lIndex", 0);
        put(RedisListCommands.class, "lInsert", 0);
        put(RedisListCommands.class, "lSet", 0);
        put(RedisListCommands.class, "lRem", 0);
        put(RedisListCommands.class, "lPop", 0);
        put(RedisListCommands.class, "rPop", 0);
        put(RedisListCommands.class, "bLPop", 1); // ttl
        put(RedisListCommands.class, "bRPop", 1); // ttl
        put(RedisListCommands.class, "rPopLPush", 0, 1);
        put(RedisListCommands.class, "bRPopLPush", 1, 2); // ttl
        putTTL(RedisListCommands.class, "bLPop", 0 + TTL_FLAG_SECONDS); // seconds
        putTTL(RedisListCommands.class, "bRPop", 0 + TTL_FLAG_SECONDS); // seconds
        putTTL(RedisListCommands.class, "bRPopLPush", 0 + TTL_FLAG_SECONDS); // seconds

        put(RedisSetCommands.class, "sAdd", 0);
        put(RedisSetCommands.class, "sRem", 0);
        put(RedisSetCommands.class, "sPop", 0);
        put(RedisSetCommands.class, "sPop", 0);
        put(RedisSetCommands.class, "sMove", 0, 1);
        put(RedisSetCommands.class, "sCard", 0);
        put(RedisSetCommands.class, "sIsMember", 0);
        put(RedisSetCommands.class, "sInter", 0);
        put(RedisSetCommands.class, "sInterStore", 0, 1);
        put(RedisSetCommands.class, "sUnion", 0);
        put(RedisSetCommands.class, "sUnionStore", 0, 1);
        put(RedisSetCommands.class, "sDiff", 0);
        put(RedisSetCommands.class, "sDiffStore", 0, 1);
        put(RedisSetCommands.class, "sMembers", 0);
        put(RedisSetCommands.class, "sRandMember", 0);
        put(RedisSetCommands.class, "sRandMember", 0);
        put(RedisSetCommands.class, "sScan", 0, 1);

        put(RedisZSetCommands.class, "zAdd", 0);
        put(RedisZSetCommands.class, "zAdd", 0);
        put(RedisZSetCommands.class, "zRem", 0);
        put(RedisZSetCommands.class, "zIncrBy", 0);
        put(RedisZSetCommands.class, "zRank", 0);
        put(RedisZSetCommands.class, "zRevRank", 0);
        put(RedisZSetCommands.class, "zRange", 0);
        put(RedisZSetCommands.class, "zRangeWithScores", 0);
        put(RedisZSetCommands.class, "zRangeByScore", 0);
        put(RedisZSetCommands.class, "zRangeByScoreWithScores", 0);
        put(RedisZSetCommands.class, "zRangeByScoreWithScores", 0);
        put(RedisZSetCommands.class, "zRangeByScore", 0);
        put(RedisZSetCommands.class, "zRangeByScoreWithScores", 0);
        put(RedisZSetCommands.class, "zRangeByScoreWithScores", 0);
        put(RedisZSetCommands.class, "zRevRange", 0);
        put(RedisZSetCommands.class, "zRevRangeWithScores", 0);
        put(RedisZSetCommands.class, "zRevRangeByScore", 0);
        put(RedisZSetCommands.class, "zRevRangeByScore", 0);
        put(RedisZSetCommands.class, "zRevRangeByScoreWithScores", 0);
        put(RedisZSetCommands.class, "zRevRangeByScore", 0);
        put(RedisZSetCommands.class, "zRevRangeByScore", 0);
        put(RedisZSetCommands.class, "zRevRangeByScoreWithScores", 0);
        put(RedisZSetCommands.class, "zRevRangeByScoreWithScores", 0);
        put(RedisZSetCommands.class, "zRevRangeByScoreWithScores", 0);
        put(RedisZSetCommands.class, "zCount", 0);
        put(RedisZSetCommands.class, "zCount", 0);
        put(RedisZSetCommands.class, "zCard", 0);
        put(RedisZSetCommands.class, "zScore", 0);
        put(RedisZSetCommands.class, "zRemRange", 0);
        put(RedisZSetCommands.class, "zRemRangeByScore", 0);
        put(RedisZSetCommands.class, "zRemRangeByScore", 0);
        put(RedisZSetCommands.class, "zUnionStore", 0, 1); // 冲突注意 使用special
        put(RedisZSetCommands.class, "zUnionStore", 0, 3); // 冲突注意
        put(RedisZSetCommands.class, "zUnionStore", 0, 1, 3);
        put(RedisZSetCommands.class, "zInterStore", 0, 1); // 冲突注意
        put(RedisZSetCommands.class, "zInterStore", 0, 3); // 冲突注意
        put(RedisZSetCommands.class, "zInterStore", 0, 1, 3);
        put(RedisZSetCommands.class, "zScan", 0, 1);
        put(RedisZSetCommands.class, "zRangeByScore", 0);
        put(RedisZSetCommands.class, "zRangeByScore", 0);
        put(RedisZSetCommands.class, "zRangeByScore", 0);
        put(RedisZSetCommands.class, "zRangeByScore", 0);
        put(RedisZSetCommands.class, "zRangeByLex", 0);
        put(RedisZSetCommands.class, "zRangeByLex", 0);
        put(RedisZSetCommands.class, "zRangeByLex", 0);
        putSpecial(RedisZSetCommands.class, "zUnionStore", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                // 0,1
                if (args.length == 2) {
                    args = new Object[]{shadow(args[0]), shadow(args[1])};
                }
                // 0,3
                else if (args.length == 4) {
                    args = new Object[]{shadow(args[0]), args[1], args[2], shadow(args[3])};
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putSpecial(RedisZSetCommands.class, "zInterStore", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                // 0,1
                if (args.length == 2) {
                    args = new Object[]{shadow(args[0]), shadow(args[1])};
                }
                // 0,3
                else if (args.length == 4) {
                    args = new Object[]{shadow(args[0]), args[1], args[2], shadow(args[3])};
                }
                return super.invoke(proxy, method, args, target);
            }
        });

        put(RedisHashCommands.class, "hSet", 0);
        put(RedisHashCommands.class, "hSetNX", 0);
        put(RedisHashCommands.class, "hGet", 0);
        put(RedisHashCommands.class, "hMGet", 0);
        put(RedisHashCommands.class, "hMSet", 0);
        put(RedisHashCommands.class, "hIncrBy", 0);
        put(RedisHashCommands.class, "hIncrBy", 0);
        put(RedisHashCommands.class, "hExists", 0);
        put(RedisHashCommands.class, "hDel", 0);
        put(RedisHashCommands.class, "hLen", 0);
        put(RedisHashCommands.class, "hKeys", 0);
        put(RedisHashCommands.class, "hVals", 0);
        put(RedisHashCommands.class, "hGetAll", 0);
        put(RedisHashCommands.class, "hScan", 0, 1);
        put(RedisHashCommands.class, "hStrLen", 0);

        put(RedisTxCommands.class, "watch", 0);

        put(RedisPubSubCommands.class, "getSubscription", IDX_RETURN); // return value
        put(RedisPubSubCommands.class, "publish", 0);
        put(RedisPubSubCommands.class, "subscribe", 0, 1);
        put(RedisPubSubCommands.class, "pSubscribe", 0, 1);

        putSpecial(RedisConnectionCommands.class, "select", new TargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                return null; // select 操作不作处理
            }
        });

        put(RedisServerCommands.class, "migrate", 0);
        put(RedisServerCommands.class, "migrate", 0);
        put(RedisServerCommands.class, "setClientName", 0);
        put(RedisServerCommands.class, "getClientName", IDX_RETURN);
        put(RedisServerCommands.class, "getClientList", IDX_RETURN);
        putClusterSpecial(RedisServerCommands.class, "killClient", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                String host = (String) args[0];
                int port = (Integer) args[1];
                RedisNode node = RedisNode.newRedisNode()
                        .listeningAt(host, port).build();
                RedisNode shadowNode = (RedisNode) shadow(node);
                args[0] = shadowNode.getHost();
                args[1] = shadowNode.getPort();
                return super.invoke(proxy, method, args, target);
            }
        });
        putCluster(RedisServerCommands.class, "slaveOf", 0, 1);
        putCluster(RedisServerCommands.class, "migrate", 1);
        putCluster(RedisServerCommands.class, "migrate", 1);

        put(RedisScriptingCommands.class, "eval", 3); // use special
        put(RedisScriptingCommands.class, "evalSha", 3); // use special
        put(RedisScriptingCommands.class, "evalSha", 3); // use special
        putSpecial(RedisScriptingCommands.class, "eval", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                int numKeys = (int) args[2];
                byte[][] keysAndArgs = (byte[][]) args[3];
                for (int i = 0; i < numKeys; i++) {
                    keysAndArgs[i] = (byte[]) shadow(keysAndArgs[i]);
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putSpecial(RedisScriptingCommands.class, "evalSha", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                int numKeys = (int) args[2];
                byte[][] keysAndArgs = (byte[][]) args[3];
                for (int i = 0; i < numKeys; i++) {
                    keysAndArgs[i] = (byte[]) shadow(keysAndArgs[i]);
                }
                return super.invoke(proxy, method, args, target);
            }
        });

        put(RedisGeoCommands.class, "geoAdd", 0);
        put(RedisGeoCommands.class, "geoAdd", 0);
        put(RedisGeoCommands.class, "geoAdd", 0);
        put(RedisGeoCommands.class, "geoAdd", 0);
        put(RedisGeoCommands.class, "geoDist", 0);
        put(RedisGeoCommands.class, "geoDist", 0);
        put(RedisGeoCommands.class, "geoHash", 0);
        put(RedisGeoCommands.class, "geoPos", 0);
        put(RedisGeoCommands.class, "geoRadius", 0);
        put(RedisGeoCommands.class, "geoRadius", 0);
        put(RedisGeoCommands.class, "geoRadiusByMember", 0);
        put(RedisGeoCommands.class, "geoRadiusByMember", 0);
        put(RedisGeoCommands.class, "geoRadiusByMember", 0);
        put(RedisGeoCommands.class, "geoRemove", 0);

        put(RedisHyperLogLogCommands.class, "pfAdd", 0);
        put(RedisHyperLogLogCommands.class, "pfCount", 0);
        put(RedisHyperLogLogCommands.class, "pfMerge", 0, 1);

        put(RedisCommands.class, "execute", 0); // 使用special
        putSpecial(RedisCommands.class, "execute", new ShadowKeyRedisCommandsInvocationHandlerExecutor());
        TargetAwareInvocationHandler shadowKeyProxyInvocationHandler = new TargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                return createShadowKeyProxy(method.invoke(target, args));
            }
        };
        TargetAwareInvocationHandler shadowConnectionProxyInvocationHandler = new TargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                return createShadowConnectionProxy(method.invoke(target, args));
            }
        };
        putSpecial(RedisConnection.class, "geoCommands", shadowKeyProxyInvocationHandler);
        putSpecial(RedisConnection.class, "hashCommands", shadowKeyProxyInvocationHandler);
        putSpecial(RedisConnection.class, "hyperLogLogCommands", shadowKeyProxyInvocationHandler);
        putSpecial(RedisConnection.class, "keyCommands", shadowKeyProxyInvocationHandler);
        putSpecial(RedisConnection.class, "listCommands", shadowKeyProxyInvocationHandler);
        putSpecial(RedisConnection.class, "setCommands", shadowKeyProxyInvocationHandler);
        putSpecial(RedisConnection.class, "scriptingCommands", shadowKeyProxyInvocationHandler);
        putSpecial(RedisConnection.class, "serverCommands", shadowKeyProxyInvocationHandler);
        putSpecial(RedisConnection.class, "stringCommands", shadowKeyProxyInvocationHandler);
        putSpecial(RedisConnection.class, "zSetCommands", shadowKeyProxyInvocationHandler);
        // TODO not support
        putSpecial(RedisConnection.class, "getNativeConnection", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                // throw new UnsupportedOperationException("getNativeConnection in shadow redis");
                return super.invoke(proxy, method, args, target);
            }
        });
        putSpecial(RedisConnection.class, "getSentinelConnection", new TargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                return new ShadowKeyRedisSentinelConnection((RedisSentinelConnection) method.invoke(target, args));
            }
        });
        // override
        // putClusterSpecial(RedisConnection.class, "serverCommands", shadowConnectionProxyInvocationHandler);

        // StringRedisConnection no need do anything

        put(RedisClusterCommands.class, "clusterGetSlotForKey", 0);
        put(RedisClusterCommands.class, "clusterGetNodeForKey", 0);
        put(RedisClusterCommands.class, "clusterGetKeysInSlot", IDX_RETURN); // return value
        putCluster(RedisClusterCommands.class, "clusterGetNodes", IDX_RETURN);
        putCluster(RedisClusterCommands.class, "clusterGetSlaves", 0, IDX_RETURN);
        putCluster(RedisClusterCommands.class, "clusterGetMasterSlaveMap", IDX_RETURN);
        putCluster(RedisClusterCommands.class, "clusterGetNodeForSlot", IDX_RETURN);
        putCluster(RedisClusterCommands.class, "clusterGetNodeForKey", IDX_RETURN);
        putCluster(RedisClusterCommands.class, "clusterAddSlots", 0);
        putCluster(RedisClusterCommands.class, "clusterAddSlots", 0);
        putCluster(RedisClusterCommands.class, "clusterDeleteSlots", 0);
        putCluster(RedisClusterCommands.class, "clusterDeleteSlotsInRange", 0);
        putCluster(RedisClusterCommands.class, "clusterForget", 0);
        putCluster(RedisClusterCommands.class, "clusterMeet", 0);
        putCluster(RedisClusterCommands.class, "clusterSetSlot", 0);
        putCluster(RedisClusterCommands.class, "clusterReplicate", 0, 1);

        put(RedisClusterServerCommands.class, "getClientList", -1);
        putCluster(RedisClusterServerCommands.class, "bgReWriteAof", 0);
        putCluster(RedisClusterServerCommands.class, "bgSave", 0);
        putCluster(RedisClusterServerCommands.class, "lastSave", 0);
        putCluster(RedisClusterServerCommands.class, "save", 0);
        putCluster(RedisClusterServerCommands.class, "dbSize", 0);
        putCluster(RedisClusterServerCommands.class, "flushDb", 0);
        putCluster(RedisClusterServerCommands.class, "flushAll", 0);
        putCluster(RedisClusterServerCommands.class, "info", 0);
        putCluster(RedisClusterServerCommands.class, "info", 0);
        putCluster(RedisClusterServerCommands.class, "shutdown", 0);
        putCluster(RedisClusterServerCommands.class, "getConfig", 0);
        putCluster(RedisClusterServerCommands.class, "setConfig", 0);
        putCluster(RedisClusterServerCommands.class, "resetConfigStats", 0);
        putCluster(RedisClusterServerCommands.class, "time", 0);
        putCluster(RedisClusterServerCommands.class, "getClientList", 0);

        put(RedisClusterConnection.class, "keys", 1);
        put(RedisClusterConnection.class, "scan", 1);
        put(RedisClusterConnection.class, "randomKey", IDX_RETURN);
        put(RedisClusterConnection.class, "execute", 1, 2);
        putSpecial(RedisClusterConnection.class, "execute", new TargetAwareInvocationHandler() {

            private final ShadowExecutor shadowExecutor = new ShadowKeyRedisCommandsInvocationHandlerExecutor();

            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                // 获取参数
                String command = (String) args[0];
                byte[] key = (byte[]) args[1];
                Collection<byte[]> value = (Collection<byte[]>) args[2];

                // 重新组合参数
                ArrayList<byte[]> tempValue = new ArrayList<>();
                tempValue.add(key);
                if (value != null) {
                    tempValue.addAll(value);
                }
                byte[][] tempArgs = tempValue.toArray(new byte[0][0]);

                ShadowResult result = shadowExecutor.shadow(target, method, command, tempArgs);
                tempArgs = result.getCommandArgs();

                // 重新合并参数

                List<byte[]> tempArgsList = new ArrayList<>(Arrays.asList(tempArgs));
                args[1] = tempArgsList.get(0);
                if (value != null) {
                    args[2] = tempArgsList.size() == 1 ? value : tempArgsList.subList(1, tempArgsList.size());
                }

                return result.get(proxy, method, args, target);
            }
        });
        putClusterSpecial(RedisClusterConnection.class, "serverCommands", shadowConnectionProxyInvocationHandler);
        putCluster(RedisClusterConnection.class, "ping", 0);
        putCluster(RedisClusterConnection.class, "keys", 0);
        putCluster(RedisClusterConnection.class, "scan", 0);
        putCluster(RedisClusterConnection.class, "randomKey", 0);

        putCluster(RedisSentinelCommands.class, "failover", 0);
        putCluster(RedisSentinelCommands.class, "masters", IDX_RETURN);
        putCluster(RedisSentinelCommands.class, "slaves", 0, IDX_RETURN);
        putCluster(RedisSentinelCommands.class, "remove", 0);
        putCluster(RedisSentinelCommands.class, "monitor", 0);

    }

    // reactive
    static {
        put(ReactiveKeyCommands.class, "exists", 0);
        put(ReactiveKeyCommands.class, "exists", 0);
        put(ReactiveKeyCommands.class, "type", 0);
        put(ReactiveKeyCommands.class, "type", 0);
        put(ReactiveKeyCommands.class, "touch", 0);
        put(ReactiveKeyCommands.class, "touch", 0);
        put(ReactiveKeyCommands.class, "keys", 0);
        put(ReactiveKeyCommands.class, "keys", 0);
        put(ReactiveKeyCommands.class, "scan", 0);
        put(ReactiveKeyCommands.class, "scan", 0);
        put(ReactiveKeyCommands.class, "rename", 0);
        put(ReactiveKeyCommands.class, "rename", 0);
        put(ReactiveKeyCommands.class, "renameNX", 0);
        put(ReactiveKeyCommands.class, "renameNX", 0);
        put(ReactiveKeyCommands.class, "del", 0);
        put(ReactiveKeyCommands.class, "del", 0);
        put(ReactiveKeyCommands.class, "mDel", 0);
        put(ReactiveKeyCommands.class, "mDel", 0);
        put(ReactiveKeyCommands.class, "unlink", 0);
        put(ReactiveKeyCommands.class, "unlink", 0);
        put(ReactiveKeyCommands.class, "mUnlink", 0);
        put(ReactiveKeyCommands.class, "mUnlink", 0);
        put(ReactiveKeyCommands.class, "expire", 0); // ttl 1 Duration
        put(ReactiveKeyCommands.class, "expire", 0); // ttl
        put(ReactiveKeyCommands.class, "pExpire", 0); // ttl
        put(ReactiveKeyCommands.class, "pExpire", 0); // ttl
        put(ReactiveKeyCommands.class, "expireAt", 0); // ttl 1 Instant
        put(ReactiveKeyCommands.class, "expireAt", 0); // ttl
        put(ReactiveKeyCommands.class, "pExpireAt", 0); // ttl
        put(ReactiveKeyCommands.class, "pExpireAt", 0); // ttl
        put(ReactiveKeyCommands.class, "persist", 0);
        put(ReactiveKeyCommands.class, "persist", 0);
        put(ReactiveKeyCommands.class, "ttl", 0);
        put(ReactiveKeyCommands.class, "ttl", 0);
        put(ReactiveKeyCommands.class, "pTtl", 0);
        put(ReactiveKeyCommands.class, "pTtl", 0);
        put(ReactiveKeyCommands.class, "move", 0);
        put(ReactiveKeyCommands.class, "move", 0);
        put(ReactiveKeyCommands.class, "encodingOf", 0);
        put(ReactiveKeyCommands.class, "idletime", 0);
        put(ReactiveKeyCommands.class, "refcount", 0);

        put(ReactiveStringCommands.class, "set", 0);
        put(ReactiveStringCommands.class, "set", 0); // ttl
        put(ReactiveStringCommands.class, "set", 0, 2); // ttl
        put(ReactiveStringCommands.class, "get", 0);
        put(ReactiveStringCommands.class, "get", 0);
        put(ReactiveStringCommands.class, "getSet", 0);
        put(ReactiveStringCommands.class, "getSet", 0);
        put(ReactiveStringCommands.class, "mGet", 0);
        put(ReactiveStringCommands.class, "mGet", 0);
        put(ReactiveStringCommands.class, "setNX", 0);
        put(ReactiveStringCommands.class, "setNX", 0);
        put(ReactiveStringCommands.class, "setEX", 0); // ttl
        put(ReactiveStringCommands.class, "setEX", 0, 2); // ttl
        put(ReactiveStringCommands.class, "pSetEX", 0); // ttl
        put(ReactiveStringCommands.class, "pSetEX", 0, 2); // ttl
        put(ReactiveStringCommands.class, "mSet", 0);
        put(ReactiveStringCommands.class, "mSet", 0);
        put(ReactiveStringCommands.class, "mSetNX", 0);
        put(ReactiveStringCommands.class, "mSetNX", 0);
        put(ReactiveStringCommands.class, "append", 0);
        put(ReactiveStringCommands.class, "append", 0);
        put(ReactiveStringCommands.class, "getRange", 0);
        put(ReactiveStringCommands.class, "getRange", 0);
        put(ReactiveStringCommands.class, "setRange", 0);
        put(ReactiveStringCommands.class, "setRange", 0);
        put(ReactiveStringCommands.class, "getBit", 0);
        put(ReactiveStringCommands.class, "getBit", 0);
        put(ReactiveStringCommands.class, "setBit", 0);
        put(ReactiveStringCommands.class, "setBit", 0);
        put(ReactiveStringCommands.class, "bitCount", 0);
        put(ReactiveStringCommands.class, "bitCount", 0);
        put(ReactiveStringCommands.class, "bitCount", 0);
        put(ReactiveStringCommands.class, "bitField", 0);
        put(ReactiveStringCommands.class, "bitField", 0);
        put(ReactiveStringCommands.class, "bitOp", 0);
        put(ReactiveStringCommands.class, "bitOp", 0, 2);
        put(ReactiveStringCommands.class, "bitPos", 0);
        put(ReactiveStringCommands.class, "bitPos", 0);
        put(ReactiveStringCommands.class, "bitPos", 0);
        put(ReactiveStringCommands.class, "strLen", 0);
        put(ReactiveStringCommands.class, "strLen", 0);

        put(ReactiveNumberCommands.class, "incr", 0);
        put(ReactiveNumberCommands.class, "incr", 0);
        put(ReactiveNumberCommands.class, "incrBy", 0);
        put(ReactiveNumberCommands.class, "incrBy", 0);
        put(ReactiveNumberCommands.class, "decr", 0);
        put(ReactiveNumberCommands.class, "decr", 0);
        put(ReactiveNumberCommands.class, "decrBy", 0);
        put(ReactiveNumberCommands.class, "decrBy", 0);
        put(ReactiveNumberCommands.class, "hIncrBy", 0);
        put(ReactiveNumberCommands.class, "hIncrBy", 0);

        put(ReactiveListCommands.class, "rPush", 0);
        put(ReactiveListCommands.class, "rPushX", 0);
        put(ReactiveListCommands.class, "lPush", 0);
        put(ReactiveListCommands.class, "lPushX", 0);
        put(ReactiveListCommands.class, "push", 0);
        put(ReactiveListCommands.class, "lLen", 0);
        put(ReactiveListCommands.class, "lLen", 0);
        put(ReactiveListCommands.class, "lRange", 0);
        put(ReactiveListCommands.class, "lRange", 0);
        put(ReactiveListCommands.class, "lTrim", 0);
        put(ReactiveListCommands.class, "lTrim", 0);
        put(ReactiveListCommands.class, "lIndex", 0);
        put(ReactiveListCommands.class, "lIndex", 0);
        put(ReactiveListCommands.class, "lInsert", 0);
        put(ReactiveListCommands.class, "lInsert", 0);
        put(ReactiveListCommands.class, "lSet", 0);
        put(ReactiveListCommands.class, "lSet", 0);
        put(ReactiveListCommands.class, "lRem", 0);
        put(ReactiveListCommands.class, "lRem", 0);
        put(ReactiveListCommands.class, "lRem", 0);
        put(ReactiveListCommands.class, "lPop", 0);
        put(ReactiveListCommands.class, "rPop", 0);
        put(ReactiveListCommands.class, "pop", 0);
        put(ReactiveListCommands.class, "blPop", 0);
        put(ReactiveListCommands.class, "brPop", 0);
        put(ReactiveListCommands.class, "bPop", 0);
        put(ReactiveListCommands.class, "rPopLPush", 0);
        put(ReactiveListCommands.class, "rPopLPush", 0, 1);
        put(ReactiveListCommands.class, "bRPopLPush", 0);
        put(ReactiveListCommands.class, "bRPopLPush", 0, 1);

        put(ReactiveSetCommands.class, "sAdd", 0);
        put(ReactiveSetCommands.class, "sAdd", 0);
        put(ReactiveSetCommands.class, "sAdd", 0);
        put(ReactiveSetCommands.class, "sRem", 0);
        put(ReactiveSetCommands.class, "sRem", 0);
        put(ReactiveSetCommands.class, "sRem", 0);
        put(ReactiveSetCommands.class, "sPop", 0);
        put(ReactiveSetCommands.class, "sPop", 0);
        put(ReactiveSetCommands.class, "sPop", 0);
        put(ReactiveSetCommands.class, "sPop", 0);
        put(ReactiveSetCommands.class, "sMove", 0);
        put(ReactiveSetCommands.class, "sMove", 0, 1);
        put(ReactiveSetCommands.class, "sCard", 0);
        put(ReactiveSetCommands.class, "sCard", 0);
        put(ReactiveSetCommands.class, "sIsMember", 0);
        put(ReactiveSetCommands.class, "sIsMember", 0);
        put(ReactiveSetCommands.class, "sInter", 0);
        put(ReactiveSetCommands.class, "sInter", 0);
        put(ReactiveSetCommands.class, "sInterStore", 0);
        put(ReactiveSetCommands.class, "sInterStore", 0, 1);
        put(ReactiveSetCommands.class, "sUnion", 0);
        put(ReactiveSetCommands.class, "sUnion", 0);
        put(ReactiveSetCommands.class, "sUnionStore", 0);
        put(ReactiveSetCommands.class, "sUnionStore", 0, 1);
        put(ReactiveSetCommands.class, "sDiff", 0);
        put(ReactiveSetCommands.class, "sDiff", 0);
        put(ReactiveSetCommands.class, "sDiffStore", 0);
        put(ReactiveSetCommands.class, "sDiffStore", 0, 1);
        put(ReactiveSetCommands.class, "sMembers", 0);
        put(ReactiveSetCommands.class, "sMembers", 0);
        put(ReactiveSetCommands.class, "sScan", 0);
        put(ReactiveSetCommands.class, "sScan", 0);
        put(ReactiveSetCommands.class, "sScan", 0, 1);
        put(ReactiveSetCommands.class, "sRandMember", 0);
        put(ReactiveSetCommands.class, "sRandMember", 0);
        put(ReactiveSetCommands.class, "sRandMember", 0);

        put(ReactiveZSetCommands.class, "zAdd", 0);
        put(ReactiveZSetCommands.class, "zAdd", 0);
        put(ReactiveZSetCommands.class, "zAdd", 0);
        put(ReactiveZSetCommands.class, "zRem", 0);
        put(ReactiveZSetCommands.class, "zRem", 0);
        put(ReactiveZSetCommands.class, "zRem", 0);
        put(ReactiveZSetCommands.class, "zIncrBy", 0);
        put(ReactiveZSetCommands.class, "zIncrBy", 0);
        put(ReactiveZSetCommands.class, "zRank", 0);
        put(ReactiveZSetCommands.class, "zRevRank", 0);
        put(ReactiveZSetCommands.class, "zRank", 0);
        put(ReactiveZSetCommands.class, "zRange", 0);
        put(ReactiveZSetCommands.class, "zRangeWithScores", 0);
        put(ReactiveZSetCommands.class, "zRevRange", 0);
        put(ReactiveZSetCommands.class, "zRevRangeWithScores", 0);
        put(ReactiveZSetCommands.class, "zRange", 0);
        put(ReactiveZSetCommands.class, "zRangeByScore", 0);
        put(ReactiveZSetCommands.class, "zRangeByScore", 0);
        put(ReactiveZSetCommands.class, "zRangeByScoreWithScores", 0);
        put(ReactiveZSetCommands.class, "zRangeByScoreWithScores", 0);
        put(ReactiveZSetCommands.class, "zRevRangeByScore", 0);
        put(ReactiveZSetCommands.class, "zRevRangeByScore", 0);
        put(ReactiveZSetCommands.class, "zRevRangeByScoreWithScores", 0);
        put(ReactiveZSetCommands.class, "zRevRangeByScoreWithScores", 0);
        put(ReactiveZSetCommands.class, "zRangeByScore", 0);
        put(ReactiveZSetCommands.class, "zScan", 0);
        put(ReactiveZSetCommands.class, "zScan", 0);
        put(ReactiveZSetCommands.class, "zScan", 0, 1);
        put(ReactiveZSetCommands.class, "zCount", 0);
        put(ReactiveZSetCommands.class, "zCount", 0);
        put(ReactiveZSetCommands.class, "zCard", 0);
        put(ReactiveZSetCommands.class, "zCard", 0);
        put(ReactiveZSetCommands.class, "zScore", 0);
        put(ReactiveZSetCommands.class, "zScore", 0);
        put(ReactiveZSetCommands.class, "zRemRangeByRank", 0);
        put(ReactiveZSetCommands.class, "zRemRangeByRank", 0);
        put(ReactiveZSetCommands.class, "zRemRangeByScore", 0);
        put(ReactiveZSetCommands.class, "zRemRangeByScore", 0);
        put(ReactiveZSetCommands.class, "zUnionStore", 0);
        put(ReactiveZSetCommands.class, "zUnionStore", 0, 1);
        put(ReactiveZSetCommands.class, "zUnionStore", 0, 1);
        put(ReactiveZSetCommands.class, "zUnionStore", 0, 1);
        put(ReactiveZSetCommands.class, "zUnionStore", 0, 1);
        put(ReactiveZSetCommands.class, "zUnionStore", 0, 1);
        put(ReactiveZSetCommands.class, "zInterStore", 0);
        put(ReactiveZSetCommands.class, "zInterStore", 0, 1);
        put(ReactiveZSetCommands.class, "zInterStore", 0, 1);
        put(ReactiveZSetCommands.class, "zInterStore", 0, 1);
        put(ReactiveZSetCommands.class, "zInterStore", 0, 1);
        put(ReactiveZSetCommands.class, "zInterStore", 0, 1);
        put(ReactiveZSetCommands.class, "zRangeByLex", 0);
        put(ReactiveZSetCommands.class, "zRangeByLex", 0);
        put(ReactiveZSetCommands.class, "zRangeByLex", 0);
        put(ReactiveZSetCommands.class, "zRevRangeByLex", 0);
        put(ReactiveZSetCommands.class, "zRevRangeByLex", 0);

        put(ReactiveHashCommands.class, "hSet", 0);
        put(ReactiveHashCommands.class, "hSet", 0);
        put(ReactiveHashCommands.class, "hSetNX", 0);
        put(ReactiveHashCommands.class, "hMSet", 0);
        put(ReactiveHashCommands.class, "hGet", 0);
        put(ReactiveHashCommands.class, "hMGet", 0);
        put(ReactiveHashCommands.class, "hMGet", 0);
        put(ReactiveHashCommands.class, "hExists", 0);
        put(ReactiveHashCommands.class, "hExists", 0);
        put(ReactiveHashCommands.class, "hDel", 0);
        put(ReactiveHashCommands.class, "hDel", 0);
        put(ReactiveHashCommands.class, "hDel", 0);
        put(ReactiveHashCommands.class, "hLen", 0);
        put(ReactiveHashCommands.class, "hLen", 0);
        put(ReactiveHashCommands.class, "hKeys", 0);
        put(ReactiveHashCommands.class, "hKeys", 0);
        put(ReactiveHashCommands.class, "hVals", 0);
        put(ReactiveHashCommands.class, "hVals", 0);
        put(ReactiveHashCommands.class, "hGetAll", 0);
        put(ReactiveHashCommands.class, "hGetAll", 0);
        put(ReactiveHashCommands.class, "hScan", 0);
        put(ReactiveHashCommands.class, "hScan", 0);
        put(ReactiveHashCommands.class, "hScan", 0, 1);
        put(ReactiveHashCommands.class, "hStrLen", 0);
        put(ReactiveHashCommands.class, "hStrLen", 0);

        put(ReactiveGeoCommands.class, "geoAdd", 0);
        put(ReactiveGeoCommands.class, "geoAdd", 0);
        put(ReactiveGeoCommands.class, "geoAdd", 0);
        put(ReactiveGeoCommands.class, "geoAdd", 0);
        put(ReactiveGeoCommands.class, "geoDist", 0);
        put(ReactiveGeoCommands.class, "geoDist", 0);
        put(ReactiveGeoCommands.class, "geoDist", 0);
        put(ReactiveGeoCommands.class, "geoHash", 0);
        put(ReactiveGeoCommands.class, "geoHash", 0);
        put(ReactiveGeoCommands.class, "geoHash", 0);
        put(ReactiveGeoCommands.class, "geoPos", 0);
        put(ReactiveGeoCommands.class, "geoPos", 0);
        put(ReactiveGeoCommands.class, "geoPos", 0);
        put(ReactiveGeoCommands.class, "geoRadius", 0);
        put(ReactiveGeoCommands.class, "geoRadius", 0);
        put(ReactiveGeoCommands.class, "geoRadius", 0);
        put(ReactiveGeoCommands.class, "geoRadiusByMember", 0);
        put(ReactiveGeoCommands.class, "geoRadiusByMember", 0);
        put(ReactiveGeoCommands.class, "geoRadiusByMember", 0);

        put(ReactiveHyperLogLogCommands.class, "pfAdd", 0);
        put(ReactiveHyperLogLogCommands.class, "pfAdd", 0);
        put(ReactiveHyperLogLogCommands.class, "pfAdd", 0);
        put(ReactiveHyperLogLogCommands.class, "pfCount", 0);
        put(ReactiveHyperLogLogCommands.class, "pfCount", 0);
        put(ReactiveHyperLogLogCommands.class, "pfCount", 0);
        put(ReactiveHyperLogLogCommands.class, "pfMerge", 0);
        put(ReactiveHyperLogLogCommands.class, "pfMerge", 0, 1);

        put(ReactivePubSubCommands.class, "createSubscription", IDX_RETURN);
        put(ReactivePubSubCommands.class, "publish", 0);
        put(ReactivePubSubCommands.class, "publish", 0);
        put(ReactivePubSubCommands.class, "subscribe", 0);
        put(ReactivePubSubCommands.class, "pSubscribe", 0);

        put(ReactiveScriptingCommands.class, "eval", 3); // use special
        put(ReactiveScriptingCommands.class, "evalSha", 3); // use special
        putSpecial(ReactiveScriptingCommands.class, "eval", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                int numKeys = (int) args[2];
                byte[][] keysAndArgs = (byte[][]) args[3];
                for (int i = 0; i < numKeys; i++) {
                    keysAndArgs[i] = (byte[]) shadow(keysAndArgs[i]);
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putSpecial(ReactiveScriptingCommands.class, "evalSha", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                int numKeys = (int) args[2];
                byte[][] keysAndArgs = (byte[][]) args[3];
                for (int i = 0; i < numKeys; i++) {
                    keysAndArgs[i] = (byte[]) shadow(keysAndArgs[i]);
                }
                return super.invoke(proxy, method, args, target);
            }
        });

        put(ReactiveServerCommands.class, "exists", 0);
        put(ReactiveServerCommands.class, "setClientName", 0);
        put(ReactiveServerCommands.class, "getClientName", IDX_RETURN);
        put(ReactiveServerCommands.class, "getClientList", IDX_RETURN);
        putClusterSpecial(ReactiveServerCommands.class, "killClient", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                String host = (String) args[0];
                int port = (Integer) args[1];
                RedisNode node = RedisNode.newRedisNode()
                        .listeningAt(host, port).build();
                RedisNode shadowNode = (RedisNode) shadow(node);
                args[0] = shadowNode.getHost();
                args[1] = shadowNode.getPort();
                return super.invoke(proxy, method, args, target);
            }
        });

        TargetAwareInvocationHandler shadowKeyProxyInvocationHandler = new TargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                return createShadowKeyProxy(method.invoke(target, args));
            }
        };

        TargetAwareInvocationHandler shadowConnectionProxyInvocationHandler = new TargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                return createShadowConnectionProxy(method.invoke(target, args));
            }
        };
        putSpecial(ReactiveRedisConnection.class, "keyCommands", shadowKeyProxyInvocationHandler);
        putSpecial(ReactiveRedisConnection.class, "stringCommands", shadowKeyProxyInvocationHandler);
        putSpecial(ReactiveRedisConnection.class, "numberCommands", shadowKeyProxyInvocationHandler);
        putSpecial(ReactiveRedisConnection.class, "listCommands", shadowKeyProxyInvocationHandler);
        putSpecial(ReactiveRedisConnection.class, "setCommands", shadowKeyProxyInvocationHandler);
        putSpecial(ReactiveRedisConnection.class, "zSetCommands", shadowKeyProxyInvocationHandler);
        putSpecial(ReactiveRedisConnection.class, "hashCommands", shadowKeyProxyInvocationHandler);
        putSpecial(ReactiveRedisConnection.class, "geoCommands", shadowKeyProxyInvocationHandler);
        putSpecial(ReactiveRedisConnection.class, "hyperLogLogCommands", shadowKeyProxyInvocationHandler);
        putSpecial(ReactiveRedisConnection.class, "pubSubCommands", shadowKeyProxyInvocationHandler);
        putSpecial(ReactiveRedisConnection.class, "scriptingCommands", shadowKeyProxyInvocationHandler);
        putSpecial(ReactiveRedisConnection.class, "serverCommands", shadowKeyProxyInvocationHandler);

        put(ReactiveClusterKeyCommands.class, "keys", 1);
        putClusterSpecial(ReactiveClusterKeyCommands.class, "keys", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                // 针对名称为keys的两个参数的方法，防止 ReactiveClusterKeyCommands 与 ReactiveKeyCommands 的方法冲突导致处理错误
                if (method.getName().equals("keys") && method.getParameterCount() == 2) {
                    args[0] = RedisShadowTable.shadow(args[0]);
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putCluster(ReactiveClusterKeyCommands.class, "randomKey", 0);

        put(ReactiveClusterServerCommands.class, "getClientList", IDX_RETURN);
        putCluster(ReactiveClusterServerCommands.class, "bgReWriteAof", 0);
        putCluster(ReactiveClusterServerCommands.class, "bgSave", 0);
        putCluster(ReactiveClusterServerCommands.class, "lastSave", 0);
        putCluster(ReactiveClusterServerCommands.class, "save", 0);
        putCluster(ReactiveClusterServerCommands.class, "dbSize", 0);
        putCluster(ReactiveClusterServerCommands.class, "flushDb", 0);
        putCluster(ReactiveClusterServerCommands.class, "flushAll", 0);
        putCluster(ReactiveClusterServerCommands.class, "info", 0);
        putCluster(ReactiveClusterServerCommands.class, "info", 0);
        putCluster(ReactiveClusterServerCommands.class, "getConfig", 0);
        putCluster(ReactiveClusterServerCommands.class, "setConfig", 0);
        putCluster(ReactiveClusterServerCommands.class, "resetConfigStats", 0);
        putCluster(ReactiveClusterServerCommands.class, "time", 0);
        putCluster(ReactiveClusterServerCommands.class, "getClientList", 0);

        putCluster(ReactiveRedisClusterConnection.class, "ping", 0);
        putClusterSpecial(ReactiveRedisClusterConnection.class, "keyCommands", shadowConnectionProxyInvocationHandler);
        // putClusterSpecial(ReactiveRedisClusterConnection.class, "stringCommands", shadowConnectionProxyInvocationHandler);
        // putClusterSpecial(ReactiveRedisClusterConnection.class, "numberCommands", shadowConnectionProxyInvocationHandler);
        // putClusterSpecial(ReactiveRedisClusterConnection.class, "listCommands", shadowConnectionProxyInvocationHandler);
        // putClusterSpecial(ReactiveRedisClusterConnection.class, "setCommands", shadowConnectionProxyInvocationHandler);
        // putClusterSpecial(ReactiveRedisClusterConnection.class, "zSetCommands", shadowConnectionProxyInvocationHandler);
        // putClusterSpecial(ReactiveRedisClusterConnection.class, "hashCommands", shadowConnectionProxyInvocationHandler);
        // putClusterSpecial(ReactiveRedisClusterConnection.class, "geoCommands", shadowConnectionProxyInvocationHandler);
        // putClusterSpecial(ReactiveRedisClusterConnection.class, "hyperLogLogCommands", shadowConnectionProxyInvocationHandler);
        putClusterSpecial(ReactiveRedisClusterConnection.class, "serverCommands", shadowConnectionProxyInvocationHandler);
    }

    private static void put(Class<?> clazz, String methodName, int... keyIndexes) {
        KEY_TABLE.computeIfAbsent(clazz, k -> new LinkedHashMap<>());
        Map<String, int[]> classKeyTable = KEY_TABLE.get(clazz);
        classKeyTable.put(methodName, keyIndexes);
    }

    private static void putSpecial(Class<?> clazz, String methodName, TargetAwareInvocationHandler invocationHandler) {
        KEY_SPECIAL_TABLE.computeIfAbsent(clazz, k -> new LinkedHashMap<>());
        Map<String, TargetAwareInvocationHandler> classKeyTable = KEY_SPECIAL_TABLE.get(clazz);
        classKeyTable.put(methodName, invocationHandler);
    }

    private static void putTTL(Class<?> clazz, String methodName, int... keyIndexes) {
        TTL_TABLE.computeIfAbsent(clazz, k -> new LinkedHashMap<>());
        Map<String, int[]> classKeyTable = TTL_TABLE.get(clazz);
        classKeyTable.put(methodName, keyIndexes);
    }

    private static void putTTLSpecial(Class<?> clazz, String methodName, TargetAwareInvocationHandler invocationHandler) {
        TTL_SPECIAL_TABLE.computeIfAbsent(clazz, k -> new LinkedHashMap<>());
        Map<String, TargetAwareInvocationHandler> classKeyTable = TTL_SPECIAL_TABLE.get(clazz);
        classKeyTable.put(methodName, invocationHandler);
    }

    private static void putCluster(Class<?> clazz, String methodName, int... keyIndexes) {
        CLUSTER_TABLE.computeIfAbsent(clazz, k -> new LinkedHashMap<>());
        Map<String, int[]> classKeyTable = CLUSTER_TABLE.get(clazz);
        classKeyTable.put(methodName, keyIndexes);
    }

    private static void putClusterSpecial(Class<?> clazz, String methodName, TargetAwareInvocationHandler invocationHandler) {
        CLUSTER_SPECIAL_TABLE.computeIfAbsent(clazz, k -> new LinkedHashMap<>());
        Map<String, TargetAwareInvocationHandler> classKeyTable = CLUSTER_SPECIAL_TABLE.get(clazz);
        classKeyTable.put(methodName, invocationHandler);
    }

    public static Object shadowTTL(Object key, long millis) {
        if (key == null) {
            return null;
        }
        // 不处理
        else if (millis == -1) {
            return key;
        }
        else if (key instanceof Long) {
            return Math.min((Long) key, millis);
        }
        else if (key instanceof Expiration) {
            long ttl = Math.min(((Expiration) key).getExpirationTime(), millis);
            return Expiration.milliseconds(ttl);
        }
        // reactive
        else if (key instanceof Duration) {
            long ttl = Math.min(((Duration) key).toMillis(), millis);
            return Duration.ofMillis(ttl);
        }
        else if (key instanceof Instant) {
            long ttl = Math.min(((Instant) key).toEpochMilli(), millis);
            return Instant.ofEpochMilli(ttl);
        }
        else if (key instanceof ReactiveKeyCommands.ExpireCommand) {
            Reflect reflect = Reflect.on(key);
            Object timeout = reflect.get("timeout");
            timeout = shadowTTL(timeout, millis);
            // 直接设置源对象
            reflect.set("timeout", timeout);
            return key;
        }
        else if (key instanceof ReactiveKeyCommands.ExpireAtCommand) {
            Reflect reflect = Reflect.on(key);
            Object expireAt = reflect.get("expireAt");
            expireAt = shadowTTL(expireAt, millis);
            // 直接设置源对象
            reflect.set("expireAt", expireAt);
            return key;
        }
        else if (key instanceof ReactiveStringCommands.SetCommand) {
            Reflect reflect = Reflect.on(key);
            Object expiration = reflect.get("expiration");
            expiration = shadowTTL(expiration, millis);
            // 直接设置源对象
            reflect.set("expiration", expiration);
            return key;
        }
        else if (key instanceof Publisher) {
            Publisher<?> publisher = (Publisher<?>) key;
            if (publisher instanceof Mono) {
                return Mono.from(publisher).map(k -> shadowTTL(k, millis));
            }
            else if (publisher instanceof Flux) {
                return Flux.from(publisher).map(k -> shadowTTL(k, millis));
            }
            else {
                log(key);
                return key;
            }
        }
        // command bytes
        else if (key instanceof byte[]) {
            long ttl = Long.parseLong(new String((byte[]) key));
            long shadowTTL = (long) shadowTTL(ttl, millis);
            return Long.toString(shadowTTL).getBytes();
        }
        else {
            log(key);
            return key;
        }
    }

    public static Object shadow(Object key) {
        if (key == null) {
            return null;
        }
        else if (key instanceof CharSequence) {
            return ShadowKey.shadow(((CharSequence) key).toString());
        }
        else if (key instanceof String) {
            return ShadowKey.shadow((String) key);
        }
        else if (key instanceof byte[][]) {
            return ShadowKey.shadow((byte[][]) key);
        }
        else if (key instanceof byte[]) {
            return ShadowKey.shadow((byte[]) key);
        }
        else if (key instanceof ScanOptions) {
            ScanOptions scanOptions = (ScanOptions) key;
            ScanOptions.ScanOptionsBuilder builder = ScanOptions.scanOptions();
            if (scanOptions.getCount() != null) {
                builder.count(scanOptions.getCount());
            }
            if (scanOptions.getPattern() != null) {
                builder.match((String) shadow(scanOptions.getPattern()));
            }
            return builder.build();
        }
        else if (key instanceof SortParameters) {
            return new ShadowSortParameters((SortParameters) key);
        }
        else if (key instanceof Map) {
            Map map = (Map) key;
            if (map.isEmpty()) {
                return map;
            }
            Object testKey = map.keySet().iterator().next();
            Object testValue = map.get(testKey);
            // RedisHashCommands
            // byte[], byte[]
            if (testKey instanceof byte[] && testValue instanceof byte[]) {
                Map<byte[], byte[]> param = new LinkedHashMap<>();
                for (Object k : map.keySet()) {
                    Object v = map.get(k);
                    param.put((byte[]) shadow(k), (byte[]) v);
                }
                return param;
            }
            // RedisClusterCommands
            // Map<RedisClusterNode, Collection<RedisClusterNode>>
            else if (testKey instanceof RedisClusterNode) {
                Map<RedisClusterNode, Collection<RedisClusterNode>> param = new LinkedHashMap<>();
                for (Object k : map.keySet()) {
                    Object v = map.get(k);
                    param.put((RedisClusterNode) shadow(k), (Collection<RedisClusterNode>) shadow(v));
                }
                return param;
            }
            // ReactiveStringCommands
            // Map<ByteBuffer, ByteBuffer>
            if (testKey instanceof ByteBuffer && testValue instanceof ByteBuffer) {
                Map<ByteBuffer, ByteBuffer> param = new LinkedHashMap<>();
                for (Object k : map.keySet()) {
                    Object v = map.get(k);
                    param.put((ByteBuffer) shadow(k), (ByteBuffer) v);
                }
                return param;
            }
            else {
                log(key);
                return key;
            }
        }
        else if (key instanceof MessageListener) {
            return new ShadowMessageListener((MessageListener) key);
        }
        else if (key instanceof Subscription) {
            return new ShadowSubscription((Subscription) key);
        }
        else if (key instanceof List) {
            List<Object> param = new ArrayList<>();
            List<Object> objects = (List<Object>) key;
            for (Object object : objects) {
                object = shadow(object);
                param.add(object);
            }
            return param;
        }
        else if (key instanceof Collection) {
            List<Object> param = new ArrayList<>();
            List<Object> objects = (List<Object>) key;
            for (Object object : objects) {
                object = shadow(object);
                param.add(object);
            }
            return param;
        }
        else if (key instanceof Iterable) {
            List<Object> param = new ArrayList<>();
            Iterator<?> iterator = ((Iterable<?>) key).iterator();
            while (iterator.hasNext()) {
                Object next = iterator.next();
                next = shadow(next);
                param.add(next);
            }
            return param;
        }
        else if (key instanceof RedisClientInfo) {
            Properties clientProperties = Reflect.on(key).get("clientProperties");
            Properties properties = new Properties();
            properties.putAll(clientProperties);
            String name = (String) clientProperties.get("name"); // RedisClientInfo.INFO.CONNECTION_NAME
            if (name != null && !name.trim().isEmpty()) {
                properties.put("name", shadow(name));
            }
            return new RedisClientInfo(properties);
        }
        else if (key instanceof RedisClusterNode) {
            RedisClusterNode redisClusterNode = (RedisClusterNode) key;
            RedisNodeInfo node = new RedisNodeInfo()
                    .setHost(redisClusterNode.getHost())
                    .setPort(redisClusterNode.getPort())
                    .setMaster(redisClusterNode.getMasterId());
            RedisNodeInfo tempNode = ShadowNode.shadow(node);
            if (tempNode.getHost() == null) {
                tempNode.setHost(redisClusterNode.getHost());
            }
            if (tempNode.getPort() == null) {
                tempNode.setPort(redisClusterNode.getPort());
            }
            return RedisClusterNode.newRedisClusterNode()
                    .withFlags(redisClusterNode.getFlags())
                    .serving(redisClusterNode.getSlotRange())
                    .linkState(redisClusterNode.getLinkState())
                    .withId(redisClusterNode.getId())
                    .withName(redisClusterNode.getName())
                    .listeningAt(tempNode.getHost(), tempNode.getPort())
                    .promotedAs(redisClusterNode.getType())
                    .slaveOf(redisClusterNode.getMasterId())
                    .build();
        }
        else if (key instanceof RedisServer) {
            RedisServer redisServer = (RedisServer) key;
            RedisNodeInfo node = new RedisNodeInfo()
                    .setHost(redisServer.getHost())
                    .setPort(redisServer.getPort())
                    .setMaster(redisServer.getMasterId());
            RedisNodeInfo tempNode = ShadowNode.shadow(node);
            if (tempNode.getHost() == null) {
                tempNode.setHost(redisServer.getHost());
            }
            if (tempNode.getPort() == null) {
                tempNode.setPort(redisServer.getPort());
            }
            Properties properties = Reflect.on(redisServer).get("properties");
            Properties shadowProperties = new Properties();
            shadowProperties.putAll(properties);
            String name = (String) properties.get("name"); // RedisServer.INFO.NAME
            String ip = (String) properties.get("ip"); // RedisServer.INFO.HOST
            String port = (String) properties.get("port"); // RedisServer.INFO.PORT
            if (name != null && !name.trim().isEmpty()) {
                shadowProperties.put("name", shadow(name));
            }
            if (ip != null && !ip.trim().isEmpty()) {
                shadowProperties.put("ip", tempNode.getHost());
            }
            if (port != null && !port.trim().isEmpty()) {
                shadowProperties.put("port", tempNode.getPort());
            }
            RedisServer shadowRedisServer = new RedisServer(tempNode.getHost(), tempNode.getPort(), shadowProperties);
            shadowRedisServer.setId(redisServer.getId());
            shadowRedisServer.setName((String) shadow(redisServer.getName()));
            return shadowRedisServer;
        }
        else if (key instanceof RedisNode) {
            RedisNode redisNode = (RedisNode) key;
            RedisNodeInfo node = new RedisNodeInfo()
                    .setHost(redisNode.getHost())
                    .setPort(redisNode.getPort())
                    .setMaster(redisNode.getMasterId());
            RedisNodeInfo tempNode = ShadowNode.shadow(node);
            if (tempNode.getHost() == null) {
                tempNode.setHost(redisNode.getHost());
            }
            if (tempNode.getPort() == null) {
                tempNode.setPort(redisNode.getPort());
            }
            return RedisNode.newRedisNode()
                    .withId(redisNode.getId())
                    .withName(redisNode.getName())
                    .listeningAt(tempNode.getHost(), tempNode.getPort())
                    .promotedAs(redisNode.getType())
                    .slaveOf(redisNode.getMasterId())
                    .build();
        }
        else if (key instanceof NamedNode) {
            return new ShadowNamedNode((NamedNode) key);
        }
        // reactive
        else if (key instanceof ByteBuffer[]) {
            ByteBuffer[] byteBuffers = (ByteBuffer[]) key;
            ByteBuffer[] shadowByteBuffers = new ByteBuffer[byteBuffers.length];
            for (int i = 0; i < byteBuffers.length; i++) {
                shadowByteBuffers[i] = (ByteBuffer) shadow(byteBuffers[i]);
            }
            return shadowByteBuffers;
        }
        else if (key instanceof ByteBuffer) {
            ByteBuffer byteBuffer = (ByteBuffer) key;
            byte[] bytes = new byte[byteBuffer.remaining()];
            byteBuffer.get(bytes);
            bytes = (byte[]) shadow(bytes);
            // TODO 暂不考虑怎么返回对应的direct
            if (byteBuffer.isDirect()) {
                Reflect.on(byteBuffer).call("cleaner").call("clean");
            }
            return ByteBuffer.wrap(bytes);
        }
        else if (key instanceof Publisher) {
            Publisher<?> publisher = (Publisher<?>) key;
            if (publisher instanceof Mono) {
                return Mono.from(publisher).map(k -> shadow(k));
            }
            else if (publisher instanceof Flux) {
                return Flux.from(publisher).map(k -> shadow(k));
            }
            else {
                log(key);
                return key;
            }
        }
        else if (key instanceof ReactiveStringCommands.MSetCommand) {
            Reflect reflect = Reflect.on(key);
            Object keyValuePairs = reflect.get("keyValuePairs");
            keyValuePairs = shadow(keyValuePairs);
            // 直接修改源对象
            reflect.set("keyValuePairs", keyValuePairs);
            return key;
        }
        else if (key instanceof ReactiveListCommands.BPopCommand) {
            Reflect reflect = Reflect.on(key);
            Object keys = reflect.get("keys");
            keys = shadow(keys);
            // 直接修改源对象
            reflect.set("keys", keys);
            return key;
        }
        else if (key instanceof ReactiveListCommands.RPopLPushCommand
                || key instanceof ReactiveListCommands.BRPopLPushCommand
                || key instanceof ReactiveSetCommands.SMoveCommand) {
            Reflect reflect = Reflect.on(key);
            Object originKey = reflect.get("key");
            originKey = shadow(originKey);
            // 直接修改源对象
            reflect.set("key", originKey);

            Object destination = reflect.get("destination");
            destination = shadow(destination);
            // 直接修改源对象
            reflect.set("destination", destination);

            return key;
        }
        else if (key instanceof ReactiveSetCommands.SInterCommand
                || key instanceof ReactiveSetCommands.SUnionCommand
                || key instanceof ReactiveSetCommands.SDiffCommand
                || key instanceof ReactiveHyperLogLogCommands.PfCountCommand) {
            Reflect reflect = Reflect.on(key);
            Object keys = reflect.get("keys");
            keys = shadow(keys);
            // 直接修改源对象
            reflect.set("keys", keys);
            return key;
        }
        else if (key instanceof ReactiveSetCommands.SInterStoreCommand
                || key instanceof ReactiveSetCommands.SUnionStoreCommand
                || key instanceof ReactiveSetCommands.SDiffStoreCommand) {
            Reflect reflect = Reflect.on(key);
            Object originKey = reflect.get("key");
            originKey = shadow(originKey);
            // 直接修改源对象
            reflect.set("key", originKey);

            Object keys = reflect.get("keys");
            keys = shadow(keys);
            // 直接修改源对象
            reflect.set("keys", keys);
            return key;
        }
        else if (key instanceof ReactiveZSetCommands.ZUnionStoreCommand
                || key instanceof ReactiveZSetCommands.ZInterStoreCommand
                || key instanceof ReactiveHyperLogLogCommands.PfMergeCommand) {
            Reflect reflect = Reflect.on(key);
            Object originKey = reflect.get("key");
            originKey = shadow(originKey);
            // 直接修改源对象
            reflect.set("key", originKey);

            Object sourceKeys = reflect.get("sourceKeys");
            sourceKeys = shadow(sourceKeys);
            // 直接修改源对象
            reflect.set("sourceKeys", sourceKeys);
            return key;
        }
        else if (key instanceof ReactiveGeoCommands.GeoRadiusCommand
                || key instanceof ReactiveGeoCommands.GeoRadiusByMemberCommand) {
            Reflect reflect = Reflect.on(key);
            Object originKey = reflect.get("key");
            originKey = shadow(originKey);
            // 直接修改源对象
            reflect.set("key", originKey);

            Object store = reflect.get("store");
            store = shadow(store);
            // 直接修改源对象
            reflect.set("store", store);

            Object storeDist = reflect.get("storeDist");
            storeDist = shadow(storeDist);
            // 直接修改源对象
            reflect.set("storeDist", storeDist);
            return key;
        }
        else if (key instanceof ReactiveRedisConnection.KeyScanCommand) {
            Reflect reflect = Reflect.on(key);
            Object originKey = reflect.get("key");
            originKey = shadow(originKey);
            // 直接修改源对象
            reflect.set("key", originKey);

            Object options = reflect.get("options");
            options = shadow(options);
            // 直接修改源对象
            reflect.set("options", options);
            return key;
        }
        else if (key instanceof ReactiveRedisConnection.KeyCommand) {
            Reflect reflect = Reflect.on(key);
            Object originKey = reflect.get("key");
            originKey = shadow(originKey);
            // 直接修改源对象
            reflect.set("key", originKey);
            return key;
        }
        else if (key instanceof ReactiveSubscription) {
            return new ShadowReactiveSubscription((ReactiveSubscription) key);
        }
        else {
            log(key);
            return key;
        }
    }

    private static void log(Object key) {
        Loggers.SHADOW.warn("Unsupported to shadow redis key: {}", key);
    }

    public static <T> T createShadowKeyProxy(T target) {
        if (target instanceof ShadowRedisConnectionProxy) {
            return target;
        }
        Set<Class<?>> interfaces = new LinkedHashSet<>();
        Class<?> clazz = target.getClass();
        while (clazz != null && clazz != Object.class) {
            interfaces.addAll(Arrays.asList(clazz.getInterfaces()));
            clazz = clazz.getSuperclass();
        }
        if (target instanceof RedisConnection) {
            interfaces.add(DecoratedRedisConnection.class);
            interfaces.add(ShadowRedisConnectionProxy.class);
        }
        return (T) Proxy.newProxyInstance(target.getClass().getClassLoader(), interfaces.toArray(new Class[0]), new ShadowKeyInvocationHandler(target));
    }

    public static <T> T createShadowConnectionProxy(T target) {
        Set<Class<?>> interfaces = new LinkedHashSet<>();
        Class<?> clazz = target.getClass();
        while (clazz != null && clazz != Object.class) {
            interfaces.addAll(Arrays.asList(clazz.getInterfaces()));
            clazz = clazz.getSuperclass();
        }
        if (target instanceof RedisConnection) {
            interfaces.add(DecoratedRedisConnection.class);
            interfaces.add(ShadowRedisConnectionProxy.class);
        }
        return (T) Proxy.newProxyInstance(target.getClass().getClassLoader(), interfaces.toArray(new Class[0]), new ShadowConnectionInvocationHandler(target));
    }

}
