
package io.github.hyfsy.frame.message.transaction;

import java.time.Duration;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".message.transaction")
public class MessageTransactionProperties {

    /**
     * 是否启用
     */
    private boolean enabled = true;

    /**
     * 事务类型
     */
    private Type type = Type.TABLE;

    public final Table table = new Table();
    public final PhaseCommit phaseCommit = new PhaseCommit();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public Table getTable() {
        return table;
    }

    public PhaseCommit getPc() {
        return phaseCommit;
    }

    public enum Type {
        /**
         * 不设置-禁用开关兼容（自动配置类不太好设置的情况）
         */
        NONE, //
        /**
         * 事务消息表
         */
        TABLE, //
        /**
         * PhaseCommit
         */
        PHASE_COMMIT, //
        ;
    }

    /**
     * 事务消息表
     */
    public static class Table {

        /**
         * 消息发送最大重试次数
         */
        private int maxRetryTime = 3;
        /**
         * 消息发送线程池大小
         */
        private int threadPoolSize = 8;
        /**
         * 消息发送通知周期
         */
        private int notifyInterval = 15_000;
        /**
         * 消息删除操作由框架自身执行，或自行选择由外部job执行
         */
        private boolean currentClean = true;
        /**
         * 消息删除操作周期
         */
        private Duration cleanInterval = Duration.ofHours(1);

        public int getMaxRetryTime() {
            return maxRetryTime;
        }

        public void setMaxRetryTime(int maxRetryTime) {
            this.maxRetryTime = maxRetryTime;
        }

        public int getThreadPoolSize() {
            return threadPoolSize;
        }

        public void setThreadPoolSize(int threadPoolSize) {
            this.threadPoolSize = threadPoolSize;
        }

        public int getNotifyInterval() {
            return notifyInterval;
        }

        public void setNotifyInterval(int notifyInterval) {
            this.notifyInterval = notifyInterval;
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
    }

    /**
     * PhaseCommit
     */
    public static class PhaseCommit {

    }

}
