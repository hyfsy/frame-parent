
package io.github.hyfsy.frame.core.route.governance.lossless.readiness;

import java.lang.reflect.Method;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.event.SmartApplicationListener;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;

import io.github.hyfsy.frame.core.route.governance.lossless.event.DelayRegisterEndedEvent;
import io.github.hyfsy.frame.core.route.governance.lossless.event.WarmUpFinishedEvent;

public class ReadinessStateMaintainer implements SmartApplicationListener, ApplicationContextAware {

    private ApplicationContext context;
    private final LosslessReadinessService losslessReadinessService;

    public ReadinessStateMaintainer(LosslessReadinessService losslessReadinessService) {
        this.losslessReadinessService = losslessReadinessService;
    }

    public boolean ready() {
        return losslessReadinessService.isReady();
    }

    @Override
    public boolean supportsEventType(Class<? extends ApplicationEvent> eventType) {
        return DelayRegisterEndedEvent.class.isAssignableFrom(eventType)
            || WarmUpFinishedEvent.class.isAssignableFrom(eventType);
    }

    @Override
    public void onApplicationEvent(ApplicationEvent event) {
        boolean ready = ready();
        if (ready) {
            switchAcceptingTraffic(context);
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }

    // AvailabilityChangeEvent.publish(context, ReadinessState.REFUSING_TRAFFIC);
    public void switchRefusingTraffic(ApplicationContext context) {
        changeReadinessState("REFUSING_TRAFFIC");
    }

    // AvailabilityChangeEvent.publish(context, ReadinessState.ACCEPTING_TRAFFIC);
    public void switchAcceptingTraffic(ApplicationContext context) {
        changeReadinessState("ACCEPTING_TRAFFIC");
    }

    private void changeReadinessState(String stateName) {
        if (!availabilityCapabilityExists()) {
            return;
        }

        try {
            Class<?> clazz = ClassUtils.forName("org.springframework.boot.availability.AvailabilityChangeEvent",
                getClass().getClassLoader());
            Method publishMethod = ReflectionUtils.findMethod(clazz, "publish", ApplicationContext.class, ClassUtils
                .forName("org.springframework.boot.availability.AvailabilityState", getClass().getClassLoader()));
            if (publishMethod != null) {
                Class readinessStateClass = ClassUtils.forName("org.springframework.boot.availability.ReadinessState",
                    getClass().getClassLoader());
                Object state = Enum.valueOf(readinessStateClass, stateName);
                ReflectionUtils.invokeMethod(publishMethod, null, context, state);
            }
        } catch (ClassNotFoundException ignored) {
        }

    }

    private boolean availabilityCapabilityExists() {
        try {
            ClassUtils.forName("org.springframework.boot.availability.AvailabilityChangeEvent",
                getClass().getClassLoader());
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }
}
