
package io.github.hyfsy.frame.core.route.governance.swimminglane;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.RouteData;
import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfig;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

// 整合灰度发布和流量控制

// 流量入口
// 1获取要转发的服务，通过服务获取泳道组
// 2通过服务实例获取具体泳道
// 2.1泳道组排序后校验每个泳道的流量规则和实例是否匹配
// 2.1.1存在匹配的泳道，则直接选择
// 2.1.2不存在匹配的泳道，检查fallback
// 2.1.2.1不存在fallback则走比例分流
// 2.1.2.2存在fallback则走fallback，fallback没有则走比例分流
// 3根据所有泳道的比例进行分流
// 4分流比例为0，兜底默认基线环境

// 服务
// 1判断存在本地tag
// 1.1不存在本地tag，则走【流量入口】的逻辑
// 1.2存在本地tag，通过要转发的服务+tag获取具体泳道，通过泳道匹配
// 1.2.1泳道匹配，则直接选择
// 1.2.2泳道不匹配，则走【流量入口】的逻辑

/**
 *
 */
public class SwimmingLaneFlowManagerV1 {

    private final GovernanceConfigRepository governanceConfigRepository;

    private final RequestContextProvider requestContextProvider;

    private RestDynamicConditionMatcher restDynamicConditionMatcher;

    public SwimmingLaneFlowManagerV1(GovernanceConfigRepository governanceConfigRepository,
        RequestContextProvider requestContextProvider) {
        this.governanceConfigRepository = governanceConfigRepository;
        this.requestContextProvider = requestContextProvider;
    }

    /**
     * @return 没有过滤时返回false，其他返回true
     */
    public boolean filterServers(String serviceName, List<Server> servers) {

        if (serviceName == null || CollectionUtils.isEmpty(servers)) {
            return false;
        }

        // 无路由配置
        SwimmingLaneConfig swimmingLaneConfig = getSwimmingLaneConfig(serviceName);
        // 目标服务没有任何配置，则不进行任何流量处理，直接走服务所有实例
        if (swimmingLaneConfig == null) {
            return false;
        }

        SwimmingLane swimmingLane = match(serviceName, swimmingLaneConfig);
        if (swimmingLane == null) {
            if (swimmingLaneConfig.isStrict()) {
                servers.clear(); // 严格模式，无匹配的泳道对象，则直接拒绝所有
                return true;
            }
            return false;
        }

        String tag = swimmingLane.getTag();

        filterServerByTag(servers, tag, swimmingLaneConfig.isStrict());

        return true;
    }

    public RestDynamicConditionMatcher getRestDynamicConditionMatcher() {
        return restDynamicConditionMatcher;
    }

    public void setRestDynamicConditionMatcher(RestDynamicConditionMatcher restDynamicConditionMatcher) {
        this.restDynamicConditionMatcher = restDynamicConditionMatcher;
    }

    private SwimmingLane match(String serviceName, SwimmingLaneConfig swimmingLaneConfig) {

        boolean strict = swimmingLaneConfig.isStrict();
        SwimmingLane swimmingLane;
        // 严格模式，不能任意切换泳道
        if (strict) {
            RouteData routeData = RouteDataBinder.getRouteData();
            if (!StringUtils.hasText(routeData.getTag())) {
                swimmingLane = getBaseSwimmingLane(serviceName);
            } else {
                swimmingLane = getSwimmingLane(serviceName, routeData.getTag());
            }
        } else {
            swimmingLane = serviceMatch(serviceName, swimmingLaneConfig);
        }

        return swimmingLane;
    }

