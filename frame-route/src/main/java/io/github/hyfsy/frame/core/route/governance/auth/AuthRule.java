package io.github.hyfsy.frame.core.route.governance.auth;

import java.util.List;

// TODO

/**
 * 当您的某个微服务应用有安全要求，不希望其他所有应用都能调用时，可以对调用该应用的其他应用进行鉴权，仅允许匹配鉴权规则的应用调用。403
 */
public class AuthRule {

    private int id;
    private String name;

    private boolean black = false;
    /**
     * 被调用方（应用）
     */
    private String serviceName;
    /**
     * 被调用应用的Path
     */
    private String path;
    /**
     * 是否应用到所有path，path太多不需要一个一个指定的情况
     */
    private boolean allPath = false;
    /**
     * 需要鉴权的调用方应用，可多个
     */
    private List<String> serviceNames;

    /**
     *
     * 规则类型。
     *
     * 0， 按照应用维度。
     * 1，按照命名空间维度。
     */
    private int authType;
}
