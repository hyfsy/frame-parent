
package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule;

import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.dto.TagRule;
import io.github.hyfsy.frame.core.route.governance.swimminglane.request.RouteRequest;
import io.github.hyfsy.frame.core.route.RouteContext;
import io.github.hyfsy.frame.core.route.RouteData;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.*;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.util.List;
import java.util.Objects;

public class SpringCloudRuleMatcher {

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public boolean match(TagRule.SpringCloudRule springCloudRule, RouteRequest routeRequest) {
        if (!springCloudRule.isEnable()) {
            return false;
        }

        if (!appIdMatch(springCloudRule.getAppId())) {
            return false;
        }

        if (!pathsMatch(springCloudRule.getPaths(), routeRequest.getURI())) {
            return false;
        }

        if (!tagsMatch(springCloudRule.getTags(), routeRequest)) {
            return false;
        }

        TriggerPolicy triggerPolicy = TriggerPolicy.valueOf(springCloudRule.getTriggerPolicy());

        if (triggerPolicy == TriggerPolicy.PERCENT) {
            return percentMatch(springCloudRule.getRestItems(), routeRequest);
        }

        return contentMatch(springCloudRule.getRestItems(), Condition.valueOf(springCloudRule.getCondition()), routeRequest);
    }

    private boolean appIdMatch(String appId) {
        if (!StringUtils.hasText(appId)) {
            return true;
        }
        RouteData routeData = RouteContext.get().getRouteData();
        if (routeData == null) {
            return false;
        }
        String downstreamAppId = routeData.getAppId();
        return appId.equals(downstreamAppId);
    }

    private boolean pathsMatch(List<String> paths, URI requestUri) {

        if (CollectionUtils.isEmpty(paths)) {
            return true;
        }

        String uriPath = requestUri != null ? requestUri.getPath() : null;
        if (uriPath == null) {
            return false; // 不支持
        }

        boolean matchPath = false;
        for (String path : paths) {
            if (pathMatcher.match(path, uriPath)) {
                matchPath = true;
                break;
            }
        }
        return matchPath;
    }

    private boolean tagsMatch(List<String> tags, RouteRequest routeRequest) {

        if (CollectionUtils.isEmpty(tags)) {
            return true;
        }
        RouteData routeData = RouteContext.get().getRouteData();
        if (routeData != null) {
            String tag = routeData.getTag();
            if (StringUtils.hasText(tag)) {
                if (tags.contains(tag)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean percentMatch(List<TagRule.SpringCloudRule.RestItem> restItems, RouteRequest routeRequest) {
        if (CollectionUtils.isEmpty(restItems)) {
            return true;
        }
        TagRule.SpringCloudRule.RestItem randomRestItem =
                ListWeight.choose(restItems, TagRule.SpringCloudRule.RestItem::getRate);
        if (randomRestItem == null) {
            return false;
        }
        return true;
    }

    private boolean contentMatch(List<TagRule.SpringCloudRule.RestItem> restItems, Condition condition, RouteRequest routeRequest) {

        if (CollectionUtils.isEmpty(restItems)) {
            return true;
        }

        Conditioner conditioner = new Conditioner(condition);
        for (TagRule.SpringCloudRule.RestItem restItem : restItems) {

            String reqValue = getRequestValue(restItem, routeRequest);

            Operator operator = Operator.getByText(restItem.getOperator());

            boolean matchCond = false;
            if (operator == Operator.RAWVALUE) {
                matchCond = rawvalueOperatorMatch(restItem, reqValue);
            } else if (operator == Operator.MOD) {
                matchCond = modOperatorMatch(restItem, reqValue);
            } else if (operator == Operator.LIST) {
                matchCond = listOperatorMatch(restItem, reqValue);
            }

            if (conditioner.checkAndHasFastResult(matchCond)) {
                return conditioner.getResult();
            }
        }

        return conditioner.getResult();
    }

    private String getRequestValue(TagRule.SpringCloudRule.RestItem restItem, RouteRequest routeRequest) {
        String name = restItem.getName();
        String reqValue = null;
        RestItemType restItemType = RestItemType.valueOf(restItem.getType());
        if (restItemType == RestItemType.PARAM) {
            reqValue = routeRequest.getParameterFirst(name);
        } else if (restItemType == RestItemType.HEADER) {
            reqValue = routeRequest.getHeaderFirst(name);
        } else if (restItemType == RestItemType.COOKIE) {
            reqValue = routeRequest.getCookieFirst(name);
        }
        return reqValue;
    }

    private boolean rawvalueOperatorMatch(TagRule.SpringCloudRule.RestItem restItem, String reqValue) {
        String value = restItem.getValue();

        Cond cond = Cond.getByText(restItem.getCond());
        // 数值走datum
        if (cond == Cond.GT || cond == Cond.GE || cond == Cond.LT || cond == Cond.LE) {
            value = restItem.getDatum();
        }

        return condMatch(cond, value, reqValue);
    }

    private boolean modOperatorMatch(TagRule.SpringCloudRule.RestItem restItem, String reqValue) {
        Cond cond = Cond.getByText(restItem.getCond());
        int divisor = restItem.getDivisor();
        if (divisor <= 0) {
            throw new IllegalArgumentException("divisor must be greater than 0");
        }
        reqValue = StringUtils.hasText(reqValue) ? String.valueOf(reqValue.hashCode() % divisor) : reqValue;
        String value = String.valueOf(restItem.getRemainder());
        return condMatch(cond, value, reqValue);
    }

    private boolean listOperatorMatch(TagRule.SpringCloudRule.RestItem restItem, String reqValue) {
        List<String> listValue = restItem.getNameList();
        return !CollectionUtils.isEmpty(listValue) && listValue.contains(reqValue);
    }

    private boolean condMatch(Cond cond, String value, String reqValue) {
        if (cond == Cond.EQ) {
            return Objects.equals(reqValue, value);
        } else if (cond == Cond.GE) {
            return LongValuePredicate.test(reqValue, value, (v1, v2) -> v1 >= v2);
        } else if (cond == Cond.LE) {
            return LongValuePredicate.test(reqValue, value, (v1, v2) -> v1 <= v2);
        } else if (cond == Cond.GT) {
            return LongValuePredicate.test(reqValue, value, (v1, v2) -> v1 > v2);
        } else if (cond == Cond.LT) {
            return LongValuePredicate.test(reqValue, value, (v1, v2) -> v1 < v2);
        }
        throw new UnsupportedOperationException(cond.name());
        // return false;
    }

}