    /**
     * 服务内使用
     */
    private SwimmingLane serviceMatch(String serviceName, SwimmingLaneConfig swimmingLaneConfig) {

        RouteData routeData = RouteDataBinder.getRouteData();
        if (!StringUtils.hasText(routeData.getTag())) {
            return entryMatch(serviceName, swimmingLaneConfig);
        }

        // 硬编码动态匹配-优先
        SwimmingLane dynamicMatchedSwimmingLane = chooseSwimmingLaneByDynamicMatch(swimmingLaneConfig);
        if (dynamicMatchedSwimmingLane != null) {
            return dynamicMatchedSwimmingLane;
        }

        // 指定tag的泳道
        SwimmingLane swimmingLane = swimmingLaneConfig.getSwimmingLaneByTag(routeData.getTag());
        if (swimmingLane != null) {
            // 匹配泳道
            SwimmingLane matchedSwimmingLane = chooseSwimmingLaneByMatch(swimmingLane);
            if (matchedSwimmingLane != null) {
                return matchedSwimmingLane;
            }

            // 配置fallback
            SwimmingLane fallbackSwimmingLane = chooseSwimmingLaneByFallback(swimmingLane, swimmingLaneConfig);
            if (fallbackSwimmingLane != null) {
                return fallbackSwimmingLane;
            }
        }

        // 按照流量比例分流
        List<SwimmingLane> swimmingLanes = GovernanceConfigHelper.getOrderedSwimmingLanes(swimmingLaneConfig);
        SwimmingLane chooseSwimmingLane = chooseSwimmingLaneByRatio(swimmingLanes);
        if (chooseSwimmingLane != null) {
            return chooseSwimmingLane;
        }

        // 兜底基线
        return getBaseSwimmingLane(serviceName);
    }

    /**
     * 流量入口使用（忽略流量携带tag的情况）（有时流量入口也是其他服务的上游，所以统一调用{@link #serviceMatch)}）
     */
    private SwimmingLane entryMatch(String serviceName, SwimmingLaneConfig swimmingLaneConfig) {

        List<SwimmingLane> swimmingLanes = GovernanceConfigHelper.getOrderedSwimmingLanes(swimmingLaneConfig);

        // 硬编码动态匹配
        SwimmingLane dynamicMatchedSwimmingLane = chooseSwimmingLaneByDynamicMatch(swimmingLaneConfig);
        if (dynamicMatchedSwimmingLane != null) {
            return dynamicMatchedSwimmingLane;
        }

        // 规则匹配
        SwimmingLane matchedSwimmingLane = chooseSwimmingLanesByMatch(swimmingLanes);
        if (matchedSwimmingLane != null) {
            return matchedSwimmingLane;
        }

        // 比例分流
        SwimmingLane chooseSwimmingLane = chooseSwimmingLaneByRatio(swimmingLanes);
        if (chooseSwimmingLane != null) {
            return chooseSwimmingLane;
        }

        // 兜底基线
        return getBaseSwimmingLane(serviceName);
    }

    private SwimmingLane chooseSwimmingLaneByMatch(SwimmingLane swimmingLane) {
        if (swimmingLane.match(requestContextProvider)) {
            return swimmingLane;
        }
        return null;
    }

    private SwimmingLane chooseSwimmingLanesByMatch(List<SwimmingLane> swimmingLanes) {
        for (SwimmingLane swimmingLane : swimmingLanes) {
            if (swimmingLane.hasRules()) { // 流量入口处仅匹配有规则的
                boolean matched = swimmingLane.match(requestContextProvider);
                if (matched) {
                    return swimmingLane;
                }
            }
        }
        return null;
    }

    private SwimmingLane chooseSwimmingLaneByDynamicMatch(SwimmingLaneConfig swimmingLaneConfig) {

        if (restDynamicConditionMatcher == null) {
            return null;
        }

        // 动态匹配泳道
        boolean dynamicMatched = restDynamicConditionMatcher.match(requestContextProvider);
        if (dynamicMatched) {
            String dynamicTag = restDynamicConditionMatcher.getDynamicTag(requestContextProvider);
            if (StringUtils.hasText(dynamicTag)) {
                return swimmingLaneConfig.getSwimmingLaneByTag(dynamicTag);
            }
        }
        return null;
    }

    private SwimmingLane chooseSwimmingLaneByFallback(SwimmingLane swimmingLane,
        SwimmingLaneConfig swimmingLaneConfig) {
        String fallbackTag = swimmingLane.getFallbackTag();
        if (StringUtils.hasText(fallbackTag)) {
            return swimmingLaneConfig.getSwimmingLaneByTag(fallbackTag);
        }
        return null;
    }

