
package io.github.hyfsy.frame.message.config;

import java.util.ArrayList;
import java.util.List;

import io.github.hyfsy.frame.message.MQClient;
import io.github.hyfsy.frame.message.MQClientWrapper;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

/**
 * @deprecated {@link MQConfiguration#wrappedMQClient(MQClient, List)}
 */
@Deprecated
public class MQClientWrapProcessor implements BeanPostProcessor, ApplicationContextAware {

    private ApplicationContext context;

    // lazy, low spring version
    private List<MQClientWrapper> wrappers;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof MQClient) {
            // init
            if (wrappers == null) {
                List<MQClientWrapper> wrappers = new ArrayList<>();
                for (String name : context.getBeanNamesForType(MQClientWrapper.class)) {
                    wrappers.add(context.getBean(name, MQClientWrapper.class));
                }
                this.wrappers = wrappers;
            }

            for (MQClientWrapper wrapper : wrappers) {
                bean = wrapper.wrap((MQClient)bean);
            }
        }
        return bean;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }
}
