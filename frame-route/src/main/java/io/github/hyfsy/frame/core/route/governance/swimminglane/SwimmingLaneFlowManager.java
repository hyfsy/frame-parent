
package io.github.hyfsy.frame.core.route.governance.swimminglane;

import java.util.List;

import org.springframework.util.CollectionUtils;

import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfig;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;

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
public class SwimmingLaneFlowManager {

    private final GovernanceConfigRepository governanceConfigRepository;
    private final SwimmingLaneFilter.FilterChain chain;

    public SwimmingLaneFlowManager(GovernanceConfigRepository governanceConfigRepository,
        List<SwimmingLaneFilter> filters) {
        this.governanceConfigRepository = governanceConfigRepository;
        this.chain = new SwimmingLaneFilter.FilterChainManager(filters);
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

        return chain.doFilter(serviceName, swimmingLaneConfig, servers);
    }

    private SwimmingLaneConfig getSwimmingLaneConfig(String serviceName) {
        GovernanceConfig governanceConfig = governanceConfigRepository.getGovernanceConfig();
        return GovernanceConfigHelper.getSwimmingLaneConfig(governanceConfig, serviceName);
    }
}
