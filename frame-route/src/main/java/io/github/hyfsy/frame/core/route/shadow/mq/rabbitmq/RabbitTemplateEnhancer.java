package io.github.hyfsy.frame.core.route.shadow.mq.rabbitmq;

import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;
import io.github.hyfsy.frame.common.enhance.*;
import io.github.hyfsy.frame.common.reflect.Reflect;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitOperations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RabbitTemplateEnhancer {

    private static final Map<Object, Boolean> rabbitTemplateMap = new ConcurrentHashMap<>();

    public static Enhance getEnhance() {
        RabbitMQTemplateEnhanceBehavior _r0 = new RabbitMQTemplateEnhanceBehavior(0);
        RabbitMQTemplateEnhanceBehavior _e0_r1 = new RabbitMQTemplateEnhanceBehavior(0, 1);
        RabbitMQTemplateEnhanceBehavior _q0 = new RabbitMQTemplateEnhanceBehavior(-1, -1, 0);
        RabbitMQTemplateEnhanceBehavior _e1_r2 = new RabbitMQTemplateEnhanceBehavior(1, 2);
        RabbitMQTemplateEnhanceBehavior _q0_e2_r3 = new RabbitMQTemplateEnhanceBehavior(2, 3, 0);
        ShadowRabbitListenerConfigurer shadowRabbitListenerConfigurer = new ShadowRabbitListenerConfigurer();
        return new Enhance()
                .addEnhanceClass(new EnhanceClass(AmqpTemplate.class)
                        .addEnhanceMethod("send", _r0, String.class, Message.class)
                        // .addEnhanceMethod(new EnhanceMethod("send", String.class, Message.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("send").setArgumentTypeNames(String.class, String.class, Message.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, Object.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, String.class, Object.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, Object.class, MessagePostProcessor.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, String.class, Object.class, MessagePostProcessor.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("receive").setArgumentTypeNames(String.class).addEnhanceBehavior(_q0))
                        .addEnhanceMethod(new EnhanceMethod().setName("receive").setArgumentTypeNames(String.class, long.class).addEnhanceBehavior(_q0))
                        .addEnhanceMethod(new EnhanceMethod().setName("receiveAndConvert").setArgumentTypeNames(String.class).addEnhanceBehavior(_q0))
                        .addEnhanceMethod(new EnhanceMethod().setName("receiveAndConvert").setArgumentTypeNames(String.class, long.class).addEnhanceBehavior(_q0))
                        .addEnhanceMethod(new EnhanceMethod().setName("receiveAndConvert").setArgumentTypeNames(String.class, ParameterizedTypeReference.class).addEnhanceBehavior(_q0))
                        .addEnhanceMethod(new EnhanceMethod().setName("receiveAndConvert").setArgumentTypeNames(String.class, long.class, ParameterizedTypeReference.class).addEnhanceBehavior(_q0))
                        .addEnhanceMethod(new EnhanceMethod().setName("receiveAndReply").setArgumentTypeNames(String.class, ReceiveAndReplyCallback.class).addEnhanceBehavior(_q0))
                        .addEnhanceMethod(new EnhanceMethod().setName("receiveAndReply").setArgumentTypeNames(ReceiveAndReplyCallback.class, String.class, String.class).addEnhanceBehavior(_e1_r2))
                        .addEnhanceMethod(new EnhanceMethod().setName("receiveAndReply").setArgumentTypeNames(String.class, ReceiveAndReplyCallback.class, String.class, String.class).addEnhanceBehavior(_q0_e2_r3))
                        .addEnhanceMethod(new EnhanceMethod().setName("receiveAndReply").setArgumentTypeNames(String.class, ReceiveAndReplyCallback.class, ReplyToAddressCallback.class).addEnhanceBehavior(_q0))
                        .addEnhanceMethod(new EnhanceMethod().setName("sendAndReceive").setArgumentTypeNames(String.class, Message.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("sendAndReceive").setArgumentTypeNames(String.class, String.class, Message.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, Object.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, String.class, Object.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, Object.class, MessagePostProcessor.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, String.class, Object.class, MessagePostProcessor.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceiveAsType").setArgumentTypeNames(String.class, Object.class, ParameterizedTypeReference.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceiveAsType").setArgumentTypeNames(String.class, String.class, Object.class, ParameterizedTypeReference.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceiveAsType").setArgumentTypeNames(String.class, Object.class, MessagePostProcessor.class, ParameterizedTypeReference.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceiveAsType").setArgumentTypeNames(String.class, String.class, Object.class, MessagePostProcessor.class, ParameterizedTypeReference.class).addEnhanceBehavior(_e0_r1))
                )
                // RabbitOperations
                .addEnhanceClass(new EnhanceClass(RabbitOperations.class)
                        .addEnhanceMethod(new EnhanceMethod().setName("send").setArgumentTypeNames(String.class, String.class, Message.class, CorrelationData.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, Object.class, CorrelationData.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, String.class, Object.class, CorrelationData.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, Object.class, MessagePostProcessor.class, CorrelationData.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertAndSend").setArgumentTypeNames(String.class, String.class, Object.class, MessagePostProcessor.class, CorrelationData.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, Object.class, CorrelationData.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, String.class, Object.class, CorrelationData.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, Object.class, MessagePostProcessor.class, CorrelationData.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceive").setArgumentTypeNames(String.class, String.class, Object.class, MessagePostProcessor.class, CorrelationData.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceiveAsType").setArgumentTypeNames(String.class, Object.class, CorrelationData.class, ParameterizedTypeReference.class).addEnhanceBehavior(_r0))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceiveAsType").setArgumentTypeNames(String.class, String.class, Object.class, CorrelationData.class, ParameterizedTypeReference.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceiveAsType").setArgumentTypeNames(String.class, String.class, Object.class, MessagePostProcessor.class, CorrelationData.class, ParameterizedTypeReference.class).addEnhanceBehavior(_e0_r1))
                        .addEnhanceMethod(new EnhanceMethod().setName("convertSendAndReceiveAsType").setArgumentTypeNames(String.class, Object.class, MessagePostProcessor.class, CorrelationData.class, ParameterizedTypeReference.class).addEnhanceBehavior(_r0))
                )
                // 添加用户指定的影子Exchange/Queue/Binding
                // .addEnhanceClass(new EnhanceClass(AmqpAdmin.class)
                //         .addEnhanceMethod("")
                // )
                .addEnhanceClass(new EnhanceClass(RabbitListenerEndpointRegistry.class)
                        .addEnhanceMethod("registerListenerContainer", shadowRabbitListenerConfigurer)
                        .addEnhanceMethod("unregisterListenerContainer", new EnhanceBehavior() {
                            @Override
                            public Object invoke(Invocation invocation) throws Throwable {
                                String id = (String) invocation.getArgs()[0];
                                Object result = invocation.invoke();
                                String shadowId = ShadowConstants.addShadowPrefix(id);
                                invocation.getArgs()[0] = shadowId;
                                invocation.invoke();
                                return result;
                            }
                        })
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
            Object object = invocation.getTarget();
            if (RabbitTemplateEnhancer.rabbitTemplateMap.get(object) == null) {
                if (object instanceof RabbitTemplate) {
                    shadowRabbitTemplate((RabbitTemplate) object);
                }
                RabbitTemplateEnhancer.rabbitTemplateMap.put(object, Boolean.TRUE);
            }
            Object[] args = invocation.getArgs();
            shadowArguments(args);
            return invocation.invoke();
        }

        private void shadowRabbitTemplate(RabbitTemplate rabbitTemplate) {
            if (StringUtils.hasText(rabbitTemplate.getExchange())) {
                rabbitTemplate.setExchange(ShadowConstants.addShadowPrefix(rabbitTemplate.getExchange()));
            }
            if (StringUtils.hasText(rabbitTemplate.getRoutingKey()) && ShadowConstants.shadowRabbitMQRoutingKey) {
                rabbitTemplate.setRoutingKey(ShadowConstants.addShadowPrefix(rabbitTemplate.getRoutingKey()));
            }
            String defaultReceiveQueue = Reflect.on(rabbitTemplate).get("defaultReceiveQueue");
            if (StringUtils.hasText(defaultReceiveQueue)) {
                rabbitTemplate.setDefaultReceiveQueue(ShadowConstants.addShadowPrefix(defaultReceiveQueue));
            }
            // org.springframework.amqp.core.Address
            String replyAddress = Reflect.on(rabbitTemplate).get("replyAddress");
            if (StringUtils.hasText(replyAddress)) {
                int idx = replyAddress.indexOf("//");
                if (idx > 0) {
                    String temp = replyAddress.substring(idx + 2);
                    int i = temp.lastIndexOf("/");
                    if (i > 0) {
                        int i1 = replyAddress.lastIndexOf("/");
                        replyAddress = replyAddress.substring(0, i1) + "/" + ShadowConstants.addShadowPrefix(temp.substring(i + 1));
                    }
                    else {
                        replyAddress = ShadowConstants.addShadowPrefix(replyAddress);
                    }
                }
                else {
                    replyAddress = ShadowConstants.addShadowPrefix(replyAddress);
                }
                rabbitTemplate.setReplyAddress(ShadowConstants.addShadowPrefix(replyAddress));
            }
        }

        private void shadowArguments(Object[] args) {
            for (int i = 0; i < args.length; i++) {
                Object arg = args[i];
                if (arg instanceof ReplyToAddressCallback) {
                    ReplyToAddressCallback<Object> callback = (ReplyToAddressCallback) arg;
                    args[i] = new ReplyToAddressCallback<Object>() {

                        @Override
                        public Address getReplyToAddress(Message request, Object reply) {
                            Address replyToAddress = callback.getReplyToAddress(request, reply);
                            String exchangeName = Reflect.on(replyToAddress).get("exchangeName");
                            exchangeName = ShadowConstants.addShadowPrefix(exchangeName);
                            String routingKey = Reflect.on(replyToAddress).get("routingKey");
                            if (ShadowConstants.shadowRabbitMQRoutingKey) {
                                routingKey = ShadowConstants.addShadowPrefix(routingKey);
                            }
                            return new Address(exchangeName, routingKey);
                        }
                    };
                }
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
