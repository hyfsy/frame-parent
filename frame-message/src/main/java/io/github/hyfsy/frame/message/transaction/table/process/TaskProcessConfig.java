
package io.github.hyfsy.frame.message.transaction.table.process;

public class TaskProcessConfig {
    /**
     * 任务处理线程池大小
     */
    private int threadPoolSize = Runtime.getRuntime().availableProcessors() * 2;
    /**
     * 任务处理通知初始周期
     */
    private int notifyInitialInterval = 15_000;
    /**
     * 任务处理通知周期
     */
    private int notifyInterval = 15_000;

    public int getThreadPoolSize() {
        return threadPoolSize;
    }

    public void setThreadPoolSize(int threadPoolSize) {
        this.threadPoolSize = threadPoolSize;
    }

    public int getNotifyInitialInterval() {
        return notifyInitialInterval;
    }

    public void setNotifyInitialInterval(int notifyInitialInterval) {
        this.notifyInitialInterval = notifyInitialInterval;
    }

    public int getNotifyInterval() {
        return notifyInterval;
    }

    public void setNotifyInterval(int notifyInterval) {
        this.notifyInterval = notifyInterval;
    }
}
