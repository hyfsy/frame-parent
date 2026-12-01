

package io.github.hyfsy.frame.api;

import java.lang.annotation.*;

/**
 * api异常处理注解
 *
 * @since 1.0.0
 * @author hyf
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface ApiExceptionHandler {
    int apiId();

    String errorInfo() default "";
}
