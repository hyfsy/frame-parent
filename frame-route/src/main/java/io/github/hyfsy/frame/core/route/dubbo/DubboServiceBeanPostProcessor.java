package io.github.hyfsy.frame.core.route.dubbo;

import io.github.hyfsy.frame.core.route.ServiceMetadata;
import org.apache.dubbo.config.spring.ServiceBean;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;

import java.util.LinkedHashMap;
import java.util.Map;

public class DubboServiceBeanPostProcessor implements BeanPostProcessor {

    @Autowired
    private ObjectProvider<ServiceMetadata> serviceMetadata;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof ServiceBean) {
            ServiceBean<?> serviceBean = (ServiceBean<?>) bean;
            if (serviceBean.getParameters() == null) {
                serviceBean.setParameters(new LinkedHashMap<>());
            }
            serviceMetadata.ifAvailable(m -> {
                Map<String, String> parameters = serviceBean.getParameters();
                for (Map.Entry<String, String> entry : m.getMetadataMap().entrySet()) {
                    if (!parameters.containsKey(entry.getKey())) {
                        parameters.put(entry.getKey(), entry.getValue());
                    }
                }
            });
        }
        return BeanPostProcessor.super.postProcessAfterInitialization(bean, beanName);
    }
}
