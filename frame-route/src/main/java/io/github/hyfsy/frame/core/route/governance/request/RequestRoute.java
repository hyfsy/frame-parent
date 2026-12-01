
package io.github.hyfsy.frame.core.route.governance.request;

import java.util.List;

// 先选服务，后选标签后，进去流量规则配置

/**
 * 标签维度
 */
@Deprecated
public class RequestRoute {

    private String name; // 查看搜索用
    private String appName; // 应用路由的服务名称
    private String tagName; // 针对不同的标签可配置多个不同的规则
    private int ratio; // 流量比例
    private boolean keepTransfer = true; // 链路传递
    private boolean enableRules = true; // 启用流量规则
    private List<RequestRule> rules; // 路由规则列表

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public boolean isKeepTransfer() {
        return keepTransfer;
    }

    public void setKeepTransfer(boolean keepTransfer) {
        this.keepTransfer = keepTransfer;
    }

    public List<RequestRule> getRules() {
        return rules;
    }

    public void setRules(List<RequestRule> rules) {
        this.rules = rules;
    }
}
