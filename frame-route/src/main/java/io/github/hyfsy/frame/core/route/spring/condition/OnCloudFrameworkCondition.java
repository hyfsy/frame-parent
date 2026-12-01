
package io.github.hyfsy.frame.core.route.spring.condition;

import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionMessage;
import org.springframework.boot.autoconfigure.condition.ConditionOutcome;
import org.springframework.boot.autoconfigure.condition.SpringBootCondition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.ClassUtils;

public class OnCloudFrameworkCondition extends SpringBootCondition {

    private static final String SPRING_CLOUD_APPLICATION_CLASS = "org.springframework.cloud.client.ServiceInstance";

    private static final String DUBBO_APPLICATION_CLASS = "org.apache.dubbo.common.URL";

    @Override
    public ConditionOutcome getMatchOutcome(ConditionContext context, AnnotatedTypeMetadata metadata) {
        boolean required = metadata.isAnnotated(ConditionalOnCloudFramework.class.getName());
        ConditionOutcome outcome = isInCloudFramework(context, metadata, required);
        if (required && !outcome.isMatch()) {
            return ConditionOutcome.noMatch(outcome.getConditionMessage());
        }
        if (!required && outcome.isMatch()) {
            return ConditionOutcome.noMatch(outcome.getConditionMessage());
        }
        return ConditionOutcome.match(outcome.getConditionMessage());
    }

    private ConditionOutcome isInCloudFramework(ConditionContext context, AnnotatedTypeMetadata metadata,
        boolean required) {
        switch (deduceType(metadata)) {
            case SPRING_CLOUD:
                return isSpringCloudFramework(context);
            case DUBBO:
                return isDubboFramework(context);
            default:
                return isAnyWebApplication(context, required);
        }
    }

    private CloudFramework deduceType(AnnotatedTypeMetadata metadata) {
        Map<String, Object> attributes = metadata.getAnnotationAttributes(ConditionalOnCloudFramework.class.getName());
        if (attributes != null) {
            return (CloudFramework)attributes.get("value");
        }
        return CloudFramework.ANY;
    }

    private ConditionOutcome isAnyWebApplication(ConditionContext context, boolean required) {
        ConditionMessage.Builder message =
            ConditionMessage.forCondition(ConditionalOnCloudFramework.class, required ? "(required)" : "");
        ConditionOutcome springCloudOutcome = isSpringCloudFramework(context);
        if (springCloudOutcome.isMatch() && required) {
            return new ConditionOutcome(springCloudOutcome.isMatch(), message.because(springCloudOutcome.getMessage()));
        }
        ConditionOutcome dubboOutcome = isDubboFramework(context);
        if (dubboOutcome.isMatch() && required) {
            return new ConditionOutcome(dubboOutcome.isMatch(), message.because(dubboOutcome.getMessage()));
        }
        return new ConditionOutcome(springCloudOutcome.isMatch() || dubboOutcome.isMatch(),
            message.because(springCloudOutcome.getMessage()).append("and").append(dubboOutcome.getMessage()));
    }

    private ConditionOutcome isSpringCloudFramework(ConditionContext context) {
        ConditionMessage.Builder message = ConditionMessage.forCondition("");
        if (!ClassUtils.isPresent(SPRING_CLOUD_APPLICATION_CLASS, context.getClassLoader())) {
            return ConditionOutcome.noMatch(message.didNotFind("spring cloud application classes").atAll());
        }
        return ConditionOutcome.match();
    }

    private ConditionOutcome isDubboFramework(ConditionContext context) {
        ConditionMessage.Builder message = ConditionMessage.forCondition("");
        if (!ClassUtils.isPresent(DUBBO_APPLICATION_CLASS, context.getClassLoader())) {
            return ConditionOutcome.noMatch(message.didNotFind("dubbo application classes").atAll());
        }
        return ConditionOutcome.match();
    }
}