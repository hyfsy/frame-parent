
package io.github.hyfsy.frame.core.route.governance.swimminglane;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.RouteData;
import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.discovery.MetadataKey;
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
public class SwimmingLaneFlowManagerV2 {

    private final GovernanceConfigRepository governanceConfigRepository;

    private final RequestContextProvider requestContextProvider;

    private RestDynamicConditionMatcher restDynamicConditionMatcher;

    public SwimmingLaneFlowManagerV2(GovernanceConfigRepository governanceConfigRepository,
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

        boolean strict = swimmingLaneConfig.isStrict();
        // 严格模式，不能任意切换泳道
        if (strict) {
            return filterStrict(serviceName, swimmingLaneConfig, servers);
        } else {
            RouteData routeData = RouteDataBinder.getRouteData();
            // 流量入口，无tag
            if (!StringUtils.hasText(routeData.getTag())) {
                return filterEntry(serviceName, swimmingLaneConfig, servers);
            } else {
                return filterService(serviceName, swimmingLaneConfig, servers, routeData.getTag());
            }
        }
    }

    private boolean filterStrict(String serviceName, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers) {
        RouteData routeData = RouteDataBinder.getRouteData();

        SwimmingLane swimmingLane;
        if (!StringUtils.hasText(routeData.getTag())) {
            swimmingLane = swimmingLaneConfig.getSwimmingLaneByTag(RouteConstant.TAG_BASE);
        } else {
            swimmingLane = swimmingLaneConfig.getSwimmingLaneByTag(routeData.getTag());
        }

        // 有服务配置无泳道配置
        if (swimmingLane == null) {
            servers.clear(); // 严格模式，无匹配的泳道对象，则直接拒绝所有
            return true;
        }

        return innerFilterServersByStrict(swimmingLane, servers);
    }

    private boolean innerFilterServersByStrict(SwimmingLane swimmingLane, List<Server> servers) {
        List<Server> filteredServers = filterServersByTag(servers, swimmingLane.getTag());
        if (filteredServers.isEmpty()) {
            servers.clear(); // 严格模式，无匹配的泳道对象，则直接拒绝所有
        } else {
            servers.retainAll(filteredServers);
        }
        return true;
    }

    public RestDynamicConditionMatcher getRestDynamicConditionMatcher() {
        return restDynamicConditionMatcher;
    }

    public void setRestDynamicConditionMatcher(RestDynamicConditionMatcher restDynamicConditionMatcher) {
        this.restDynamicConditionMatcher = restDynamicConditionMatcher;
    }

    private boolean filterService(String serviceName, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers,
        String tag) {

        // 硬编码动态匹配-优先
        SwimmingLane dynamicMatchedSwimmingLane = chooseSwimmingLaneByDynamicMatch(swimmingLaneConfig);
        if (dynamicMatchedSwimmingLane != null) {
            boolean filtered = innerFilterServersByDynamic(dynamicMatchedSwimmingLane, swimmingLaneConfig, servers);
            if (filtered) {
                return true;
            }
        }

        // 指定tag的泳道
        SwimmingLane swimmingLane = swimmingLaneConfig.getSwimmingLaneByTag(tag);
        if (swimmingLane != null) {
            boolean filtered = innerFilterServersBySpecified(swimmingLane, swimmingLaneConfig, servers);
            if (filtered) {
                return true;
            }
        }

        // 按照流量比例分流
        boolean filtered = innerFilterServersByRatio(swimmingLaneConfig, servers);
        if (filtered) {
            return true;
        }

        // 兜底基线
        return innerFilterServersByBase(serviceName, swimmingLaneConfig, servers);
    }

    private boolean innerFilterServersByDynamic(SwimmingLane swimmingLane, SwimmingLaneConfig swimmingLaneConfig,
        List<Server> servers) {
        if (swimmingLane == null) {
            return false;
        }

        swimmingLane = chooseSwimmingLaneByMatchWithFallback(swimmingLane, swimmingLaneConfig);
        if (swimmingLane == null) {
            return false;
        }

        List<Server> filteredServers = filterServersByTag(servers, swimmingLane.getTag());
        if (!filteredServers.isEmpty()) {
            servers.retainAll(filteredServers);
            return true;
        } else {
            SwimmingLane fallbackSwimmingLane = getFallbackSwimmingLane(swimmingLane, swimmingLaneConfig);
            return innerFilterServersByDynamic(fallbackSwimmingLane, swimmingLaneConfig, servers);
        }
    }

    private boolean innerFilterServersBySpecified(SwimmingLane specifiedSwimmingLane,
        SwimmingLaneConfig swimmingLaneConfig, List<Server> servers) {

        if (specifiedSwimmingLane == null) {
            return false;
        }

        SwimmingLane matchedSwimmingLane =
            chooseSwimmingLaneByMatchWithFallback(specifiedSwimmingLane, swimmingLaneConfig);
        if (matchedSwimmingLane == null) {
            return false;
        }

        List<Server> filteredServers = filterServersByTag(servers, matchedSwimmingLane.getTag());
        if (!filteredServers.isEmpty()) {
            servers.retainAll(filteredServers);
            return true;
        } else {
            SwimmingLane fallbackSwimmingLane = getFallbackSwimmingLane(matchedSwimmingLane, swimmingLaneConfig);
            return innerFilterServersBySpecified(fallbackSwimmingLane, swimmingLaneConfig, servers);
        }

    }

