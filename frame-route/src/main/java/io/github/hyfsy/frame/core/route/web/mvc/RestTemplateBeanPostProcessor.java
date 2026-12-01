

package io.github.hyfsy.frame.core.route.web.mvc;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.web.client.RestTemplate;

/**
 * @author hyf
 * @since 1.0.0
 */
public class RestTemplateBeanPostProcessor implements BeanPostProcessor {

    @Autowired
    private ObjectProvider<RestTemplateTransmissionInterceptor> restTemplateTransmissionInterceptor;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof RestTemplate) {
            RestTemplate restTemplate = (RestTemplate)bean;
            restTemplateTransmissionInterceptor.ifAvailable(i -> restTemplate.getInterceptors().add(i));
        }
        return bean;
    }
}
