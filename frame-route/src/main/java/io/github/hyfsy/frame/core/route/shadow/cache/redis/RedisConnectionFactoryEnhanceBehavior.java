package io.github.hyfsy.frame.core.route.shadow.cache.redis;

import io.github.hyfsy.frame.common.enhance.Behavior;
import io.github.hyfsy.frame.common.enhance.EnhanceBehavior;
import io.github.hyfsy.frame.common.enhance.Invocation;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.ShadowRedisConnectionFactoryProxyFactory;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.ShadowRedisConnectionProxy;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.ShadowKeyInvocationHandler;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.ShadowKeyRedisSentinelConnection;
import org.springframework.aop.framework.Advised;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.*;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RedisConnectionFactoryEnhanceBehavior implements EnhanceBehavior, DisposableBean {

    private static Map<Object, Object> factories = new ConcurrentHashMap<>();

    @Resource
    private ShadowRedisConfigs                             shadowRedisConfigs;
    @Autowired(required = false)
    private List<ShadowRedisConnectionFactoryProxyFactory> shadowRedisConnectionFactoryProxyFactories = new ArrayList<>();

    @Override
    public Object invoke(Invocation invocation) throws Throwable {

        if (!shadowRedisConfigs.isEnabled()) {
            return invocation.invoke();
        }

        Object redisConnectionFactory = getRedisConnectionFactory(invocation.getTarget());

        // 直接使用非代理对象，其他增强的功能暂时不考虑，没想到需求场景
        // Object result = invocation.getBehavior().invoke(redisConnectionFactory, invocation.getArgs());
        Method invokeMethod = getOwnMethod(redisConnectionFactory, invocation.getBehavior());
        Object result = invokeMethod.invoke(redisConnectionFactory, invocation.getArgs());
        // Object result = invocation.invoke();
        if (shadowRedisConfigs.isShadowRedisServer() || result instanceof ShadowRedisConnectionProxy) {
            // 影子库直接返回
            return result;
        }
        String name = invocation.getBehavior().getName();
        if (name.equals("getConnection")) {
            return createRedisConnectionProxy((RedisConnection) result);
        }
        else if (name.equals("getClusterConnection")) {
            return createRedisClusterConnectionProxy((RedisClusterConnection) result);
        }
        else if (name.equals("getSentinelConnection")) {
            return createRedisSentinelConnectionProxy((RedisSentinelConnection) result);
        }
        else if (name.equals("getReactiveConnection")) {
            return createReactiveRedisConnectionProxy((ReactiveRedisConnection) result);
        }
        else if (name.equals("getReactiveClusterConnection")) {
            return createReactiveRedisClusterConnectionProxy((ReactiveRedisClusterConnection) result);
        }
        return result;
    }

    private Object getRedisConnectionFactory(Object target) throws Exception {
        Object redisConnectionFactory = factories.get(target);
        if (redisConnectionFactory == null) {

            List<Object> targets = new ArrayList<>();
            targets.add(target);

            Object originRedisConnectionFactory;

            Object targetOrigin = target; // temp
            Object targetBefore; // temp
            do {
                targetBefore = targetOrigin;
                Object unwrapRedisConnectionFactory = getUnwrapRedisConnectionFactory(targetOrigin);
                originRedisConnectionFactory = unwrapRedisConnectionFactory;
                targetOrigin = unwrapRedisConnectionFactory;
                if (unwrapRedisConnectionFactory == null) {
                    break;
                }
                Object tempF = factories.get(unwrapRedisConnectionFactory);
                if (tempF != null) {
                    redisConnectionFactory = tempF;
                    break;
                }
                targets.add(unwrapRedisConnectionFactory);
            } while (targetOrigin != targetBefore);

            if (redisConnectionFactory == null) {
                for (ShadowRedisConnectionFactoryProxyFactory shadowRedisConnectionFactoryProxyFactory : shadowRedisConnectionFactoryProxyFactories) {
                    if (shadowRedisConnectionFactoryProxyFactory.support(originRedisConnectionFactory)) { // target not originRedisConnectionFactory ?
                        redisConnectionFactory = shadowRedisConnectionFactoryProxyFactory.create(originRedisConnectionFactory);
                        break;
                    }
                }
            }

            if (!targets.isEmpty()) {
                for (Object o : targets) {
                    factories.putIfAbsent(o, redisConnectionFactory);
                }
            }
            redisConnectionFactory = factories.get(target);
        }
        return redisConnectionFactory;
    }

    private Object getUnwrapRedisConnectionFactory(Object target) throws Exception {
        if (target instanceof Advised) {
            Advised advised = (Advised) target;
            target = advised.getTargetSource().getTarget();
        }
        return target;
    }

    private Method getOwnMethod(Object obj, Behavior behavior) throws NoSuchMethodException {
        return obj.getClass().getMethod(behavior.getName(), behavior.getParameterTypes());
    }

    private RedisConnection createRedisConnectionProxy(RedisConnection redisConnection) {
        return (RedisConnection) Proxy.newProxyInstance(redisConnection.getClass().getClassLoader(), new Class[]{RedisConnection.class, DecoratedRedisConnection.class, ShadowRedisConnectionProxy.class}, new ShadowKeyInvocationHandler(redisConnection));
    }

    private RedisClusterConnection createRedisClusterConnectionProxy(RedisClusterConnection redisClusterConnection) {
        return (RedisClusterConnection) Proxy.newProxyInstance(redisClusterConnection.getClass().getClassLoader(), new Class[]{RedisClusterConnection.class, DecoratedRedisConnection.class, ShadowRedisConnectionProxy.class}, new ShadowKeyInvocationHandler(redisClusterConnection));
    }

    private RedisSentinelConnection createRedisSentinelConnectionProxy(RedisSentinelConnection redisSentinelConnection) {
        return new ShadowKeyRedisSentinelConnection(redisSentinelConnection);
        // return (RedisSentinelConnection) Proxy.newProxyInstance(redisSentinelConnection.getClass().getClassLoader(), new Class[]{RedisSentinelConnection.class, ShadowRedisConnectionProxy.class}, new ShadowInvocationHandler());
    }

    private ReactiveRedisConnection createReactiveRedisConnectionProxy(ReactiveRedisConnection reactiveRedisConnection) {
        return (ReactiveRedisConnection) Proxy.newProxyInstance(reactiveRedisConnection.getClass().getClassLoader(), new Class[]{ReactiveRedisConnection.class, ShadowRedisConnectionProxy.class}, new ShadowKeyInvocationHandler(reactiveRedisConnection));
    }

    private ReactiveRedisClusterConnection createReactiveRedisClusterConnectionProxy(ReactiveRedisClusterConnection reactiveRedisClusterConnection) {
        return (ReactiveRedisClusterConnection) Proxy.newProxyInstance(reactiveRedisClusterConnection.getClass().getClassLoader(), new Class[]{ReactiveRedisClusterConnection.class, ShadowRedisConnectionProxy.class}, new ShadowKeyInvocationHandler(reactiveRedisClusterConnection));
    }

    @Override
    public void destroy() throws Exception {
        for (Map.Entry<Object, Object> entry : factories.entrySet()) {
            Object factory = entry.getValue();
            if (factory instanceof AutoCloseable) {
                ((AutoCloseable) factory).close();
            }
        }
    }
}
