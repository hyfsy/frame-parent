
package io.github.hyfsy.frame.core.route.governance;

import java.util.Map;

/**
 * TODO 懒加载，仅用到时才加载指定服务名的服务配置
 * <p>
 * 不能直接操作该对象，有并发安全问题
 */
public class GovernanceConfig {

    // serviceName -> config
    private Map<String, ServiceGovernanceConfig> serviceGovernanceConfigs;

    public Map<String, ServiceGovernanceConfig> getServiceGovernanceConfigs() {
        return serviceGovernanceConfigs;
    }

    public void setServiceGovernanceConfigs(Map<String, ServiceGovernanceConfig> serviceGovernanceConfigs) {
        this.serviceGovernanceConfigs = serviceGovernanceConfigs;
    }
}
