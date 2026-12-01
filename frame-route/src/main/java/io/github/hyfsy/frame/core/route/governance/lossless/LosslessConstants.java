
package io.github.hyfsy.frame.core.route.governance.lossless;

public class LosslessConstants {

    /**
     * 端点
     */
    public static final String ENDPOINT_PREFIX = "/lossless";
    public static final String ENDPOINT_OFFLINE = ENDPOINT_PREFIX + "/offline";
    public static final String ENDPOINT_GOAWAY = ENDPOINT_PREFIX + "/goAway";
    public static final String ENDPOINT_READINESS = ENDPOINT_PREFIX + "/readiness";

    /**
     * 主动通知的协议 TODO 目前仅支持http
     */
    public static final String GO_AWAY_NOTICE_PROTOCOL = "http";

    /**
     * 安全头，用于添加notify端点的检查，避免不必要的添加
     */
    public static final String SECURE_HEADER = "X-LOSSLESS-NOTICE-IDENTITY";
    public static final String SECURE_HEADER_VALUE = "grace";

    /**
     * notify端点头，下游服务信息
     * <p>
     * 请求中自动获取的不一定正确，下游服务注册的服务信息里获取
     */
    public static final String CONSUMER_ENDPOINT_HEADER = "X-LOSSLESS-CONSUMER-ENDPOINT";

    /**
     * notify终止头，上游服务信息
     */
    public static final String GOAWAY_ENDPOINT_HEADER = "X-LOSSLESS-GOAWAY-ENDPOINT";
    public static final String GOAWAY_SERVICE_NAME_HEADER = "X-LOSSLESS-GOAWAY-SERVICE-NAME";

    /**
     * thread name
     */
    public static final String REGISTER_DELAY_THREAD_NAME = "lossless-register-delay-thread";
    public static final String WARMUP_THREAD_NAME = "lossless-warmup-thread";
    public static final String GRACE_SHUTDOWN_THREAD_NAME = "lossless-grace-shutdown-thread";
    public static final String GOAWAY_NOTIFY_THREAD_NAME_PREFIX = "lossless-goaway-notify-thread";
}
