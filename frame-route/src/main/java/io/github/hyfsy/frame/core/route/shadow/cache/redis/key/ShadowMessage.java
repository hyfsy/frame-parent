
package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import org.springframework.data.redis.connection.Message;

public class ShadowMessage implements Message {

    private final Message message;

    public ShadowMessage(Message message) {
        this.message = message;
    }

    @Override
    public byte[] getBody() {
        return message.getBody();
    }

    @Override
    public byte[] getChannel() {
        return (byte[]) RedisShadowTable.shadow(message.getChannel());
    }
}