    private SwimmingLane chooseSwimmingLaneByRatio(List<SwimmingLane> swimmingLanes) {
        int size = swimmingLanes.size();
        double[] weights = new double[size];
        double sum = 0.0D;
        for (int i = 0; i < swimmingLanes.size(); i++) {
            SwimmingLane lane = swimmingLanes.get(i);
            int weight = lane.getRatio();
            weights[i] = sum + weight;
            sum = weights[i];
        }
        // ratio都为0，都没配置权重，需要忽略走基线环境，返回null
        if (sum == 0) {
            return null;
        }
        // 配置错误，直接忽略
        if (sum < 0) {
            return null;
        }
        double random = ThreadLocalRandom.current().nextDouble(0, sum);
        int chooseIdx = Arrays.binarySearch(weights, random);
        if (chooseIdx < 0) {
            chooseIdx = -chooseIdx - 1; // bs特性
        }
        return swimmingLanes.get(chooseIdx);
    }

    private SwimmingLaneConfig getSwimmingLaneConfig(String serviceName) {
        GovernanceConfig governanceConfig = governanceConfigRepository.getGovernanceConfig();
        return GovernanceConfigHelper.getSwimmingLaneConfig(governanceConfig, serviceName);
    }

    private SwimmingLane getSwimmingLane(String serviceName, String tag) {
        SwimmingLaneConfig swimmingLaneConfig = getSwimmingLaneConfig(serviceName);
        if (swimmingLaneConfig == null) {
            return null;
        }
        return swimmingLaneConfig.getSwimmingLaneByTag(tag);
    }

    private boolean containsSwimmingLaneConfig(String serviceName) {
        return getSwimmingLaneConfig(serviceName) != null;
    }

    private SwimmingLane getBaseSwimmingLane(String serviceName) {
        SwimmingLane swimmingLane = getSwimmingLane(serviceName, RouteConstant.TAG_BASE);
        // 配置对象不能直接内存操作，并发不安全
        // if (swimmingLane == null) {
        // swimmingLane = storeBaseSwimmingLane(serviceName);
        // }
        return swimmingLane;
    }

    private SwimmingLane storeBaseSwimmingLane(String serviceName) {
        // 添加基线泳道配置
        SwimmingLane baseSwimmingLane = createBaseSwimmingLane();
        GovernanceConfig governanceConfig = governanceConfigRepository.getGovernanceConfig();
        if (governanceConfig == null) {
            governanceConfig = GovernanceConfigHelper.createGovernanceConfig();
        }
        GovernanceConfigHelper.addSwimmingLane(governanceConfig, serviceName, baseSwimmingLane);
        governanceConfigRepository.saveGovernanceConfig(governanceConfig);
        return baseSwimmingLane;
    }

    private SwimmingLane createBaseSwimmingLane() {
        SwimmingLane baseSwimmingLane = new SwimmingLane();
        baseSwimmingLane.setTag("");
        baseSwimmingLane.setRatio(100);
        return baseSwimmingLane;
    }

    private void filterServerByTag(List<Server> servers, String tag, boolean strict) {

        // tag匹配
        List<Server> nonMatchServers = new ArrayList<>();
        for (Server server : servers) {
            Map<String, String> metadata = server.getMetadata();
            String remoteTag = metadata.get(RouteConstant.TAG);
            // 基线
            if (!StringUtils.hasText(tag) && !StringUtils.hasText(remoteTag)) {
            }
            // 匹配tag
            else if (tag.equals(remoteTag)) {
            }
            // 其他过滤掉
            else {
                nonMatchServers.add(server);
            }
        }

        // 非全部移除，不用走fallback
        if (nonMatchServers.size() != servers.size()) {
            servers.removeAll(nonMatchServers);
        }
        // 严格模式，全部移除
        else if (strict) {
            servers.clear();
        }
        // 宽容模式全部移除，fallback基线
        else {
            List<Server> nonBaselineServers = new ArrayList<>();
            for (Server server : servers) {
                String remoteTag = server.getMetadata().get(RouteConstant.TAG);
                if (StringUtils.hasText(remoteTag)) {
                    nonBaselineServers.add(server);
                }
            }
            servers.removeAll(nonBaselineServers);
        }
    }
}
