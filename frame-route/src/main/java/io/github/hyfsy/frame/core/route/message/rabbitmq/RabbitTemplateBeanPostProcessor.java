
package io.github.hyfsy.frame.core.route.message.rabbitmq;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeansException;
import org.springframework.util.ReflectionUtils;

import io.github.hyfsy.frame.core.route.spring.AbstractApplicationContextAwareBeanPostProcessor;

public class RabbitTemplateBeanPostProcessor extends AbstractApplicationContextAwareBeanPostProcessor {

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof RabbitTemplate) {
            RabbitTemplate rabbitTemplate = (RabbitTemplate)bean;
            Field field = ReflectionUtils.findField(RabbitTemplate.class, "beforePublishPostProcessors");
            ReflectionUtils.makeAccessible(field);
            List<MessagePostProcessor> beforePublishPostProcessors = new ArrayList<>();
            Collection<MessagePostProcessor> oldBeforePublishPostProcessors =
                (Collection<MessagePostProcessor>)ReflectionUtils.getField(field, rabbitTemplate);
            if (oldBeforePublishPostProcessors != null) {
                beforePublishPostProcessors.addAll(oldBeforePublishPostProcessors);
            }
            beforePublishPostProcessors.addAll(context.getBeansOfType(BeforePublishMessagePostProcessor.class).values()
                .stream().map(DelegateMessagePostProcessor::new).collect(Collectors.toList()));
            rabbitTemplate
                .setBeforePublishPostProcessors(beforePublishPostProcessors.toArray(new MessagePostProcessor[0]));
        }
        return bean;
    }

    private static class DelegateMessagePostProcessor implements MessagePostProcessor {

        private final BeforePublishMessagePostProcessor processor;

        public DelegateMessagePostProcessor(BeforePublishMessagePostProcessor processor) {
            this.processor = processor;
        }

        @Override
        public Message postProcessMessage(Message message) throws AmqpException {
            return processor.postProcessMessage(message);
        }
    }
}
