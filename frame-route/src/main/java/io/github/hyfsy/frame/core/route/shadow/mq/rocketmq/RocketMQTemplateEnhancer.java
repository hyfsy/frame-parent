
package io.github.hyfsy.frame.core.route.shadow.mq.rocketmq;

import java.lang.reflect.Type;
import java.util.Collection;

import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;
import io.github.hyfsy.frame.common.enhance.*;
import io.github.hyfsy.frame.core.route.shadow.mq.IndexStringAugumentShadowEnhanceBehavior;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.spring.core.RocketMQLocalRequestCallback;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.DelayMode;

import org.springframework.messaging.Message;
import org.springframework.messaging.core.MessageSendingOperations;

public class RocketMQTemplateEnhancer {

    public static Enhance getEnhance() {
        MessageSendingOperationsEnhanceBehavior messageSendingOperationsEnhanceBehavior = new MessageSendingOperationsEnhanceBehavior();
        IndexStringAugumentShadowEnhanceBehavior rocketMQTemplateEnhanceBehavior = new IndexStringAugumentShadowEnhanceBehavior(0);
        return new Enhance()
                .addEnhanceClass(new EnhanceClass(MessageSendingOperations.class)
                        .addEnhanceMethod("send", messageSendingOperationsEnhanceBehavior)
                        .addEnhanceMethod("convertAndSend", messageSendingOperationsEnhanceBehavior)
                )
                .addEnhanceClass(new EnhanceClass(RocketMQTemplate.class)
                        .addEnhanceMethod("sendAndReceive", rocketMQTemplateEnhanceBehavior, String.class, Message.class, Type.class, String.class, long.class, int.class)
                        .addEnhanceMethod("sendAndReceive", rocketMQTemplateEnhanceBehavior, String.class, Message.class, RocketMQLocalRequestCallback.class, String.class, long.class, int.class)
                        .addEnhanceMethod("syncSend", rocketMQTemplateEnhanceBehavior, String.class, Collection.class, long.class)
                        .addEnhanceMethod("syncSend", rocketMQTemplateEnhanceBehavior, String.class, Message.class, long.class, long.class, DelayMode.class)
                        .addEnhanceMethod("syncSend", rocketMQTemplateEnhanceBehavior, String.class, Message.class, long.class, int.class)
                        .addEnhanceMethod("syncSendOrderly", rocketMQTemplateEnhanceBehavior, String.class, Message.class, String.class, long.class, int.class)
                        .addEnhanceMethod("syncSendOrderly", rocketMQTemplateEnhanceBehavior, String.class, Collection.class, String.class, long.class)
                        .addEnhanceMethod("asyncSend", rocketMQTemplateEnhanceBehavior, String.class, Message.class, SendCallback.class, long.class, int.class)
                        .addEnhanceMethod("asyncSend", rocketMQTemplateEnhanceBehavior, String.class, Collection.class, SendCallback.class, long.class)
                        .addEnhanceMethod("asyncSendOrderly", rocketMQTemplateEnhanceBehavior, String.class, Message.class, String.class, SendCallback.class, long.class, int.class)
                        .addEnhanceMethod("asyncSendOrderly", rocketMQTemplateEnhanceBehavior, String.class, Collection.class, String.class, SendCallback.class, long.class)
                        .addEnhanceMethod("sendOneWay", rocketMQTemplateEnhanceBehavior, String.class, Message.class)
                        .addEnhanceMethod("sendOneWayOrderly", rocketMQTemplateEnhanceBehavior, String.class, Message.class, String.class)
                        .addEnhanceMethod("doSend", rocketMQTemplateEnhanceBehavior, String.class, Message.class)
                        .addEnhanceMethod("sendMessageInTransaction", rocketMQTemplateEnhanceBehavior, String.class, Message.class, Object.class)
                )
                ;
    }

    private static class MessageSendingOperationsEnhanceBehavior implements EnhanceBehavior {

        @Override
        public Object invoke(Invocation invocation) throws Throwable {
            Class<?>[] parameterTypes = invocation.getBehavior().getParameterTypes();
            Object[] args = invocation.getArgs();
            if (parameterTypes.length > 1 && args != null && args[0] instanceof String) {
                args[0] = ShadowConstants.addShadowPrefix((String)args[0]);
            }
            return invocation.invoke();
        }
    }

}
