

package io.github.hyfsy.frame.common.annotation;

import java.lang.annotation.*;

import org.springframework.beans.factory.annotation.Value;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Value("${spring.application.name}")
public @interface SpringApplicationName {}
