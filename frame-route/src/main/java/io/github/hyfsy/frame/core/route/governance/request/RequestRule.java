
package io.github.hyfsy.frame.core.route.governance.request;

import java.util.List;

import io.github.hyfsy.frame.core.route.governance.condtion.ConditionMode;

@Deprecated
public class RequestRule {

    private String frameType; // springcloud/dubbo
    private String path; // 可选
    private List<String>          paths; // 可选
    private ConditionMode         conditionMode = ConditionMode.ALL;
    private List<RequestRuleItem> conditions; // 条件列表

    public String getFrameType() {
        return frameType;
    }

    public void setFrameType(String frameType) {
        this.frameType = frameType;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public List<String> getPaths() {
        return paths;
    }

    public void setPaths(List<String> paths) {
        this.paths = paths;
    }

    public ConditionMode getConditionMode() {
        return conditionMode;
    }

    public void setConditionMode(ConditionMode conditionMode) {
        this.conditionMode = conditionMode;
    }

    public List<RequestRuleItem> getConditions() {
        return conditions;
    }

    public void setConditions(List<RequestRuleItem> conditions) {
        this.conditions = conditions;
    }
}
