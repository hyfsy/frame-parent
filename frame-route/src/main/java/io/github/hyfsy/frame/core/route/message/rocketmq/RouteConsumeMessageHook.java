
package io.github.hyfsy.frame.core.route.message.rocketmq;

import org.apache.rocketmq.client.hook.ConsumeMessageContext;
import org.apache.rocketmq.client.hook.ConsumeMessageHook;

// TODO 单个消息还是需分别设置
public class RouteConsumeMessageHook implements ConsumeMessageHook {

    @Override
    public String hookName() {
        return getClass().getName();
    }

    @Override
    public void consumeMessageBefore(ConsumeMessageContext context) {}

    @Override
    public void consumeMessageAfter(ConsumeMessageContext context) {

    }

}
