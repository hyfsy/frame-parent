package io.github.hyfsy.frame.core.route.spring;

import org.springframework.aop.framework.Advised;
import org.springframework.aop.support.AopUtils;
import org.springframework.util.ClassUtils;

public class ProxyUtils {

    public static <T> T getOriginTarget(T target) {

        if (target == null) {
            return null;
        }

        while (AopUtils.isAopProxy(target)) {
            if (target instanceof Advised) {
                Advised advised = (Advised) target;
                try {
                    target = (T) advised.getTargetSource().getTarget();
                } catch (Exception e) {
                    throw new RuntimeException("Failed to get origin target", e);
                }
            }
        }

        return target;
    }

    public static Class<?> getTargetClass(Object candidate) {
        // 不支持Configuration代理的原始类获取，not AopProxy
        Class<?> targetClass = org.springframework.aop.support.AopUtils.getTargetClass(candidate);
        return getTargetClass(targetClass);
    }

    public static Class<?> getTargetClass(Class<?> candidateClass) {
        // 不支持Configuration代理的原始类获取，not AopProxy
        Class<?> targetClass = candidateClass;
        while (ClassUtils.isCglibProxyClass(targetClass)) {
            targetClass = targetClass.getSuperclass();
        }
        return targetClass;
    }
}
