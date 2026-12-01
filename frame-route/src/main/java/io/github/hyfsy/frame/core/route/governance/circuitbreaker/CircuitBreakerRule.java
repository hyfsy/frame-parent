package io.github.hyfsy.frame.core.route.governance.circuitbreaker;

// TODO
public class CircuitBreakerRule {

    private boolean enabled = true;
    /**
     * 应用名
     */
    private String serviceName;
    /**
     * 接口资源名
     */
    private String resource;

    /**
     * 熔断比例阈值：触发熔断的比例阈值，取值范围为0 - 1，代表0% - 100%。
     */
    private double threshold = 0.8;

    /**
     * 0：慢调用比例。
     * 1：异常比例。
     */
    private int strategy = 0;

    /**
     * 熔断时长（单位毫秒）：即熔断触发后持续的时间。资源进入熔断状态后，在配置的熔断时长内，请求都会快速失败。取值需要为1000的整数倍，默认值为10000，即10秒。
     */
    private int retryTimeoutMs = 10000;

    /**
     * 统计窗口时长（单位毫秒）：统计的时间窗口长度，取值范围为1秒~120分钟。默认值为20000，即20秒。
     */
    private int StatIntervalMs = 20000;

    /**
     * 规则绑定的行为。"{\"appName\":\"spring-cloud-a\",\"fallbackBehavior\":{\"webFallbackMode\":0,\"webRespContentType\":0,\"webRespMessage\":\"Blocked\",\"webRespStatusCode\":429},\"id\":977,\"name\":\"Fallback\",\"namespace\":\"default\",\"resourceClassification\":1}"
     */
    private String fallbackObject;

    /**
     * 慢调用RT（单位毫秒）：超过该时长则判定为慢请求，阈值类型为慢调用比例时必填。
     */
    private int maxAllowedRtMs = 200;

    /**
     * 触发熔断的最小请求数目，若当前统计窗口请求数小于此值，即使达到熔断条件规则也不会触发。
     */
    private int minRequestAmount = 10;

    /**
     * 熔断恢复每步最小通过数目
     */
    private int halfOpenBaseAmountPerStep = 5;

    /**
     * 熔断恢复阶段数
     */
    private int halfOpenRecoveryStepNum = 1;

}
