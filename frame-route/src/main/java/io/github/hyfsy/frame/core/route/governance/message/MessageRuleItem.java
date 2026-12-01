
package io.github.hyfsy.frame.core.route.governance.message;

import org.apache.rocketmq.common.message.MessageExt;

public class MessageRuleItem {

    private MessageConditionType type = MessageConditionType.HEADER; // header/payload
    private String name;
    private MessageExpr condition; // 前缀、精确、正则
    private String value;

    public boolean match(MessageExt messageExt) {
        if (type == MessageConditionType.HEADER) {
            String headerValue = messageExt.getUserProperty(name);
            return matchInner(headerValue);
        }
        // else if (type == MessageConditionType.PAYLOAD) {
        // // String paramValue = messageExt.getBody();
        // return matchInner(paramValue);
        // }
        else {
            throw new UnsupportedOperationException(type.name());
        }
    }

    private boolean matchInner(String matchValue) {
        if (condition == MessageExpr.PREFIX) {
            return value.startsWith(matchValue);
        } else if (condition == MessageExpr.EXACT) {
            return value.equals(matchValue);
        } else if (condition == MessageExpr.REGEX) {
            return value.matches(matchValue);
        } else {
            throw new IllegalArgumentException("unknown condition: " + condition);
        }
    }

    public MessageConditionType getType() {
        return type;
    }

    public void setType(MessageConditionType type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public MessageExpr getCondition() {
        return condition;
    }

    public void setCondition(MessageExpr condition) {
        this.condition = condition;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
