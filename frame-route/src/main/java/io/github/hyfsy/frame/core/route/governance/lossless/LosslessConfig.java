
package io.github.hyfsy.frame.core.route.governance.lossless;

import java.util.List;

/**
 * 注意无损配置需要上下游都接入
 */
public class LosslessConfig {

    // TODO 测试完毕默认改为true
    private boolean enabled = false;
    /**
     * 预热时长（s）
     */
    private long warmupTime = 120L;
    /**
     * 预热曲线斜率，预热曲线预热过程QPS所呈现曲线形状，如2表示曲线形状呈2次曲线形状
     */
    private double funcType = 2;
    /**
     * 延迟注册时间，单位为秒。相较于正常状态，应用启动将延迟x（x指所设的值）秒后再向注册中心注册应用或服务
     */
    private long delayTime = 0L;
    /**
     * 服务注册：通过就绪检查前完成
     */
    private boolean aligned = true;
    /**
     * 服务预热：通过就绪检查前完成
     */
    private boolean related = false;
    /**
     * 是否显示无损上下线处理明细
     */
    private boolean detail = true;
    /**
     * 是否开启服务提供者主动通知
     * <p>
     * 一般来说通常的头传递就够了，无需主动强制刷新服务列表
     * <p>
     * 但有可能会在提供者刚好走完下线流程、即将停机时，消费者请求正好过来，此时就会出现请求报错的问题。这个时候，就需要开启主动通知。 换句话说，如果消费者的流量非常“稀疏”，就建议您为提供者开启主动通知的功能。
     */
    private boolean notify = false;

    private Delay delay = new Delay();

    private Warmup warmup = new Warmup();

    private Notice notice = new Notice();

    private Grace grace = new Grace();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public long getWarmupTime() {
        return warmupTime;
    }

    public void setWarmupTime(long warmupTime) {
        this.warmupTime = warmupTime;
    }

    public double getFuncType() {
        return funcType;
    }

    public void setFuncType(double funcType) {
        this.funcType = funcType;
    }

    public long getDelayTime() {
        return delayTime;
    }

    public void setDelayTime(long delayTime) {
        this.delayTime = delayTime;
    }

    public boolean isAligned() {
        return aligned;
    }

    public void setAligned(boolean aligned) {
        this.aligned = aligned;
    }

    public boolean isRelated() {
        return related;
    }

    public void setRelated(boolean related) {
        this.related = related;
    }

    public boolean isDetail() {
        return detail;
    }

    public void setDetail(boolean detail) {
        this.detail = detail;
    }

    public boolean isNotify() {
        return notify;
    }

    public void setNotify(boolean notify) {
        this.notify = notify;
    }

    public Delay getDelay() {
        return delay;
    }

    public void setDelay(Delay delay) {
        this.delay = delay;
    }

    public Warmup getWarmup() {
        return warmup;
    }

    public void setWarmup(Warmup warmup) {
        this.warmup = warmup;
    }

    public Notice getNotice() {
        return notice;
    }

    public void setNotice(Notice notice) {
        this.notice = notice;
    }

    public Grace getGrace() {
        return grace;
    }

    public void setGrace(Grace grace) {
        this.grace = grace;
    }

    public static class Delay {

        /**
         * 是否异步延迟注册
         */
        private boolean async = false;

        public boolean isAsync() {
            return async;
        }

        public void setAsync(boolean async) {
            this.async = async;
        }
    }

    public static class Warmup {
        /**
         * 忽略路径为 /xxx、/yyy/zz 的请求对预热流程的触发，多个逗号分隔
         */
        private List<String> ignoredPaths;

        public List<String> getIgnoredPaths() {
            return ignoredPaths;
        }

        public void setIgnoredPaths(List<String> ignoredPaths) {
            this.ignoredPaths = ignoredPaths;
        }
    }

    public static class Notice {

        // 这两个参数是防止内存溢出的，目前暂时不考虑，先放这
        private long noticeEndpointCapacity = 100;
        private long noticeEndpointExpireTime = 60L;

        private long blackEndpointExpireTime = 120L;

        /**
         * TODO 改为使用内部服务器
         * <p>
         * goaway请求的协议 TODO 目前仅支持http
         */
        private String goAwayProtocol = LosslessConstants.GO_AWAY_NOTICE_PROTOCOL;

        public long getNoticeEndpointCapacity() {
            return noticeEndpointCapacity;
        }

        public void setNoticeEndpointCapacity(long noticeEndpointCapacity) {
            this.noticeEndpointCapacity = noticeEndpointCapacity;
        }

        public long getNoticeEndpointExpireTime() {
            return noticeEndpointExpireTime;
        }

        public void setNoticeEndpointExpireTime(long noticeEndpointExpireTime) {
            this.noticeEndpointExpireTime = noticeEndpointExpireTime;
        }

        public long getBlackEndpointExpireTime() {
            return blackEndpointExpireTime;
        }

        public void setBlackEndpointExpireTime(long blackEndpointExpireTime) {
            this.blackEndpointExpireTime = blackEndpointExpireTime;
        }

        public String getGoAwayProtocol() {
            return goAwayProtocol;
        }

        public void setGoAwayProtocol(String goAwayProtocol) {
            this.goAwayProtocol = goAwayProtocol;
        }
    }

    public static class Grace {

        private long waitNotifyTime = 20L;
        private long waitShutdownTime = 120L;
        private long waitShutdownCheckTime = 1L;

        public long getWaitNotifyTime() {
            return waitNotifyTime;
        }

        public void setWaitNotifyTime(long waitNotifyTime) {
            this.waitNotifyTime = waitNotifyTime;
        }

        public long getWaitShutdownTime() {
            return waitShutdownTime;
        }

        public void setWaitShutdownTime(long waitShutdownTime) {
            this.waitShutdownTime = waitShutdownTime;
        }

        public long getWaitShutdownCheckTime() {
            return waitShutdownCheckTime;
        }

        public void setWaitShutdownCheckTime(long waitShutdownCheckTime) {
            this.waitShutdownCheckTime = waitShutdownCheckTime;
        }
    }
}
