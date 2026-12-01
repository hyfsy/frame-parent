
package io.github.hyfsy.frame.core.validation;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;

import io.github.hyfsy.frame.api.validation.ErrorCodePayload;
import io.github.hyfsy.frame.api.validation.ErrorCodePayloadRegistry;

public class ErrorCodePayloadRegistrar implements BeanPostProcessor {

    @Autowired
    private ObjectProvider<ErrorCodePayloadRegistry> errorCodePayloadRegistryObjectProvider;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {

        if (bean instanceof ErrorCodePayload) {
            errorCodePayloadRegistryObjectProvider.ifAvailable(r -> r.register((ErrorCodePayload)bean));
        }

        return bean;
    }
}
