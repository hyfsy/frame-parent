
package io.github.hyfsy.frame.message;

/**
 * 消息发送异常
 */
public class MessageSendException extends MessageException {

    private final Message<?> msg;

    public MessageSendException(String message, Message<?> msg) {
        super(message);
        this.msg = msg;
    }

    public MessageSendException(String message, Message<?> msg, Throwable cause) {
        super(message, cause);
        this.msg = msg;
    }

    public Message<?> getMsg() {
        return msg;
    }

    @Override
    public String getMessage() {
        return super.getMessage() + ", topic: " + msg.getTopic() + ", type: " + msg.getType() + ", headers: "
                + msg.getHeaders() + ", payload: " + msg.getPayload();
    }
}
