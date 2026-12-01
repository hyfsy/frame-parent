
package io.github.hyfsy.frame.message;

/**
 * 消息拦截器，创建消息时切入
 */
public interface MessageInterceptor {

    /**
     * 前置消息构建拦截
     * 
     * @param type 消息类型
     * @param payload 消息体
     */
    default void beforeIntercept(String type, Object payload) {}

    /**
     * 消息构建拦截
     *
     * @param builder 消息构建对象
     */
    default void intercept(MessageBuilder builder) {}

    /**
     * 后置消息构建拦截
     *
     * @param message 消息对象
     */
    default void afterIntercept(Message<?> message) {}

}
