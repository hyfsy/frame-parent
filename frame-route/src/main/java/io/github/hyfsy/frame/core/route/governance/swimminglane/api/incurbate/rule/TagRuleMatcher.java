package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule;

import io.github.hyfsy.frame.core.route.governance.swimminglane.request.DynamicRouteRequest;
import io.github.hyfsy.frame.core.route.governance.swimminglane.request.RouteRequest;
import io.github.hyfsy.frame.core.route.dubbo.IDubboRouteRequest;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.dto.TagRule;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TagRuleMatcher {

    private final SpringCloudRuleMatcher springCloudRuleMatcher = new SpringCloudRuleMatcher();
    private final DubboRuleMatcher dubboRuleMatcher = new DubboRuleMatcher();

    public boolean match(TagRule tagRule, RouteRequest routeRequest) {
        TagRule.Rules rules = tagRule.getRules();

        if (isDubboRouteRequest(routeRequest)) {
            if (!CollectionUtils.isEmpty(rules.getDubbo())) {
                IDubboRouteRequest dubboRouteRequest = castDubboRouteRequest(routeRequest);
                for (TagRule.DubboRule dubboRule : rules.getDubbo()) {
                    if (dubboRuleMatcher.match(dubboRule, dubboRouteRequest)) {
                        return true;
                    }
                }
            }
        }
        else {

            if (!CollectionUtils.isEmpty(rules.getSpringcloud())) {
                List<TagRule.SpringCloudRule> springCloudRules = new ArrayList<>(rules.getSpringcloud());
                springCloudRules.sort(Comparator.comparingInt(TagRule.SpringCloudRule::getPriority));

                for (TagRule.SpringCloudRule springCloudRule : springCloudRules) {
                    if (springCloudRuleMatcher.match(springCloudRule, routeRequest)) {
                        return true;
                    }
                }
            }

        }

        return false;
    }

    private boolean isDubboRouteRequest(RouteRequest routeRequest) {
        if (!(routeRequest instanceof DynamicRouteRequest)) {
            return false;
        }
        return ((DynamicRouteRequest) routeRequest).getDelegateRouteRequest() instanceof IDubboRouteRequest;
    }

    private IDubboRouteRequest castDubboRouteRequest(RouteRequest routeRequest) {
        if (!(routeRequest instanceof DynamicRouteRequest)) {
            throw new IllegalArgumentException(routeRequest.getClass().getName() + " not a DynamicRouteRequest instance");
        }
        RouteRequest delegateRouteRequest = ((DynamicRouteRequest) routeRequest).getDelegateRouteRequest();
        if (!(delegateRouteRequest instanceof IDubboRouteRequest)) {
            throw new ClassCastException(
                    delegateRouteRequest.getClass().getName() + " cannot be cast to " + IDubboRouteRequest.class.getName());
        }
        return (IDubboRouteRequest)delegateRouteRequest;
    }
}
