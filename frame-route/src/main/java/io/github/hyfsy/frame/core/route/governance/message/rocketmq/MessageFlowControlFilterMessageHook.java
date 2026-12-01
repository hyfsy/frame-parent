
package io.github.hyfsy.frame.core.route.governance.message.rocketmq;

import java.util.Iterator;
import java.util.List;

import io.github.hyfsy.frame.core.route.governance.message.FilterSide;
import org.apache.rocketmq.client.hook.FilterMessageContext;
import org.apache.rocketmq.client.hook.FilterMessageHook;
import org.apache.rocketmq.common.message.MessageExt;

/**
 * 客户端过滤
 */
public class MessageFlowControlFilterMessageHook implements FilterMessageHook {

    private final RocketMQMessageFlowManager messageFlowManager;

    public MessageFlowControlFilterMessageHook(RocketMQMessageFlowManager messageFlowManager) {
        this.messageFlowManager = messageFlowManager;
    }

    @Override
    public String hookName() {
        return getClass().getName();
    }

    @Override
    public void filterMessage(FilterMessageContext context) {

        if (messageFlowManager.getMessageGrayConfig().getFilterSide() == FilterSide.SERVER) {
            return;
        }

        List<MessageExt> messages = context.getMsgList();
        Iterator<MessageExt> iterator = messages.iterator();
        while (iterator.hasNext()) {
            MessageExt message = iterator.next();
            boolean match = messageFlowManager.clientFilter(message);
            if (!match) {
                iterator.remove();
            }
        }
    }
}
