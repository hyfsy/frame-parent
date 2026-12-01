
package io.github.hyfsy.frame.core.route.governance.message.rocketmq;

import io.github.hyfsy.frame.core.route.governance.message.Message;
import org.apache.rocketmq.common.message.MessageExt;

import java.util.Map;

public class RocketMQMessage implements Message {

    private final MessageExt message;

    public RocketMQMessage(MessageExt message) {
        this.message = message;
    }

    @Override
    public Map<String, String> getHeaders() {
        return message.getProperties();
    }

    @Override
    public String getHeader(String key) {
        return message.getUserProperty(key);
    }

    @Override
    public Object payload() {
        return message.getBody();
    }
}
