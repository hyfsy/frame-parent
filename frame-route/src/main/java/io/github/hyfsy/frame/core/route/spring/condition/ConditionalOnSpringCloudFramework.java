
package io.github.hyfsy.frame.core.route.spring.condition;

import java.lang.annotation.*;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@ConditionalOnCloudFramework(CloudFramework.SPRING_CLOUD)
public @interface ConditionalOnSpringCloudFramework {}
