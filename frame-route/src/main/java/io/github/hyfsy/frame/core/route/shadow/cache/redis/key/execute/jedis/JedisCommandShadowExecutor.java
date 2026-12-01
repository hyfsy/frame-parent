package io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.jedis;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.ResultShadowInvocationHandler;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowInfoSupplier;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.DefaultTargetAwareInvocationHandler;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.RedisShadowTable;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.TargetAwareInvocationHandler;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.ShadowExecutor;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.ShadowResult;
import io.lettuce.core.protocol.CommandType;
import redis.clients.jedis.Protocol;

import java.lang.reflect.Method;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class JedisCommandShadowExecutor implements ShadowExecutor {

    // type -> name -> object(int[]/TargetAware)
    static Map<Type , Map<String, Object>> table = new LinkedHashMap<>();

    {
        // jedis独有
        putTableIdx(Type.KEY, "RENAMEX", 0, 1);
        putTableIdx(Type.KEY, "SUBSTR", 0);
        // lettuce独有
        putTableIdx(Type.KEY, "XADD", 0);
        putTableIdx(Type.KEY, "XRANGE", 0);
        putTable(Type.KEY, "XREAD", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                int startIdx = -1;
                int count = -1;
                for (int i = 0; i < args.length; i++) {
                    Object arg = args[i];
                    if (!(arg instanceof byte[])) {
                        continue;
                    }
                    String s = new String((byte[]) arg);
                    if (s.equalsIgnoreCase("COUNT")) {
                        count = Integer.parseInt(new String((byte[]) args[i + 1]));
                        i++;
                    }
                    else if (s.equalsIgnoreCase("BLOCK")) {
                        i++;
                    }
                    else if (s.equalsIgnoreCase("STREAMS")) {
                        if (count == -1) {
                            count = 1;
                        }
                        startIdx = i + 1;
                        break;
                    }
                }

                for (int i = 0; i < count; i++) {
                    args[startIdx + i] = RedisShadowTable.shadow(args[startIdx + i]); // keys
                }

                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "XACK", 0);
        putTable(Type.KEY, "XCLAIM", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                args[0] = RedisShadowTable.shadow(args[0]); // key
                if (args.length > 6) {
                    for (int i = 6; i < args.length; i++) {
                        Object arg = args[i];
                        if (arg instanceof byte[]) {
                            String s = new String((byte[]) arg);
                            if (s.equalsIgnoreCase("TIME")) {
                                long shadowMillisTTL = ShadowInfoSupplier.getShadowMillisTTL();
                                if (shadowMillisTTL != -1) {
                                    long shadowCurrentTimeMillis = System.currentTimeMillis() + shadowMillisTTL;
                                    // byte[]
                                    args[i + 1] = RedisShadowTable.shadowTTL(args[i + 1], shadowCurrentTimeMillis);; // ttl
                                }
                                break;
                            }
                        }
                    }
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "XGROUP");
        putTableIdx(Type.KEY, "ROLE");
        putTable(Type.KEY, "XREADGROUP", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                int startIdx = -1;
                int count = -1;
                for (int i = 0; i < args.length; i++) {
                    Object arg = args[i];
                    if (!(arg instanceof byte[])) {
                        continue;
                    }
                    String s = new String((byte[]) arg);
                    if (s.equalsIgnoreCase("COUNT")) {
                        count = Integer.parseInt(new String((byte[]) args[i + 1]));
                        i++;
                    }
                    else if (s.equalsIgnoreCase("GROUP")) {
                        i += 2;
                    }
                    else if (s.equalsIgnoreCase("BLOCK")) {
                        i++;
                    }
                    else if (s.equalsIgnoreCase("CLAIM")) {
                        i++;
                    }
                    else if (s.equalsIgnoreCase("STREAMS")) {
                        if (count == -1) {
                            count = 1;
                        }
                        startIdx = i + 1;
                        break;
                    }
                }

                for (int i = 0; i < count; i++) {
                    args[startIdx + i] = RedisShadowTable.shadow(args[startIdx + i]); // keys
                }

                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "COMMAND");
        putTableIdx(Type.KEY, "GEOENCODE"); // redis没有此命令，lettuce存在
        putTable(Type.KEY, "UNLINK", new AllShadowKeyInvocationHandler());
        putTableIdx(Type.KEY, "XTRIM", 0);
        putTableIdx(Type.KEY, "XPENDING", 0);
        putTableIdx(Type.KEY, "HSTRLEN", 0);
        putTableIdx(Type.KEY, "XLEN", 0);
        putTable(Type.KEY, "BZPOPMIN", new RangeShadowKeyInvocationHandler(l -> l - 1)); // keys timeout
        putTableIdx(Type.KEY, "XDEL", 0);
        putTableIdx(Type.KEY, "ZPOPMAX", 0);
        putTableIdx(Type.KEY, "GEORADIUS_RO", 0);
        putTableIdx(Type.KEY, "XREVRANGE", 0);
        putTableIdx(Type.KEY, "ZPOPMIN", 0);
        putTable(Type.KEY, "BZPOPMAX", new RangeShadowKeyInvocationHandler(l -> l - 1)); // keys timeout
        putTableIdx(Type.KEY, "GEORADIUSBYMEMBER_RO", 0);
        putTableIdx(Type.KEY, "SWAPDB");
        putTable(Type.KEY, "TOUCH", new AllShadowKeyInvocationHandler());
        putTableIdx(Type.KEY, "READWRITE");
        putTableIdx(Type.KEY, "MYID");
        putTableIdx(Type.KEY, "GEODECODE"); // redis没有此命令，lettuce存在
        putTableIdx(Type.KEY, "XINFO");
        // 通用
        putTableIdx(Type.KEY, "LRANGE", 0);
        putTable(Type.KEY, "PEXPIREAT", new TTLShadowKeyInvocationHandler(0, 1, true, false));
        putTableIdx(Type.KEY, "ECHO");
        putTableIdx(Type.KEY, "BITFIELD", 0);
        putTableIdx(Type.KEY, "HMSET", 0);
        putTableIdx(Type.KEY, "RPOPLPUSH", 0, 1);
        putTableIdx(Type.KEY, "LLEN", 0);
        putTableIdx(Type.KEY, "HMGET", 0);
        putTableIdx(Type.KEY, "HGETALL", 0);
        putTableIdx(Type.KEY, "RPUSHX", 0);
        putTable(Type.KEY, "PSETEX", new TTLShadowKeyInvocationHandler(0, 1, false, false));
        putTableIdx(Type.KEY, "SMOVE", 0, 1);
        putTableIdx(Type.KEY, "SETRANGE", 0);
        putTableIdx(Type.KEY, "DISCARD");
        putTable(Type.KEY, "EXPIREAT", new TTLShadowKeyInvocationHandler(0, 1, true, true));
        putTableIdx(Type.KEY, "ZRANGEBYSCORE", 0);
        putTableIdx(Type.KEY, "FLUSHDB");
        putTableIdx(Type.KEY, "ZREVRANK", 0);
        putTableIdx(Type.KEY, "CLUSTER");
        putTableIdx(Type.KEY, "TYPE", 0);
        putTableIdx(Type.KEY, "SMEMBERS", 0);
        putTableIdx(Type.KEY, "ZSCORE", 0);
        putTable(Type.KEY, "PFMERGE", new AllShadowKeyInvocationHandler());
        putTableIdx(Type.KEY, "HKEYS", 0);
        putTable(Type.KEY, "BRPOP", new RangeShadowKeyInvocationHandler(l -> l - 1));
        putTableIdx(Type.KEY, "PUBLISH", 0);
        putTableIdx(Type.KEY, "STRLEN", 0);
        putTableIdx(Type.KEY, "ZREMRANGEBYSCORE", 0);
        putTableIdx(Type.KEY, "LPUSH", 0);
        putTableIdx(Type.KEY, "ZRANGE", 0);
        putTableIdx(Type.KEY, "GET", 0);
        putTableIdx(Type.KEY, "LTRIM", 0);
        putTableIdx(Type.KEY, "BGREWRITEAOF");
        putTable(Type.KEY, "BRPOPLPUSH", new RangeShadowKeyInvocationHandler(l -> l - 1));
        putTableIdx(Type.KEY, "SETNX", 0);
        putTableIdx(Type.KEY, "LINDEX", 0);
        putTable(Type.KEY, "SET", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                args[0] = RedisShadowTable.shadow(args[0]);

                TargetAwareInvocationHandler delegateHandler = new RangeShadowKeyInvocationHandler(l -> 0); // only first

                if (args.length > 3) {
                    for (int i = 0; i < args.length; i++) {
                        Object arg = args[i];
                        if (!(arg instanceof byte[])) {
                            continue;
                        }
                        String s = new String((byte[]) arg);
                        if (s.equalsIgnoreCase("IFEQ")) {
                            i++;
                        } else if (s.equalsIgnoreCase("IFNE")) {
                            i++;
                        } else if (s.equalsIgnoreCase("IFDEQ")) {
                            i++;
                        } else if (s.equalsIgnoreCase("IFDNE")) {
                            i++;
                        } else if (s.equalsIgnoreCase("EX")) {
                            delegateHandler = new TTLShadowKeyInvocationHandler(0, i + 1, false, true);
                            break;
                        } else if (s.equalsIgnoreCase("PX")) {
                            delegateHandler = new TTLShadowKeyInvocationHandler(0, i + 1, false, false);
                            break;
                        } else if (s.equalsIgnoreCase("EXAT")) {
                            delegateHandler = new TTLShadowKeyInvocationHandler(0, i + 1, true, true);
                            break;
                        } else if (s.equalsIgnoreCase("PXAT")) {
                            delegateHandler = new TTLShadowKeyInvocationHandler(0, i + 1, true, false);
                            break;
                        }
                    }
                }

                if (delegateHandler != null) {
                    return delegateHandler.invoke(proxy, method, args, target);
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "PFADD", 0);
        putTableIdx(Type.KEY, "GEODIST", 0);
        putTableIdx(Type.KEY, "LPOP", 0);
        putTableIdx(Type.KEY, "MONITOR");
        putTable(Type.KEY, "WATCH", new AllShadowKeyInvocationHandler());
        putTableIdx(Type.KEY, "MSETNX", 0);
        putTable(Type.KEY, "SUNION", new AllShadowKeyInvocationHandler());
        putTable(Type.KEY, "BITOP", new RangeShadowKeyInvocationHandler(l -> 1, l -> l));
        putTableIdx(Type.KEY, "HINCRBY", 0);
        putTableIdx(Type.KEY, "SCARD", 0);
        putTableIdx(Type.KEY, "SLOWLOG");
        putTableIdx(Type.KEY, "LSET", 0);
        putTableIdx(Type.KEY, "ASKING");
        putTableIdx(Type.KEY, "PING");
        putTableIdx(Type.KEY, "GETSET", 0);
        putTableIdx(Type.KEY, "INCRBY", 0);
        putTable(Type.KEY, "RANDOMKEY", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                Object result = super.invoke(proxy, method, args, target);
                result = RedisShadowTable.shadow(result);
                return result;
            }
        });
        putTableIdx(Type.KEY, "LINSERT", 0);
        putTable(Type.KEY, "RESTORE", new TTLShadowKeyInvocationHandler(0, 1, false, false));
        putTableIdx(Type.KEY, "PTTL", 0);
        putTable(Type.KEY, "GEORADIUS", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                args[0] = RedisShadowTable.shadow(args[0]);
                if (args.length > 4) {
                    for (int i = 4; i < args.length; i++) {
                        Object arg = args[i];
                        if (!(arg instanceof byte[])) {
                            continue;
                        }
                        String s = new String((byte[]) arg);
                        if (s.equalsIgnoreCase("STORE")) {
                            args[i + 1] = RedisShadowTable.shadow(args[i + 1]);
                            i++;
                        }
                        else if (s.equalsIgnoreCase("STOREDIST")) {
                            args[i + 1] = RedisShadowTable.shadow(args[i + 1]);
                            i++;
                        }
                    }
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "ZREMRANGEBYRANK", 0);
        putTableIdx(Type.KEY, "SAVE");
        putTable(Type.KEY, "SCAN", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                args[0] = RedisShadowTable.shadow(args[0]);
                if (args.length > 1) {
                    for (int i = 1; i < args.length; i++) {
                        Object arg = args[i];
                        if (!(arg instanceof byte[])) {
                            continue;
                        }
                        String s = new String((byte[]) arg);
                        if (s.equalsIgnoreCase("MATCH")) {
                            args[i + 1] = RedisShadowTable.shadow(args[i + 1]);
                            break;
                        }
                        else if (s.equalsIgnoreCase("COUNT")) {
                            i++;
                        }
                        else if (s.equalsIgnoreCase("TYPE")) {
                            i++;
                        }
                    }
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "ZLEXCOUNT", 0);
        putTableIdx(Type.KEY, "WAIT");
        putTableIdx(Type.KEY, "SREM", 0);
        putTable(Type.KEY, "PSUBSCRIBE", new AllShadowKeyInvocationHandler());
        putTable(Type.KEY, "BLPOP", new RangeShadowKeyInvocationHandler(l -> l - 1));
        putTableIdx(Type.KEY, "SADD", 0);
        putTableIdx(Type.KEY, "ZINCRBY", 0);
        putTableIdx(Type.KEY, "ZRANGEBYLEX", 0);
        putTableIdx(Type.KEY, "QUIT");
        putTable(Type.KEY, "SDIFF", new AllShadowKeyInvocationHandler());
        putTableIdx(Type.KEY, "ZREVRANGEBYSCORE", 0);
        putTable(Type.KEY, "MIGRATE", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                args[2] = RedisShadowTable.shadow(args[2]);
                if (args.length > 5) {
                    for (int i = 5; i < args.length; i++) {
                        Object arg = args[i];
                        if (!(arg instanceof byte[])) {
                            continue;
                        }
                        String s = new String((byte[]) arg);
                        if (s.equalsIgnoreCase("AUTH")) {
                            i++;
                        }
                        else if (s.equalsIgnoreCase("AUTH2")) {
                            i += 2;
                        }
                        else if (s.equalsIgnoreCase("KEYS")) {
                            for (int j = i + 1; j < args.length; j++) {
                                args[j] = RedisShadowTable.shadow(args[j]);
                            }
                            break;
                        }
                    }
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "APPEND", 0);
        putTable(Type.KEY, "GEORADIUSBYMEMBER", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                args[0] = RedisShadowTable.shadow(args[0]);
                if (args.length > 3) {
                    for (int i = 3; i < args.length; i++) {
                        Object arg = args[i];
                        if (!(arg instanceof byte[])) {
                            continue;
                        }
                        String s = new String((byte[]) arg);
                        if (s.equalsIgnoreCase("STORE")) {
                            args[i + 1] = RedisShadowTable.shadow(args[i + 1]);
                            i++;
                        }
                        else if (s.equalsIgnoreCase("STOREDIST")) {
                            args[i + 1] = RedisShadowTable.shadow(args[i + 1]);
                            i++;
                        }
                    }
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTable(Type.KEY, "SELECT", new TargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                return null; // 不操作
            }
        });
        putTableIdx(Type.KEY, "CLIENT");
        putTable(Type.KEY, "SUNIONSTORE", new AllShadowKeyInvocationHandler());
        putTableIdx(Type.KEY, "PUBSUB");
        putTableIdx(Type.KEY, "ZREVRANGE", 0);
        putTableIdx(Type.KEY, "INCR", 0);
        putTableIdx(Type.KEY, "ZCARD", 0);
        putTableIdx(Type.KEY, "ZREVRANGEBYLEX", 0);
        putTableIdx(Type.KEY, "GEOPOS", 0);
        putTableIdx(Type.KEY, "MULTI");
        putTableIdx(Type.KEY, "HDEL", 0);
        putTable(Type.KEY, "SINTER", new AllShadowKeyInvocationHandler());
        putTable(Type.KEY, "PFCOUNT", new AllShadowKeyInvocationHandler());
        putTable(Type.KEY, "RENAMENX", new AllShadowKeyInvocationHandler());
        putTableIdx(Type.KEY, "HLEN", 0);
        putTableIdx(Type.KEY, "INFO");
        putTableIdx(Type.KEY, "LREM", 0);
        putTableIdx(Type.KEY, "LPUSHX", 0);
        putTable(Type.KEY, "SINTERSTORE", new AllShadowKeyInvocationHandler());
        putTableIdx(Type.KEY, "CONFIG");
        putTable(Type.KEY, "ZINTERSTORE", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                args[0] = RedisShadowTable.shadow(args[0]);
                int count = Integer.parseInt(new String((byte[]) args[1]));
                for (int i = 2; i < count + 2; i++) {
                    args[i] = RedisShadowTable.shadow(args[i]);
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "ZRANK", 0);
        putTable(Type.KEY, "EXPIRE", new TTLShadowKeyInvocationHandler(0, 1, false, true));
        putTableIdx(Type.KEY, "HVALS", 0);
        putTableIdx(Type.KEY, "LASTSAVE");
        putTable(Type.KEY, "UNSUBSCRIBE", new AllShadowKeyInvocationHandler());
        putTableIdx(Type.KEY, "INCRBYFLOAT", 0);
        putTableIdx(Type.KEY, "ZREMRANGEBYLEX", 0);
        putTableIdx(Type.KEY, "GEOADD", 0);
        putTableIdx(Type.KEY, "OBJECT");
        putTableIdx(Type.KEY, "GEOHASH", 0);
        putTableIdx(Type.KEY, "DBSIZE");
        putTableIdx(Type.KEY, "DECR", 0);
        putTableIdx(Type.KEY, "EXEC");
        putTableIdx(Type.KEY, "SCRIPT");
        putTableIdx(Type.KEY, "FLUSHALL");
        putTableIdx(Type.KEY, "AUTH");
        putTableIdx(Type.KEY, "SRANDMEMBER", 0);
        putTable(Type.KEY, "SORT", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                args[0] = RedisShadowTable.shadow(args[0]);
                if (args.length > 1) {
                    for (int i = 1; i < args.length; i++) {
                        Object arg = args[i];
                        if (!(arg instanceof byte[])) {
                            continue;
                        }
                        String s = new String((byte[]) arg);
                        if (s.equalsIgnoreCase("BY")) {
                            args[i + 1] = RedisShadowTable.shadow(args[i + 1]);
                            i++;
                        }
                        else if (s.equalsIgnoreCase("LIMIT")) {
                            i += 2;
                        }
                        else if (s.equalsIgnoreCase("GET")) {
                            args[i + 1] = RedisShadowTable.shadow(args[i + 1]);
                            i++;
                        }
                        else if (s.equalsIgnoreCase("STORE")) {
                            args[i + 1] = RedisShadowTable.shadow(args[i + 1]);
                            i++;
                        }
                    }
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "RPOP", 0);
        putTable(Type.KEY, "SDIFFSTORE", new AllShadowKeyInvocationHandler());
        putTableIdx(Type.KEY, "ZCOUNT", 0);
        putTableIdx(Type.KEY, "SYNC");
        putTable(Type.KEY, "EVAL", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                int numKeys = Integer.parseInt(new String((byte[]) args[1]));
                for (int i = 2; i < numKeys + 2; i++) {
                    args[i] = RedisShadowTable.shadow(args[i]);
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "READONLY");
        putTable(Type.KEY, "PEXPIRE", new TTLShadowKeyInvocationHandler(0, 1, false, false));
        putTableIdx(Type.KEY, "UNWATCH");
        putTableIdx(Type.KEY, "BITCOUNT", 0);
        putTableIdx(Type.KEY, "RPUSH", 0);
        putTable(Type.KEY, "SETEX", new TTLShadowKeyInvocationHandler(0, 1, false, true));
        putTableIdx(Type.KEY, "ZREM", 0);
        putTableIdx(Type.KEY, "HSETNX", 0);
        putTable(Type.KEY, "ZSCAN", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                args[0] = RedisShadowTable.shadow(args[0]);
                if (args.length > 2) {
                    for (int i = 2; i < args.length; i++) {
                        Object arg = args[i];
                        if (!(arg instanceof byte[])) {
                            continue;
                        }
                        String s = new String((byte[]) arg);
                        if (s.equalsIgnoreCase("MATCH")) {
                            args[i + 1] = RedisShadowTable.shadow(args[i + 1]);
                            break;
                        }
                        else if (s.equalsIgnoreCase("COUNT")) {
                            i++;
                        }
                    }
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "TTL", 0);
        putTableIdx(Type.KEY, "ZADD", 0);
        putTableIdx(Type.KEY, "HGET", 0);
        putTableIdx(Type.KEY, "SENTINEL"); // TODO sentinel命令，影子库模式暂不支持
        putTableIdx(Type.KEY, "DUMP", 0);
        putTableIdx(Type.KEY, "KEYS", 0);
        putTableIdx(Type.KEY, "SPOP", 0);
        putTable(Type.KEY, "HSCAN", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                args[0] = RedisShadowTable.shadow(args[0]);
                if (args.length > 2) {
                    for (int i = 2; i < args.length; i++) {
                        Object arg = args[i];
                        if (!(arg instanceof byte[])) {
                            continue;
                        }
                        String s = new String((byte[]) arg);
                        if (s.equalsIgnoreCase("MATCH")) {
                            args[i + 1] = RedisShadowTable.shadow(args[i + 1]);
                            break;
                        }
                        else if (s.equalsIgnoreCase("COUNT")) {
                            i++;
                        }
                    }
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "HSET", 0);
        putTableIdx(Type.KEY, "SHUTDOWN");
        putTableIdx(Type.KEY, "HEXISTS", 0);
        putTableIdx(Type.KEY, "GETRANGE", 0);
        putTableIdx(Type.KEY, "SLAVEOF"); // TODO cluster命令，影子库模式暂不支持
        putTable(Type.KEY, "RENAME", new AllShadowKeyInvocationHandler());
        putTable(Type.KEY, "EXISTS", new AllShadowKeyInvocationHandler());
        putTable(Type.KEY, "SSCAN", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                args[0] = RedisShadowTable.shadow(args[0]);
                if (args.length > 2) {
                    for (int i = 2; i < args.length; i++) {
                        Object arg = args[i];
                        if (!(arg instanceof byte[])) {
                            continue;
                        }
                        String s = new String((byte[]) arg);
                        if (s.equalsIgnoreCase("MATCH")) {
                            args[i + 1] = RedisShadowTable.shadow(args[i + 1]);
                            break;
                        }
                        else if (s.equalsIgnoreCase("COUNT")) {
                            i++;
                        }
                    }
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTable(Type.KEY, "DEL", new AllShadowKeyInvocationHandler());
        putTableIdx(Type.KEY, "TIME");
        putTableIdx(Type.KEY, "GETBIT", 0);
        putTableIdx(Type.KEY, "BITPOS", 0);
        putTable(Type.KEY, "MGET", new AllShadowKeyInvocationHandler());
        putTable(Type.KEY, "SUBSCRIBE", new AllShadowKeyInvocationHandler());
        putTableIdx(Type.KEY, "BGSAVE");
        putTableIdx(Type.KEY, "DEBUG");
        putTable(Type.KEY, "PERSIST", new TargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                return Long.toString(1L).getBytes(); // 直接返回true
            }
        });
        putTable(Type.KEY, "MSET", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                for (int i = 0; i < args.length; i++) {
                    args[i] = RedisShadowTable.shadow(args[i]);
                    i++; // ignore value
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "DECRBY", 0);
        putTable(Type.KEY, "ZUNIONSTORE", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                args[0] = RedisShadowTable.shadow(args[0]);
                int numKeys = Integer.parseInt(new String((byte[]) args[1]));
                for (int i = 2; i < numKeys + 2; i++) {
                    args[i] = RedisShadowTable.shadow(args[i]);
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "MOVE", 0);
        putTable(Type.KEY, "EVALSHA", new DefaultTargetAwareInvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                int numKeys = Integer.parseInt(new String((byte[]) args[1]));
                for (int i = 2; i < numKeys + 2; i++) {
                    args[i] = RedisShadowTable.shadow(args[i]);
                }
                return super.invoke(proxy, method, args, target);
            }
        });
        putTableIdx(Type.KEY, "SISMEMBER", 0);
        putTableIdx(Type.KEY, "HINCRBYFLOAT", 0);
        putTable(Type.KEY, "PUNSUBSCRIBE", new AllShadowKeyInvocationHandler());
        putTableIdx(Type.KEY, "SETBIT", 0);
    }

    enum Type {
        KEY,
        TTL,
        ;
    }

    @Override
    public ShadowResult shadow(Object target, Method method, String command, byte[][] commandArgs) {

        // Protocol.Command jedisCommand = Protocol.Command.valueOf(command);
        // String redisCommand = jedisCommand.name();
        String redisCommand = command;

        Map<String, Object> map = table.get(Type.KEY);
        Object o = map.get(redisCommand);
        if (o == null) {
            // return new ShadowResult(commandArgs);
            throw new UnsupportedOperationException(command);
        }

        if (o instanceof int[]) {
            boolean processResult = false;
            int[] indexes = (int[]) o;
            for (int index : indexes) {
                if (index == RedisShadowTable.IDX_RETURN) {
                    processResult = true;
                    continue;
                }
                commandArgs[index] = (byte[]) RedisShadowTable.shadow(commandArgs[index]);
            }
            if (processResult) {
                return new ShadowResult(commandArgs, ResultShadowInvocationHandler.INSTANCE);
            }
            else {
                return new ShadowResult(commandArgs);
            }
        }
        else if (o instanceof TargetAwareInvocationHandler) {
            return new ShadowResult(commandArgs, (TargetAwareInvocationHandler) o);
        }

        throw new UnsupportedOperationException(command);
    }

    private static void putTableIdx(Type type, String name, int... ints) {
        putTable(type, name, (Object) ints);
    }

    private static void putTable(Type type, String name, Object object) {
        Map<String, Object> map = table.get(type);
        if (map == null) {
            map = new LinkedHashMap<>();
            table.put(type, map);
        }
        map.put(name, object);
    }

    // 解除类引用
    private static class Generator {

        private static void generatePutTableCode() {
            // for (Protocol.Command value : Protocol.Command.values()) {
            //     System.out.println("case " + value.name() + ":\n\tbreak;");
            // }

            Set<String> jedis = Arrays.stream(Protocol.Command.values()).map(Protocol.Command::name).collect(Collectors.toSet());
            Set<String> lettuce = Arrays.stream(CommandType.values()).map(CommandType::name).collect(Collectors.toSet());

            System.out.println("// =========================jedis有的，lettuce没有的================================");
            ArrayList<String> strings = new ArrayList<>(jedis);
            strings.removeAll(lettuce); // jedis有的，lettuce没有的
            for (String string : strings) {
                System.out.println("putTableIdx(Type.KEY, \"" + string + "\", 0);");
            }

            System.out.println("// =========================lettuce有的，jedis没有的================================");
            ArrayList<String> strings2 = new ArrayList<>(lettuce);
            strings2.removeAll(jedis); // lettuce有的，jedis没有的
            for (String string : strings2) {
                System.out.println("putTableIdx(Type.KEY, \"" + string + "\", 0);");
            }

            System.out.println("// =========================jedis和lettuce共有的================================");
            ArrayList<String> strings3 = new ArrayList<>(jedis);
            strings3.retainAll(lettuce); // jedis和lettuce共有的
            for (String string : strings3) {
                System.out.println("putTableIdx(Type.KEY, \"" + string + "\", 0);");
            }

            System.out.println();
        }
    }

    private static class TTLShadowKeyInvocationHandler extends DefaultTargetAwareInvocationHandler {
        private final int keyIdx;
        private final int ttlIdx;
        private final boolean isSeconds;
        private final boolean isCurrentTime;

        public TTLShadowKeyInvocationHandler(int keyIdx, int ttlIdx, boolean isCurrentTime, boolean isSeconds) {
            this.keyIdx = keyIdx;
            this.ttlIdx = ttlIdx;
            this.isSeconds = isSeconds;
            this.isCurrentTime = isCurrentTime;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
            args[keyIdx] = RedisShadowTable.shadow(args[keyIdx]);
            long ttl = ShadowInfoSupplier.getShadowMillisTTL();
            if (ttl != -1) {
                if (isCurrentTime) {
                    ttl += System.currentTimeMillis();
                }
                if (isSeconds) {
                    ttl /= 1000;
                }
                // byte[]
                args[ttlIdx] = RedisShadowTable.shadowTTL(args[ttlIdx], ttl);
            }
            return super.invoke(proxy, method, args, target);
        }
    }

    private static class AllShadowKeyInvocationHandler extends RangeShadowKeyInvocationHandler {
        public AllShadowKeyInvocationHandler() {
            super(l -> l);
        }
    }

    private static class RangeShadowKeyInvocationHandler extends DefaultTargetAwareInvocationHandler {
        private final Function<Integer, Integer> startFunction;
        private final Function<Integer, Integer> endFunction;

        public RangeShadowKeyInvocationHandler(Function<Integer, Integer> endFunction) {
            this(l -> 0, endFunction);
        }

        public RangeShadowKeyInvocationHandler(Function<Integer, Integer> startFunction, Function<Integer, Integer> endFunction) {
            this.startFunction = startFunction;
            this.endFunction = endFunction;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
            int length = args.length;
            Integer startIdx = startFunction.apply(length - 1);
            Integer endIdx = endFunction.apply(length - 1);
            for (int i = startIdx; i <= endIdx; i++) {
                args[i] = RedisShadowTable.shadow(args[i]);
            }
            return super.invoke(proxy, method, args, target);
        }
    }
}
