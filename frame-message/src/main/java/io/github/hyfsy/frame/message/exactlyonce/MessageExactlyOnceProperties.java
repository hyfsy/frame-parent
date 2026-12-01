
package io.github.hyfsy.frame.message.exactlyonce;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".message.exactly-once")
public class MessageExactlyOnceProperties {

    /**
     * 是否启用
     */
    private boolean enabled = true;
    /**
     * 消息删除操作由框架自身执行，或自行选择由外部job执行
     */
    private boolean currentClean = true;
    /**
     * 消息删除操作周期
     */
    private Duration cleanInterval = Duration.ofHours(1);
    /**
     * 删除多久以前的消息
     */
    private Duration cleanBefore = Duration.ofHours(1);

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isCurrentClean() {
        return currentClean;
    }

    public void setCurrentClean(boolean currentClean) {
        this.currentClean = currentClean;
    }

    public Duration getCleanInterval() {
        return cleanInterval;
    }

    public void setCleanInterval(Duration cleanInterval) {
        this.cleanInterval = cleanInterval;
    }

    public Duration getCleanBefore() {
        return cleanBefore;
    }

    public void setCleanBefore(Duration cleanBefore) {
        this.cleanBefore = cleanBefore;
    }
}
