package io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.lettuce;

import java.lang.reflect.Method;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.ShadowExecutor;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.ShadowResult;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute.jedis.JedisCommandShadowExecutor;

public class LettuceCommandShadowExecutor implements ShadowExecutor {

    private static final ShadowExecutor shadowExecutor = new JedisCommandShadowExecutor();

    @Override
    public ShadowResult shadow(Object target, Method method, String command, byte[][] commandArgs) {
        // CommandType.valueOf(command)

        // 逻辑一样，直接走jedis的
        return shadowExecutor.shadow(target, method, command, commandArgs);
    }
}
