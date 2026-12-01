
package io.github.hyfsy.frame.core.route.web.reactor;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.web.reactive.function.client.WebClient;

public class WebClientBeanPostProcessor implements BeanPostProcessor {

    @Autowired
    private ObjectProvider<WebClientTransmissionInterceptor> webClientTransmissionInterceptorObjectProvider;

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof WebClient.Builder) {
            WebClient.Builder builder = (WebClient.Builder)bean;
            webClientTransmissionInterceptorObjectProvider.ifAvailable(builder::filter);
        }
        return bean;
    }
}
