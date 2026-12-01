
package io.github.hyfsy.frame.core.route.governance.lossless.delay;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConfig;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessState;
import io.github.hyfsy.frame.core.route.governance.lossless.event.DelayRegisterEndedEvent;
import io.github.hyfsy.frame.core.route.governance.lossless.event.DelayRegisterStartedEvent;
import io.github.hyfsy.frame.core.route.governance.lossless.event.RegisterDelayFinishedEvent;
import io.github.hyfsy.frame.core.route.governance.lossless.event.RegisterDelayStartedEvent;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.discovery.event.InstancePreRegisteredEvent;
import org.springframework.cloud.client.discovery.event.InstanceRegisteredEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.event.SmartApplicationListener;

import io.github.hyfsy.frame.core.route.discovery.MetadataKey;

/**
 * 用于启动过程中的异步初始化，此处阻塞延迟
 */
public class LosslessDelayService implements SmartApplicationListener, ApplicationContextAware {

    @Autowired
    private LosslessConfig                  losslessConfig;
    @Autowired
    private ObjectProvider<ServiceMetadata> serviceMetadataObjectProvider;

    private ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }

    @Override
    public boolean supportsEventType(Class<? extends ApplicationEvent> eventType) {
        return InstancePreRegisteredEvent.class.isAssignableFrom(eventType)
            || InstanceRegisteredEvent.class.isAssignableFrom(eventType);
    }

    @Override
    public void onApplicationEvent(ApplicationEvent event) {
        if (event instanceof InstancePreRegisteredEvent) {
            registerDelay();
        } else if (event instanceof InstanceRegisteredEvent) {
            LosslessState.markRegistered();
            context.publishEvent(new DelayRegisterEndedEvent(this));
        }
    }

    private void registerDelay() {
        if (!losslessConfig.isEnabled()) {
            return;
        }
        context.publishEvent(new RegisterDelayStartedEvent(this));
        long delayTimeMillis = losslessConfig.getDelayTime() * 1000L;
        if (delayTimeMillis > 0) {
            try {
                Thread.sleep(delayTimeMillis);
            } catch (InterruptedException e) {
                Loggers.ROUTE.warn("Delay registration had been interrupted", e);
            }
        }
        addDelayRegisterMetadata();
        context.publishEvent(new RegisterDelayFinishedEvent(this));
        context.publishEvent(new DelayRegisterStartedEvent(this));
    }

    private void addDelayRegisterMetadata() {
        // 注册前添加注册启动时间，用于预热
        serviceMetadataObjectProvider.ifAvailable(
            m -> m.putMetadata(MetadataKey.APP_REGISTER_TIMESTAMP, String.valueOf(System.currentTimeMillis())));
    }
}
