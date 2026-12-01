
package io.github.hyfsy.frame.core.route.governance.swimminglane.filter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import org.springframework.util.CollectionUtils;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.discovery.MetadataKey;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLane;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneConfig;

public class RatioSwimmingLaneFilter extends AbstractSwimmingLaneFilter {
    @Override
    public boolean doFilter(String serviceId, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers,
        FilterChain chain) {

        // 过滤出存在的服务的泳道
        Set<String> serverTags = servers.stream().map(s -> s.getMetadata().get(MetadataKey.TAG))
            // 无tag转为基线
            .map(t -> Objects.isNull(t) ? RouteConstant.TAG_BASE : t).collect(Collectors.toSet());

        List<SwimmingLane> swimmingLanes = GovernanceConfigHelper.getSwimmingLanes(swimmingLaneConfig).stream()
            // match匹配
            .map(s -> chooseSwimmingLaneByMatchWithFallback(s, swimmingLaneConfig)).filter(Objects::nonNull)
            // 去重，防止多个fallback一样
            .distinct()
            // 过滤出存在的服务的泳道
            .filter(s -> serverTags.contains(s.getTag()))
            // .filter(s -> s.getRatio() > 0) // 没必要，下面的chooseIdx不会选中为0的
            // 优先级排序，此处没啥用
            .sorted(GovernanceConfigHelper.SWIMMING_LANE_COMPARATOR).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(swimmingLanes)) {
            return chain.doFilter(serviceId, swimmingLaneConfig, servers);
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
            return chain.doFilter(serviceId, swimmingLaneConfig, servers);
        }
        // 配置错误，直接忽略
        if (sum < 0) {
            return chain.doFilter(serviceId, swimmingLaneConfig, servers);
        }
        double random = ThreadLocalRandom.current().nextDouble(0, sum);
        int chooseIdx = Arrays.binarySearch(weights, random);
        if (chooseIdx < 0) {
            chooseIdx = -chooseIdx - 1; // bs特性
        }
        SwimmingLane matchedSwimmingLane = swimmingLanes.get(chooseIdx);

        List<Server> filteredServers = filterServersByTag(servers, matchedSwimmingLane.getTag());
        if (filteredServers.isEmpty()) {
            // 逻辑上来说不可能走到，此处防错
            return chain.doFilter(serviceId, swimmingLaneConfig, servers);
        }
        servers.retainAll(filteredServers);
        return true;
    }
}
