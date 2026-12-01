
package io.github.hyfsy.frame.plugin.api.spring;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;

import io.github.hyfsy.frame.plugin.api.Plugin;

/**
 * 简易版springAop，功能较少，才叫Simple，看需求
 */
public interface SimpleAopPlugin extends Plugin {

    List<Interceptor> interceptors();

    interface Interceptor {

        default Object beforeInvoke(Object target, Object[] args) {
            return null;
        }

        default Object afterReturning(Object result) {
            return null;
        }

        default void afterThrowing(Throwable t) throws Throwable {}
    }

    @Target({ElementType.TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @interface Condition {

        String Class();

        String Method();

    }
}
