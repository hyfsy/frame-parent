
package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.RouteContext;
import io.github.hyfsy.frame.core.route.RouteData;
import io.github.hyfsy.frame.core.route.dubbo.IDubboRouteRequest;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.dto.TagRule;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.ExpressionEvaluator;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.Cond;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.Condition;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.Operator;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.TriggerPolicy;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

public class DubboRuleMatcher {

    public boolean match(TagRule.DubboRule dubboRule, IDubboRouteRequest dubboRouteRequest) {

        if (!dubboRule.isEnable()) {
            return false;
        }

        if (!appIdMatch(dubboRule.getAppId())) {
            return false;
        }

        if (!simpleMatch(dubboRule.getServiceName(), dubboRouteRequest.serviceName())) {
            return false;
        }
        if (!simpleMatch(dubboRule.getGroup(), dubboRouteRequest.group())) {
            return false;
        }
        if (!simpleMatch(dubboRule.getVersion(), dubboRouteRequest.version())) {
            return false;
        }
        if (!simpleMatch(dubboRule.getMethodName(), dubboRouteRequest.methodName())) {
            return false;
        }

        if (!paramTypesMatch(dubboRule.getParamTypes(), dubboRouteRequest.paramTypes())) {
            return false;
        }

        if (!tagsMatch(dubboRule.getTags(), dubboRouteRequest)) {
            return false;
        }

        TriggerPolicy triggerPolicy = TriggerPolicy.valueOf(dubboRule.getTriggerPolicy());

        if (triggerPolicy == TriggerPolicy.PERCENT) {
            return percentMatch(dubboRule.getArgumentItems(), dubboRouteRequest);
        }

        return contentMatch(dubboRule.getArgumentItems(), Condition.valueOf(dubboRule.getCondition()), dubboRouteRequest);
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

    private boolean simpleMatch(String value, String matchValue) {
        // 没值不比较，默认true
        if (!StringUtils.hasText(value)) {
            return true;
        }
        return value.equals(matchValue);
    }

    private boolean paramTypesMatch(List<String> paramTypes, String[] reqParamTypes) {
        if (CollectionUtils.isEmpty(paramTypes)) {
            return true;
        }

        if (reqParamTypes.length == 0 || paramTypes.size() != reqParamTypes.length) {
            return false;
        }

        for (int i = 0; i < paramTypes.size(); i++) {
            String paramType = paramTypes.get(i);
            String reqParamType = reqParamTypes[i];
            if (!paramType.equals(reqParamType)) {
                return false;
            }
        }
        return true;
    }

    private boolean tagsMatch(List<String> tags, IDubboRouteRequest routeRequest) {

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

    private boolean percentMatch(List<TagRule.DubboRule.ArgumentItem> argumentItems, IDubboRouteRequest routeRequest) {
        if (CollectionUtils.isEmpty(argumentItems)) {
            return true;
        }
        TagRule.DubboRule.ArgumentItem randomArgumentItem =
                ListWeight.choose(argumentItems, TagRule.DubboRule.ArgumentItem::getRate);
        if (randomArgumentItem == null) {
            return false;
        }
        return true;
    }

    private boolean contentMatch(List<TagRule.DubboRule.ArgumentItem> argumentItems, Condition condition, IDubboRouteRequest routeRequest) {

        if (CollectionUtils.isEmpty(argumentItems)) {
            return false;
        }

        Conditioner conditioner = new Conditioner(condition);
        for (TagRule.DubboRule.ArgumentItem argumentItem : argumentItems) {

            String reqValue = getRequestValue(argumentItem, routeRequest);

            Operator operator = Operator.getByText(argumentItem.getOperator());

            boolean matchCond = false;
            if (operator == Operator.RAWVALUE) {
                matchCond = rawvalueOperatorMatch(argumentItem, reqValue);
            } else if (operator == Operator.MOD) {
                matchCond = modOperatorMatch(argumentItem, reqValue);
            } else if (operator == Operator.LIST) {
                matchCond = listOperatorMatch(argumentItem, reqValue);
            }

            if (conditioner.checkAndHasFastResult(matchCond)) {
                return conditioner.getResult();
            }

        }

        return conditioner.getResult();
    }

    private String getRequestValue(TagRule.DubboRule.ArgumentItem argumentItem, IDubboRouteRequest routeRequest) {

        int index = argumentItem.getIndex();
        Object[] arguments = routeRequest.arguments();
        if (index >= arguments.length) {
            // 非法情况
            return null;
        }

        String reqValue = null;
        Object argument = arguments[index];

        String expr = argumentItem.getExpr();
        if (StringUtils.hasText(expr)) {
            argument = simpleEval(expr, argument);
        }

        if (argument != null) {
            reqValue = String.valueOf(argument);
        }

        return reqValue;
    }

    private Object simpleEval(String expr, Object rootValue) {
        // 简单表达式计算，不支持根值为null的情况
        if (rootValue == null) {
            return null;
        }
        try {
            return ExpressionEvaluator.eval(expr, rootValue);
        } catch (Exception e) {
            Loggers.ROUTE.warn("Expression evaluate failed, expr: {}, rootValue:{}", expr, rootValue, e);
            return null;
        }
    }

    private boolean rawvalueOperatorMatch(TagRule.DubboRule.ArgumentItem argumentItem, String reqValue) {
        String value = argumentItem.getValue();

        Cond cond = Cond.getByText(argumentItem.getCond());
        // 数值走datum
        if (cond == Cond.GT || cond == Cond.GE || cond == Cond.LT || cond == Cond.LE) {
            value = argumentItem.getDatum();
        }

        return condMatch(cond, value, reqValue);
    }

    private boolean modOperatorMatch(TagRule.DubboRule.ArgumentItem argumentItem, String reqValue) {
        Cond cond = Cond.getByText(argumentItem.getCond());
        int divisor = argumentItem.getDivisor();
        if (divisor <= 0) {
            throw new IllegalArgumentException("divisor must be greater than 0");
        }
        reqValue = StringUtils.hasText(reqValue) ? String.valueOf(reqValue.hashCode() % divisor) : reqValue;
        String value = String.valueOf(argumentItem.getRemainder());
        return condMatch(cond, value, reqValue);
    }

    private boolean listOperatorMatch(TagRule.DubboRule.ArgumentItem argumentItem, String reqValue) {
        List<String> listValue = argumentItem.getNameList();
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
