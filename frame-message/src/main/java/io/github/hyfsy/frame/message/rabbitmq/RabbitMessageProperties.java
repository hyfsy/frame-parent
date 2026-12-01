
package io.github.hyfsy.frame.message.rabbitmq;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".message.rabbitmq")
public class RabbitMessageProperties {

    /**
     * 默认当前应用名称
     */
    private String rootExchangeName;
    /**
     * 默认当前应用名称.recover
     */
    private String recoverRoutingKey;
    /**
     * confirms等待超时
     */
    private int confirmsTimeoutMillis = RabbitMQConstants.DEFAULT_CONFIRMS_TIMEOUT_MILLIS;
    /**
     * 延迟功能使用插件
     */
    private boolean delayedPluginEnabled = RabbitMQConstants.DEFAULT_DELAYED_PLUGIN_ENABLED;

    public String getRootExchangeName() {
        return rootExchangeName;
    }

    public void setRootExchangeName(String rootExchangeName) {
        this.rootExchangeName = rootExchangeName;
    }

    public String getRecoverRoutingKey() {
        return recoverRoutingKey;
    }

    public void setRecoverRoutingKey(String recoverRoutingKey) {
        this.recoverRoutingKey = recoverRoutingKey;
    }

    public int getConfirmsTimeoutMillis() {
        return confirmsTimeoutMillis;
    }

    public void setConfirmsTimeoutMillis(int confirmsTimeoutMillis) {
        this.confirmsTimeoutMillis = confirmsTimeoutMillis;
    }

    public boolean isDelayedPluginEnabled() {
        return delayedPluginEnabled;
    }

    public void setDelayedPluginEnabled(boolean delayedPluginEnabled) {
        this.delayedPluginEnabled = delayedPluginEnabled;
    }
}
