package io.github.hyfsy.frame.core.route.shadow.mq.rabbitmq;

import java.util.Map;

import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;
import io.github.hyfsy.frame.common.enhance.*;
import org.springframework.messaging.Message;
import org.springframework.messaging.core.MessagePostProcessor;
import org.springframework.messaging.core.MessageSendingOperations;

public class RabbitMessagingTemplateEnhancer {

    public static Enhance getEnhance() {
        RabbitMQTemplateEnhanceBehavior _r0 = new RabbitMQTemplateEnhanceBehavior(0);
        RabbitMQTemplateEnhanceBehavior _e0_r1 = new RabbitMQTemplateEnhanceBehavior(0, 1);
        RabbitMQTemplateEnhanceBehavior _q0 = new RabbitMQTemplateEnhanceBehavior(-1, -1, 0);
        return new Enhance()
                .addEnhanceClass(new EnhanceClass(MessageSendingOperations.class)
                        // RabbitMessageOperations
                        .addEnhanceMethod(new EnhanceMethod().setName("send").setArgumentTypeNames(String.class, String.class, Message.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, String.class, Object.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, String.class, Object.class, Map.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, String.class, Object.class, MessagePostProcessor.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, String.class, Object.class, Map.class, MessagePostProcessor.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("sendAndReceive").setArgumentTypeNames(String.class, String.class, Message.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, String.class, Object.class, Class.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, String.class, Object.class, Map.class, Class.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, String.class, Object.class, Class.class, MessagePostProcessor.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, String.class, Object.class, Map.class, Class.class, MessagePostProcessor.class).addEnhanceBehavior(_e0_r1))
                        // MessageSendingOperations
                        .addEnhanceMethod(new EnhanceMethod().setName("send").setArgumentTypeNames(String.class, Message.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, Object.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, Object.class, Map.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, Object.class, MessagePostProcessor.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, Object.class, Map.class, MessagePostProcessor.class).addEnhanceBehavior(_r0))
                        // MessageReceivingOperations
                        .addEnhanceMethod(new EnhanceMethod().setName("receive").setArgumentTypeNames(String.class).addEnhanceBehavior(_q0))
                        .addEnhanceMethod(new EnhanceMethod().setName("receiveAndConvert").setArgumentTypeNames(String.class, Class.class).addEnhanceBehavior(_q0))
                        // MessageRequestReplyOperations
                        .addEnhanceMethod(new EnhanceMethod().setName("sendAndReceive").setArgumentTypeNames(String.class, Message.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, Object.class, Class.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, Object.class, Map.class, Class.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, Object.class, Class.class, MessagePostProcessor.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, Object.class, Map.class, Class.class, MessagePostProcessor.class).addEnhanceBehavior(_r0))
                )
                ;
    }

    private static class RabbitMQTemplateEnhanceBehavior implements EnhanceBehavior {

        private int routingKeyIndex = -1;
        private int exchangeIndex = -1;
        private int queueNameIndex = -1;

        public RabbitMQTemplateEnhanceBehavior(int routingKeyIndex) {
            this(-1, routingKeyIndex, -1);
        }

        public RabbitMQTemplateEnhanceBehavior(int exchangeIndex, int routingKeyIndex) {
            this(exchangeIndex, routingKeyIndex, -1);
        }

        public RabbitMQTemplateEnhanceBehavior(int exchangeIndex, int routingKeyIndex, int queueNameIndex) {
            this.exchangeIndex = exchangeIndex;
            this.routingKeyIndex = routingKeyIndex;
            this.queueNameIndex = queueNameIndex;
        }

        @Override
        public Object invoke(Invocation invocation) throws Throwable {
            Object[] args = invocation.getArgs();
            shadowArguments(args);
            return invocation.invoke();
        }

        private void shadowArguments(Object[] args) {
            for (int i = 0; i < args.length; i++) {
                Object arg = args[i];
                if (i == exchangeIndex) {
                    if (arg instanceof String) {
                        args[exchangeIndex] = ShadowConstants.addShadowPrefix((String) arg);
                    }
                }
                if (i == routingKeyIndex) {
                    if (arg instanceof String) {
                        if (ShadowConstants.shadowRabbitMQRoutingKey) {
                            args[routingKeyIndex] = ShadowConstants.addShadowPrefix((String) arg);
                        }
                    }
                }
                if (i == queueNameIndex) {
                    if (arg instanceof String) {
                        args[queueNameIndex] = ShadowConstants.addShadowPrefix((String) arg);
                    }
                }
            }
        }
    }
}
