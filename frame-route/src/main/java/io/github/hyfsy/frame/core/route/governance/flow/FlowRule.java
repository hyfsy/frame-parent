
package io.github.hyfsy.frame.core.route.governance.flow;

// TODO

/**
 * 动态注入，非硬编码
 */
public class FlowRule {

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
     * 0：快速失败。 1：预热启动。 2：排队等待。
     */
    private int controlBehavior = 0;
    /**
     * 流控效果为排队等待时对应的超时时间，单位毫秒。
     */
    private int maxQueueingTimeMs = 500;
    /**
     * 流控规则阈值。
     */
    private double threshold = 10;
    /**
     * 流控行为。
     * "{\"appName\":\"spring-cloud-a\",\"fallbackBehavior\":{\"webFallbackMode\":0,\"webRespContentType\":0,\"webRespMessage\":\"Blocked\",\"webRespStatusCode\":429},\"id\":977,\"name\":\"Fallback\",\"namespace\":\"default\",\"resourceClassification\":1}"
     */
    private String fallbackObject;
    /**
     * 统计维度，1表示通过请求数。2表示关联接口。3表示链路入口
     */
    private int metricType = 1;
    /**
     * 预留字段。{\"origin\":\"default\", \"test2\": 1}
     */
    private String trafficTags;

}
