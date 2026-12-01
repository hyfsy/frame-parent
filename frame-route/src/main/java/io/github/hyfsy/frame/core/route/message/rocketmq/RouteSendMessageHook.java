
package io.github.hyfsy.frame.core.route.message.rocketmq;

import io.github.hyfsy.frame.core.route.RouteDataBinder;
import org.apache.rocketmq.client.hook.SendMessageContext;
import org.apache.rocketmq.client.hook.SendMessageHook;

public class RouteSendMessageHook implements SendMessageHook {

    @Override
    public String hookName() {
        return getClass().getName();
    }

    @Override
    public void sendMessageBefore(SendMessageContext context) {

        RouteDataBinder.rebind((k, v) -> context.getMessage().putUserProperty(k, v));

        // TODO payload动态打标，如业务上某些用户打标，其他不打的情况

    }

    @Override
    public void sendMessageAfter(SendMessageContext context) {

    }
}
