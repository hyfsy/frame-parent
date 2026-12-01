
package io.github.hyfsy.frame.core.validation;

import java.util.Map;

import javax.validation.Validator;
import javax.validation.executable.ExecutableValidator;

import io.github.hyfsy.frame.core.properties.FrameApiV4Properties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.*;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.validation.MessageInterpolatorFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Role;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;

import io.github.hyfsy.frame.api.validation.ErrorCodePayloadRegistry;
import io.github.hyfsy.frame.api.validation.FrameErrorCodePayload;
import io.github.hyfsy.frame.common.constant.FrameConstants;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@EnableConfigurationProperties(FrameApiV4Properties.class)
@ConditionalOnClass(ExecutableValidator.class)
@ConditionalOnResource(resources = "classpath:META-INF/services/javax.validation.spi.ValidationProvider")
@AutoConfigureBefore(org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration.class)
public class ValidationAutoConfiguration {

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    @ConditionalOnMissingBean(Validator.class)
    @ConditionalOnClass(name = "org.hibernate.validator.HibernateValidatorConfiguration")
    public static LocalValidatorFactoryBean defaultValidator(
        @Autowired(required = false) @Qualifier("validationPropertyMap") Map<String, String> validationPropertyMap) {
        LocalValidatorFactoryBean factoryBean = new LocalValidatorFactoryBean();
        MessageInterpolatorFactory interpolatorFactory = new MessageInterpolatorFactory();
        factoryBean.setMessageInterpolator(interpolatorFactory.getObject());

        // properties

        // see {@link HibernateValidatorConfiguration}
        factoryBean.getValidationPropertyMap().put("hibernate.validator.fail_fast", Boolean.TRUE.toString());

        if (!CollectionUtils.isEmpty(validationPropertyMap)) {
            factoryBean.getValidationPropertyMap().putAll(validationPropertyMap);
        }

        return factoryBean;
    }

    @DependsOn("methodValidationPostProcessor")
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "api.v4.validation.enabled",
        matchIfMissing = true)
    public ConstraintViolationExceptionPostProcessor constraintViolationExceptionPostProcessor(
        MethodValidationPostProcessor methodValidationPostProcessor) {
        return new ConstraintViolationExceptionPostProcessor(methodValidationPostProcessor);
    }

    @Bean
    @ConditionalOnMissingBean
    public ErrorCodePayloadRegistrar errorCodePayloadRegistrar() {
        return new ErrorCodePayloadRegistrar();
    }

    @Bean
    @ConditionalOnMissingBean(ErrorCodePayloadRegistry.class)
    public DefaultErrorCodePayloadRegistry defaultErrorCodePayloadRegistry() {
        return new DefaultErrorCodePayloadRegistry();
    }

    @Bean
    public FrameErrorCodePayload.SystemError systemError() {
        return new FrameErrorCodePayload.SystemError();
    }

    @Bean
    public FrameErrorCodePayload.BusinessError businessError() {
        return new FrameErrorCodePayload.BusinessError();
    }

    @Bean
    @ConditionalOnWebApplication
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "api.v4.validation.enabled",
        matchIfMissing = true)
    public ValidationExceptionControllerAdvice validationControllerAdvice() {
        return new ValidationExceptionControllerAdvice();
    }
}