    private boolean innerFilterServersByRatio(SwimmingLaneConfig swimmingLaneConfig, List<Server> servers) {

        // 过滤出存在的服务的泳道
        Set<String> serverTags = servers.stream().map(s -> s.getMetadata().get(MetadataKey.TAG))
            .filter(Objects::nonNull).collect(Collectors.toSet());

        List<SwimmingLane> swimmingLanes = GovernanceConfigHelper.getSwimmingLanes(swimmingLaneConfig).stream()
            // match匹配
            .map(s -> chooseSwimmingLaneByMatchWithFallback(s, swimmingLaneConfig)).filter(Objects::nonNull)
            // 去除，防止多个fallback一样
            .distinct()
            // 过滤出存在的服务的泳道
            .filter(s -> serverTags.contains(s.getTag()))
            // 优先级排序，此处没啥用
            .sorted(GovernanceConfigHelper.SWIMMING_LANE_COMPARATOR).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(swimmingLanes)) {
            return false;
        }

        int size = swimmingLanes.size();
        double[] weights = new double[size];
        double sum = 0.0D;
        for (int i = 0; i < size; i++) {
            SwimmingLane lane = swimmingLanes.get(i);
            int weight = lane.getRatio();
            weights[i] = sum + weight;
            sum = weights[i];
        }
        // ratio都为0，都没配置权重，需要忽略走基线环境，返回null
        if (sum == 0) {
            return false;
        }
        // 配置错误，直接忽略
        if (sum < 0) {
            return false;
        }
        double random = ThreadLocalRandom.current().nextDouble(0, sum);
        int chooseIdx = Arrays.binarySearch(weights, random);
        if (chooseIdx < 0) {
            chooseIdx = -chooseIdx - 1; // bs特性
        }
        SwimmingLane matchedSwimmingLane = swimmingLanes.get(chooseIdx);

        List<Server> filteredServers = filterServersByTag(servers, matchedSwimmingLane.getTag());
        if (filteredServers.isEmpty()) {
            return false; // 逻辑上来说不可能走到，此处防错
        }
        servers.retainAll(filteredServers);
        return true;
    }

    private boolean innerFilterServersByBase(String serviceName, SwimmingLaneConfig swimmingLaneConfig,
        List<Server> servers) {

        SwimmingLane baseSwimmingLane = swimmingLaneConfig.getSwimmingLaneByTag(RouteConstant.TAG_BASE);
        if (baseSwimmingLane == null) {
            return false;
        }

        List<Server> filteredServers = filterServersByTag(servers, baseSwimmingLane.getTag());
        if (!filteredServers.isEmpty()) {
            servers.retainAll(filteredServers);
        } else {
            servers.clear(); // 兜底基线，非基线服务全部清空
        }
        return true;
    }

    private boolean filterEntry(String serviceName, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers) {

        // 硬编码动态匹配-优先
        SwimmingLane dynamicMatchedSwimmingLane = chooseSwimmingLaneByDynamicMatch(swimmingLaneConfig);
        if (dynamicMatchedSwimmingLane != null) {
            boolean filtered = innerFilterServersByDynamic(dynamicMatchedSwimmingLane, swimmingLaneConfig, servers);
            if (filtered) {
                return true;
            }
        }

        // 顺序规则匹配
        boolean filtered = innerFilterServersBySortedMatch(swimmingLaneConfig, servers);
        if (filtered) {
            return true;
        }

        // 按照流量比例分流
        filtered = innerFilterServersByRatio(swimmingLaneConfig, servers);
        if (filtered) {
            return true;
        }

        // 兜底基线
        return innerFilterServersByBase(serviceName, swimmingLaneConfig, servers);
    }

    private boolean innerFilterServersBySortedMatch(SwimmingLaneConfig swimmingLaneConfig, List<Server> servers) {

        List<SwimmingLane> swimmingLanes = GovernanceConfigHelper.getOrderedSwimmingLanes(swimmingLaneConfig);

        for (SwimmingLane swimmingLane : swimmingLanes) {
            if (swimmingLane.hasRules()) { // 流量入口处仅匹配有规则的
                boolean filtered = innerFilterServersBySpecified(swimmingLane, swimmingLaneConfig, servers);
                if (filtered) {
                    return true;
                }
            }
        }

        return false;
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

    private SwimmingLane getFallbackSwimmingLane(SwimmingLane swimmingLane, SwimmingLaneConfig swimmingLaneConfig) {
        String fallbackTag = swimmingLane.getFallbackTag();
        if (StringUtils.hasText(fallbackTag)) {
            return swimmingLaneConfig.getSwimmingLaneByTag(fallbackTag);
        }
        return null;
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

    // 先匹配后fallback
    private SwimmingLane chooseSwimmingLaneByMatchWithFallback(SwimmingLane swimmingLane,
        SwimmingLaneConfig swimmingLaneConfig) {
        if (swimmingLane == null) {
            return null;
        }

        if (swimmingLane.match(requestContextProvider)) {
            return swimmingLane;
        }

        // 配置fallback
        SwimmingLane fallbackSwimmingLane = getFallbackSwimmingLane(swimmingLane, swimmingLaneConfig);
        return chooseSwimmingLaneByMatchWithFallback(fallbackSwimmingLane, swimmingLaneConfig);
    }

    private List<Server> filterServersByTag(List<Server> servers, String tag) {
        return servers.stream().filter(s -> {
            String remoteTag = s.getMetadata().get(MetadataKey.TAG);
            if (RouteConstant.TAG_BASE.equals(tag)) { // 基线特殊处理
                return !StringUtils.hasText(remoteTag);
            } else {
                return Objects.equals(remoteTag, tag);
            }
        }).collect(Collectors.toList());
    }
}
