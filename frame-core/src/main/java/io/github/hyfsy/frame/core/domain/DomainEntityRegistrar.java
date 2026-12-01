
package io.github.hyfsy.frame.core.domain;

import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.ClassUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

public class DomainEntityRegistrar implements ImportBeanDefinitionRegistrar, ResourceLoaderAware, EnvironmentAware {

    private final Log logger = LogFactory.getLog(getClass());

    private Environment environment;
    private ResourceLoader resourceLoader;

    /**
     * {@inheritDoc}
     */
    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {

        AnnotationAttributes attributes = AnnotationAttributes
            .fromMap(importingClassMetadata.getAnnotationAttributes(EnableDomainEntity.class.getName()));
        if (attributes == null) {
            return;
        }

        String[] basePackages = getDefaultScanPackages(importingClassMetadata, registry, attributes);

        Class<? extends Annotation> annotationClass = attributes.getClass("annotation");

        ClassPathBeanDefinitionScanner scanner =
            new ClassPathBeanDefinitionScanner(registry, false, environment, resourceLoader);
        scanner.addIncludeFilter(new AnnotationTypeFilter(annotationClass));
        scanner.setScopeMetadataResolver(new AnnotationAttributesScopeMetadataResolver(attributes));
        scanner.scan(basePackages);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setResourceLoader(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    private String[] getDefaultScanPackages(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry,
        AnnotationAttributes attributes) {

        Set<String> basePackages = new HashSet<>();

        // 1. 注解指定
        for (String pkg : attributes.getStringArray("basePackages")) {
            if (StringUtils.hasText(pkg)) {
                basePackages.add(pkg);
            }
        }

        // 2. 查找SpringBootApplication所在类
        if (CollectionUtils.isEmpty(basePackages)) {

            logger.debug("Search default scan package in @SpringBootApplication class, bean definition count: "
                + registry.getBeanDefinitionCount());

            String[] beanDefinitionNames = registry.getBeanDefinitionNames();
            for (String beanDefinitionName : beanDefinitionNames) {
                BeanDefinition beanDefinition = registry.getBeanDefinition(beanDefinitionName);
                if (beanDefinition instanceof AnnotatedBeanDefinition) {
                    AnnotatedBeanDefinition definition = (AnnotatedBeanDefinition)beanDefinition;
                    AnnotationAttributes annotationAttributes = AnnotationAttributes.fromMap(
                        definition.getMetadata().getAnnotationAttributes(SpringBootApplication.class.getName()));
                    if (annotationAttributes != null) {
                        String[] basePackagesArray = annotationAttributes.getStringArray("scanBasePackages");
                        for (String pkg : basePackagesArray) {
                            String[] tokenized =
                                StringUtils.tokenizeToStringArray(this.environment.resolvePlaceholders(pkg),
                                    ConfigurableApplicationContext.CONFIG_LOCATION_DELIMITERS);
                            Collections.addAll(basePackages, tokenized);
                        }
                        for (Class<?> clazz : annotationAttributes.getClassArray("scanBasePackageClasses")) {
                            basePackages.add(ClassUtils.getPackageName(clazz));
                        }
                        if (basePackages.isEmpty()) {
                            String beanClassName = definition.getBeanClassName();
                            if (beanClassName != null) {
                                basePackages.add(ClassUtils.getPackageName(beanClassName));
                            }
                        }
                    }
                }
            }
        }

        // 3. 查找main方法所在类
        if (CollectionUtils.isEmpty(basePackages)) {
            StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
            for (StackTraceElement element : stackTraceElements) {
                if ("main".equals(element.getMethodName())) {
                    basePackages.add(ClassUtils.getPackageName(element.getClassName()));
                    break;
                }
            }
        }

        // 4. Enable注解所在类
        if (CollectionUtils.isEmpty(basePackages)) {
            basePackages.add(ClassUtils.getPackageName(importingClassMetadata.getClassName()));
        }

        logger.info("Domain entity scan packages: " + basePackages);

        return StringUtils.toStringArray(basePackages);
    }

    private static class AnnotationAttributesScopeMetadataResolver implements ScopeMetadataResolver {

        private final ScopedProxyMode defaultProxyMode;
        private final AnnotationAttributes attributes;

        public AnnotationAttributesScopeMetadataResolver(AnnotationAttributes attributes) {
            this.attributes = attributes;
            this.defaultProxyMode = ScopedProxyMode.NO;
        }

        public AnnotationAttributesScopeMetadataResolver(AnnotationAttributes attributes,
            ScopedProxyMode defaultProxyMode) {
            this.attributes = attributes;
            this.defaultProxyMode = defaultProxyMode;
        }

        @Override
        public ScopeMetadata resolveScopeMetadata(BeanDefinition definition) {
            ScopeMetadata scopeMetadata = new ScopeMetadata();

            String scopeName = attributes.getString("scopeName");
            ScopedProxyMode proxyMode = attributes.getEnum("proxyMode");

            scopeMetadata.setScopeName(scopeName);
            if (proxyMode == ScopedProxyMode.DEFAULT) {
                scopeMetadata.setScopedProxyMode(this.defaultProxyMode);
            } else {
                scopeMetadata.setScopedProxyMode(proxyMode);
            }
            return scopeMetadata;
        }
    }
}
