package io.github.hyfsy.frame.message.rabbitmq;

import io.github.hyfsy.frame.common.reflect.Reflect;
import org.springframework.amqp.rabbit.listener.RabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpoint;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistrar;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;

public class RabbitListenerEndpointRegistrarFixer {

    // registrar.registerEndpoint(endpoint);
    // 直接调用会导致bug，在RabbitListenerConfigurer结束后而Lifecycle的start阶段执行前一个启动导致其他内部container都无法启动的问题
    // 本质是RabbitListenerEndpointRegistrar#isRunning判断错误，应该有一个未启动isRunning就应该是false
    public static void registerEndpoint(RabbitListenerEndpointRegistrar registrar, RabbitListenerEndpoint endpoint, RabbitListenerContainerFactory<?> factory) {
        RabbitListenerEndpointRegistry endpointRegistry = registrar.getEndpointRegistry();
        if (endpointRegistry == null) {
            registrar.registerEndpoint(endpoint, factory);
        }
        else {
            boolean startImmediately = endpointRegistry.isRunning();
            Object descriptor = Reflect.on("org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistrar$AmqpListenerEndpointDescriptor")
                    .create(endpoint, factory);
            factory = Reflect.on(registrar).call("resolveContainerFactory", descriptor).get();
            endpointRegistry.registerListenerContainer(endpoint, factory, startImmediately);
        }
    }
}
