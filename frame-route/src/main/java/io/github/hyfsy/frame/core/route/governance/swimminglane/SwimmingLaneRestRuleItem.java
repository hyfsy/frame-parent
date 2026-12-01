
package io.github.hyfsy.frame.core.route.governance.swimminglane;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

import io.github.hyfsy.frame.core.route.governance.swimminglane.request.RouteRequest;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.governance.request.RequestConditionType;
import io.github.hyfsy.frame.core.route.governance.request.RequestExpr;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

public class SwimmingLaneRestRuleItem {

    // weak暂时不考虑，一般数据不会很大
    private static final Map<String, Pattern> patternCache = new ConcurrentHashMap<>();

    private RequestConditionType type = RequestConditionType.HEADER; // header/param
    private String name;
    private RequestExpr condition; // 前缀、精确、正则
    private String value;

    /**
     * @deprecated {@link #match(RouteRequest)}
     */
    @Deprecated
    public boolean match(RequestContextProvider requestContextProvider) {
        if (type == RequestConditionType.HEADER) {
            String headerValue = requestContextProvider.getHeaderFirst(name);
            return matchInner(headerValue);
        } else if (type == RequestConditionType.PARAM) {
            String paramValue = requestContextProvider.getParameterFirst(name);
            return matchInner(paramValue);
        } else if (type == RequestConditionType.COOKIE) {
            String cookieValue = requestContextProvider.getCookieFirst(name);
            return matchInner(cookieValue);
        } else {
            throw new UnsupportedOperationException(type.name());
        }
    }

    public boolean match(RouteRequest request) {
        if (type == RequestConditionType.HEADER) {
            String headerValue = request.getHeaderFirst(name);
            return matchInner(headerValue);
        } else if (type == RequestConditionType.PARAM) {
            String paramValue = request.getParameterFirst(name);
            return matchInner(paramValue);
        } else if (type == RequestConditionType.COOKIE) {
            String cookieValue = request.getCookieFirst(name);
            return matchInner(cookieValue);
        } else {
            throw new UnsupportedOperationException(type.name());
        }
    }

    private boolean matchInner(String conditionValue) {
        if (condition == RequestExpr.PREFIX) {
            return StringUtils.hasText(conditionValue) && value.startsWith(conditionValue);
        } else if (condition == RequestExpr.EXACT) {
            return Objects.equals(value, conditionValue);
        } else if (condition == RequestExpr.CONTAIN) {
            return StringUtils.hasText(conditionValue) && value.contains(conditionValue);
        } else if (condition == RequestExpr.REGEX) {
            patternCache.computeIfAbsent(value, Pattern::compile);
            Pattern pattern = patternCache.get(value);
            return StringUtils.hasText(conditionValue) && pattern.matcher(conditionValue).matches();
        } else if (condition == RequestExpr.PERCENT) {
            return StringUtils.hasText(conditionValue) && (conditionValue.hashCode() % 100) < Integer.parseInt(value);
        } else {
            throw new IllegalArgumentException("unknown condition: " + condition);
        }
    }

    public RequestConditionType getType() {
        return type;
    }

    public void setType(RequestConditionType type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public RequestExpr getCondition() {
        return condition;
    }

    public void setCondition(RequestExpr condition) {
        this.condition = condition;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
