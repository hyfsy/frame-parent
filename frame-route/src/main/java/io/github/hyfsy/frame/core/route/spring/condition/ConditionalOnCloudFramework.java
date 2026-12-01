
package io.github.hyfsy.frame.core.route.spring.condition;

import java.lang.annotation.*;

import org.springframework.context.annotation.Conditional;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Conditional(OnCloudFrameworkCondition.class)
public @interface ConditionalOnCloudFramework {
    CloudFramework value() default CloudFramework.ANY;
}
