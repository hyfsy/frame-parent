
package io.github.hyfsy.frame.core.route.governance.request;

@Deprecated
public class RequestRuleItem {

    private String type; // param/header/cookie/body
    private String name;
    private String condition; // 前缀、精确、包含、正则
    private String value;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
