package io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.redisson;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.ResultShadowInvocationHandler;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.RedisShadowTable;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.TargetAwareInvocationHandler;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.ShadowExecutor;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.ShadowResult;
import org.redisson.spring.data.connection.RedissonConnection;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;

public class RedissonCommandShadowExecutor implements ShadowExecutor {

    // TODO 重载情况不考虑
    private static final Map<String, MethodMD> table = new LinkedHashMap<>();

    // redisson反射调用的，没有ttl啥操作的方法，目前看来byte[]类型的只有key

    static {
        // generatePutTableCode();
        putTable("shutdown", false);
        putTable("get", false, 0);
        putTable("type", false, 0);
        putTable("bitCount", false, 0);
        putTable("append", false, 0); //
        putTable("close", false);
        putTable("keys", false, 0);
        putTable("save", false);
        putTable("set", false, 0); //
        putTable("exists", false, 0);
        putTable("rename", false, 0, 1);
        putTable("exec", false);
        putTable("isClosed", false);
        putTable("setNX", false, 0); //
        putTable("pTtl", false, 0);
        putTable("closePipeline", false);
        putTable("openPipeline", false);
        putTable("del", true, 0);
        putTable("ttl", false, 0);
        putTable("getSet", false, 0); //
        putTable("mGet", true, 0);
        putTable("isPipelined", false);
        putTable("persist", false); //
        putTable("isQueueing", false);
        putTable("dump", false, 0);
        putTable("randomKey", false);
        putTable("renameNX", false, 0, 1);
        putTable("isPipelinedAtomic", false);
        putTable("getNativeConnection", false);
        putTable("strLen", false, 0);
        putTable("sIsMember", false, 0); //
        putTable("sUnion", true, 0);
        putTable("rPop", false, 0);
        putTable("sInter", true, 0);
        putTable("sDiff", true, 0);
        putTable("sMembers", false, 0);
        putTable("sRandMember", false, 0);
        putTable("lLen", false, 0);
        putTable("lPop", false, 0);
        putTable("sMove", false, 0, 1); //
        putTable("lPushX", false, 0); //
        putTable("sCard", false, 0);
        putTable("decr", false, 0);
        putTable("sPop", false, 0);
        putTable("rPopLPush", false, 0, 1);
        putTable("incr", false, 0);
        putTable("rPushX", false, 0); //
        putTable("multi", false);
        putTable("hSetNX", false, 0); //
        putTable("discard", false);
        putTable("isSubscribed", false);
        putTable("hGetAll", false, 0);
        putTable("watch", true, 0);
        putTable("hGet", false, 0); //
        putTable("echo", false); //
        putTable("publish", false, 0); //
        putTable("hKeys", false, 0);
        putTable("hVals", false, 0);
        putTable("zCard", false, 0);
        putTable("hSet", false, 0); //
        putTable("hExists", false, 0); //
        putTable("zRangeByLex", false, 0);
        putTable("unwatch", false);
        putTable("zRank", false, 0); //
        putTable("zScore", false, 0); //
        putTable("hLen", false, 0);
        putTable("getSubscription", false, RedisShadowTable.IDX_RETURN); //
        putTable("zRevRank", false, 0); //
        putTable("bgReWriteAof", false);
        putTable("resetConfigStats", false);
        putTable("time", false);
        putTable("info", false);
        putTable("scriptKill", false);
        putTable("ping", false);
        putTable("bgWriteAof", false);
        putTable("geoDist", false, 0); //
        putTable("getClientList", false, RedisShadowTable.IDX_RETURN); //
        putTable("scriptFlush", false);
        putTable("hStrLen", false, 0); //
        putTable("dbSize", false);
        putTable("slaveOfNoOne", false);
        putTable("lastSave", false);
        putTable("flushDb", false);
        putTable("pfCount", true, 0);
        putTable("flushAll", false);
        putTable("getClientName", false, RedisShadowTable.IDX_RETURN); //
        putTable("scriptLoad", false); //
        putTable("bgSave", false);
        putTable("setClientName", false, 0);
    }

    @Override
    public ShadowResult shadow(Object target, Method method, String command, byte[][] commandArgs) {

        // 不持久化，直接返回结果
        if ("persist".equalsIgnoreCase(command)) {
            return new ShadowResult(commandArgs, new TargetAwareInvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
                    return true;
                }
            });
        }

        MethodMD methodMD = table.get(command.toLowerCase());
        if (methodMD == null) {
            Loggers.SHADOW.warn("Not support command to shadow key: " + command);
            return new ShadowResult(commandArgs);
        }

        boolean processResult = false;

        if (methodMD.argIsByteArray) {
            commandArgs = (byte[][]) RedisShadowTable.shadow(commandArgs);
        }
        else {
            for (int idx : methodMD.keyIndexes) {
                if (idx == RedisShadowTable.IDX_RETURN) {
                    processResult = true;
                }
                else {
                    commandArgs[idx] = (byte[]) RedisShadowTable.shadow(commandArgs[idx]);
                }
            }
        }

        if (processResult) {
            return new ShadowResult(commandArgs, ResultShadowInvocationHandler.INSTANCE);
        }
        else {
            return new ShadowResult(commandArgs);
        }
    }

    private static void generatePutTableCode() {

        List<Method> supportedMethods = new ArrayList<>();

        Method[] declaredMethods = RedissonConnection.class.getDeclaredMethods();
        for (Method declaredMethod : declaredMethods) {
            if (!Modifier.isPublic(declaredMethod.getModifiers())) {
                continue;
            }
            Class<?>[] parameterTypes = declaredMethod.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0] == byte[][].class) {
                supportedMethods.add(declaredMethod);
                continue;
            }
            if (parameterTypes.length == 0) {
                supportedMethods.add(declaredMethod);
                continue;
            }
            if (Arrays.stream(parameterTypes).allMatch(parameterType -> parameterType == byte[].class)) {
                supportedMethods.add(declaredMethod);
                continue;
            }
        }

        StringBuilder sb = new StringBuilder();

        for (Method supportedMethod : supportedMethods) {
            Class<?>[] parameterTypes = supportedMethod.getParameterTypes();
            String name = supportedMethod.getName();
            boolean isByteArray = parameterTypes.length == 1 && parameterTypes[0] == byte[][].class;

            int length = parameterTypes.length;

            String s = "putTable(\"" + name + "\"";
            if (isByteArray) {
                s += ", true";
            }
            else {
                s += ", false";
            }
            for (int i = 0; i < length; i++) {
                s += ", " + i;
            }
            s += ");";
            System.out.println(s);
        }

        System.out.println(sb);
    }

    private static void putTable(String name, boolean argIsByteArray, int... keyIndexes) {
        table.put(name.toLowerCase(), new MethodMD(name, keyIndexes, argIsByteArray));
    }

    private static class MethodMD {
        private String name;
        private int[] keyIndexes;
        private boolean argIsByteArray;

        public MethodMD(String name, int[] keyIndexes, boolean argIsByteArray) {
            this.name = name;
            this.keyIndexes = keyIndexes;
            this.argIsByteArray = argIsByteArray;
        }
    }
}
