package io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.jedis.JedisCommandShadowExecutor;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.lettuce.LettuceCommandShadowExecutor;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.redisson.RedissonCommandShadowExecutor;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.TargetAwareInvocationHandler;
import org.springframework.data.redis.connection.DecoratedRedisConnection;

import java.lang.reflect.Method;

public class ShadowKeyRedisCommandsInvocationHandlerExecutor implements TargetAwareInvocationHandler, ShadowExecutor {

    @Override
    public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {

        String command = (String) args[0];
        byte[][] commandArgs = (byte[][]) args[1];

        ShadowResult result = new ShadowResult(commandArgs);

        if (command != null && commandArgs != null && commandArgs.length != 0) {
            result = shadow(target, method, command, commandArgs);
            args[1] = result.getCommandArgs();
        }

        return result.get(proxy, method, args, target);
    }

    @Override
    public ShadowResult shadow(Object target, Method method, String command, byte[][] commandArgs) {

        String name = target.getClass().getName();

        // 去除包装
        Object unwrappedTarget = target;
        while (unwrappedTarget instanceof DecoratedRedisConnection) {
            unwrappedTarget = ((DecoratedRedisConnection) unwrappedTarget).getDelegate();
            name = unwrappedTarget.getClass().getName();
        }

        if ("org.springframework.data.redis.connection.jedis.JedisConnection".equals(name)
                || "org.springframework.data.redis.connection.jedis.JedisClusterConnection".equals(name)) {
            return Jedis.execute(target, method, command, commandArgs);
        }
        else if ("org.springframework.data.redis.connection.lettuce.LettuceConnection".equals(name)
        || "org.springframework.data.redis.connection.lettuce.LettuceClusterConnection".equals(name)) {
            return Lettuce.execute(target, method, command, commandArgs);
        }
        else if ("org.redisson.spring.data.connection.RedissonConnection".equals(name)
                || "org.redisson.spring.data.connection.RedissonClusterConnection".equals(name)) {
            return Redisson.execute(target, method, command, commandArgs);
        }

        throw new UnsupportedOperationException(target.getClass().getName());
    }

    private static class Jedis {
        private static final ShadowExecutor executor = new JedisCommandShadowExecutor();
        public static ShadowResult execute(Object target, Method method, String command, byte[][] commandArgs) {
            return executor.shadow(target, method, command, commandArgs);
        }
    }

    private static class Lettuce {
        private static final ShadowExecutor executor = new LettuceCommandShadowExecutor();
        public static ShadowResult execute(Object target, Method method, String command, byte[][] commandArgs) {
            return executor.shadow(target, method, command, commandArgs);
        }
    }

    private static class Redisson {
        private static final ShadowExecutor executor = new RedissonCommandShadowExecutor();
        public static ShadowResult execute(Object target, Method method, String command, byte[][] commandArgs) {
            return executor.shadow(target, method, command, commandArgs);
        }
    }
}
