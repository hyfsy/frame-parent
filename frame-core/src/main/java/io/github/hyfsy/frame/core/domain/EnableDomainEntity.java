
package io.github.hyfsy.frame.core.domain;

import java.lang.annotation.*;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.core.annotation.AliasFor;

import io.github.hyfsy.frame.api.domain.Entity;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Import(DomainEntityRegistrar.class)
public @interface EnableDomainEntity {

    @AliasFor("basePackages")
    String[] value() default {};

    @AliasFor("value")
    String[] basePackages() default {};

    Class<? extends Annotation> annotation() default Entity.class;

    String scopeName() default ConfigurableBeanFactory.SCOPE_PROTOTYPE;

    ScopedProxyMode proxyMode() default ScopedProxyMode.DEFAULT;

}
