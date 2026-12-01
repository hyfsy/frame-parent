
package io.github.hyfsy.frame.message.rabbitmq;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import io.github.hyfsy.frame.message.rabbitmq.util.RabbitUtil;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;
import org.springframework.util.StringUtils;

public class RabbitMessagePropertiesEnvironmentPostProcessor implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        boolean bootstrapProcess = environment.getPropertySources().get("bootstrap") != null;
        if (bootstrapProcess) {
            return;
        }

        if (ClassUtils.isPresent("com.rabbitmq.client.Channel", null)
            && ClassUtils.isPresent("org.springframework.amqp.rabbit.core.RabbitTemplate", null)) {

            // set default property
            Map<String, Object> map = new HashMap<>();
            String rootExchangeName = environment.getProperty(RabbitMQConstants.ROOT_EXCHANGE_NAME_PROPERTY);
            if (!StringUtils.hasText(rootExchangeName)) {
                rootExchangeName = environment.getProperty("spring.application.name");
                map.put(RabbitMQConstants.ROOT_EXCHANGE_NAME_PROPERTY, rootExchangeName);
            }
            if (!StringUtils.hasText(environment.getProperty(RabbitMQConstants.RECOVER_ROUTING_KEY_PROPERTY))) {
                map.put(RabbitMQConstants.RECOVER_ROUTING_KEY_PROPERTY,
                    rootExchangeName + "." + RabbitMQConstants.DEFAULT_RECOVER_ROUTING_KEY);
            }
            environment.getPropertySources().addLast(new MapPropertySource("FrameRabbitMQ", map));

            // convenience
            setRootExchangeNameToRabbitUtil(rootExchangeName);
        }
    }

    private void setRootExchangeNameToRabbitUtil(String rootExchangeName) {
        try {
            Field rootExchangeNameField = ReflectionUtils.findField(RabbitUtil.class, "ROOT_EXCHANGE_NAME");
            ReflectionUtils.makeAccessible(rootExchangeNameField);
            ReflectionUtils.setField(rootExchangeNameField, null, rootExchangeName);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set rootExchangeName to RabbitUtil", e);
        }
    }
}
