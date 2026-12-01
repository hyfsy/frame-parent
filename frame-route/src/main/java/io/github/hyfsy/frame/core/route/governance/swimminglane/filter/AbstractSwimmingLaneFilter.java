
package io.github.hyfsy.frame.core.route.governance.swimminglane.filter;

import java.util.List;
import java.util.Objects;
import java.util.Stack;
import java.util.stream.Collectors;

import io.github.hyfsy.frame.core.route.governance.swimminglane.request.DynamicRouteRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.discovery.MetadataKey;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLane;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneConfig;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneFilter;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

public abstract class AbstractSwimmingLaneFilter implements SwimmingLaneFilter {

    // true用于本地测试，false用于生产
    private static final boolean THROW_EX_WHEN_CONFIG_ERROR = Boolean.parseBoolean(
        System.getProperty(FrameConstants.PROPERTY_PREFIX + ".route.traffic-lane.throw-ex-when-config-error", "true"));

    @Autowired
    private RequestContextProvider requestContextProvider;

    protected boolean innerFilterServersBySpecified(SwimmingLane specifiedSwimmingLane,
        SwimmingLaneConfig swimmingLaneConfig, List<Server> servers) {
        return innerFilterServersBySpecified0(specifiedSwimmingLane, swimmingLaneConfig, servers, new Stack<>());
    }

    // 先匹配后fallback，递归匹配
    protected SwimmingLane chooseSwimmingLaneByMatchWithFallback(SwimmingLane swimmingLane,
        SwimmingLaneConfig swimmingLaneConfig) {
        return chooseSwimmingLaneByMatchWithFallback0(swimmingLane, swimmingLaneConfig, new Stack<>());
    }

    protected SwimmingLane getFallbackSwimmingLane(SwimmingLane swimmingLane, SwimmingLaneConfig swimmingLaneConfig) {
        String fallbackTag = swimmingLane.getFallbackTag();
        if (StringUtils.hasText(fallbackTag)) {
            return swimmingLaneConfig.getSwimmingLaneByTag(fallbackTag);
        }
        return null;
    }

    protected List<Server> filterServersByTag(List<Server> servers, String tag) {
        return servers.stream().filter(s -> {
            String remoteTag = s.getMetadata().get(MetadataKey.TAG);
            if (RouteConstant.TAG_BASE.equals(tag)) { // 基线特殊处理
                return !StringUtils.hasText(remoteTag);
            } else {
                return Objects.equals(remoteTag, tag);
            }
        }).collect(Collectors.toList());
    }

    private boolean innerFilterServersBySpecified0(SwimmingLane specifiedSwimmingLane,
        SwimmingLaneConfig swimmingLaneConfig, List<Server> servers, Stack<String> recursionTraceStack) {

        if (specifiedSwimmingLane == null) {
            return false;
        }

        SwimmingLane matchedSwimmingLane =
            chooseSwimmingLaneByMatchWithFallback(specifiedSwimmingLane, swimmingLaneConfig);
        if (matchedSwimmingLane == null) {
            return false;
        }

        if (recursionTraceStack.contains(specifiedSwimmingLane.getTag())) {
            handleRecursionError(recursionTraceStack, specifiedSwimmingLane.getTag());
            return false;
        }
        recursionTraceStack.push(specifiedSwimmingLane.getTag());

        List<Server> filteredServers = filterServersByTag(servers, matchedSwimmingLane.getTag());
        if (!filteredServers.isEmpty()) {
            servers.retainAll(filteredServers);
            return true;
        } else {
            SwimmingLane fallbackSwimmingLane = getFallbackSwimmingLane(matchedSwimmingLane, swimmingLaneConfig);
            return innerFilterServersBySpecified0(fallbackSwimmingLane, swimmingLaneConfig, servers,
                recursionTraceStack);
        }
    }

    private SwimmingLane chooseSwimmingLaneByMatchWithFallback0(SwimmingLane swimmingLane,
        SwimmingLaneConfig swimmingLaneConfig, Stack<String> recursionTraceStack) {
        if (swimmingLane == null) {
            return null;
        }

        if (recursionTraceStack.contains(swimmingLane.getTag())) {
            handleRecursionError(recursionTraceStack, swimmingLane.getTag());
            return null;
        }
        recursionTraceStack.push(swimmingLane.getTag());

        if (swimmingLane.match(new DynamicRouteRequest(requestContextProvider))) {
            return swimmingLane;
        }

        // 配置fallback
        SwimmingLane fallbackSwimmingLane = getFallbackSwimmingLane(swimmingLane, swimmingLaneConfig);
        return chooseSwimmingLaneByMatchWithFallback0(fallbackSwimmingLane, swimmingLaneConfig, recursionTraceStack);
    }

    private void handleRecursionError(Stack<String> recursionTraceStack, String nowTag) {
        StringBuilder recursionChain = new StringBuilder();
        for (String tag : recursionTraceStack) {
            if (recursionChain.length() != 0) {
                recursionChain.append(" -> ");
            }
            recursionChain.append(tag);
        }
        recursionChain.append(" -> ").append(nowTag);
        String errorMessage = "Choose traffic lane failed, recursion detected (" + recursionChain
            + "), please check your governance config";
        if (THROW_EX_WHEN_CONFIG_ERROR) {
            throw new IllegalStateException(errorMessage);
        } else {
            Loggers.ROUTE.warn(errorMessage);
        }
    }
}
