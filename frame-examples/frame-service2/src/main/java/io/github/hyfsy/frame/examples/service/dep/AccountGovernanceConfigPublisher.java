
package io.github.hyfsy.frame.examples.service.dep;

import java.util.Set;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLane;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfig;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;

/**
 * 初始化基线配置、本地tag配置、本地account配置
 */
public class AccountGovernanceConfigPublisher implements InitializingBean {

    @SpringApplicationName
    private String                     appName;
    @Autowired
    private ServiceMetadata            serviceMetadata;
    @Autowired
    private GovernanceConfigRepository governanceConfigRepository;

    @Override
    public void afterPropertiesSet() throws Exception {
        initDefaultAccountConfig();
    }

    public static final int DEFAULT_RETRY_COUNT = 10;

    // 系统还没启动，此时可直接操作config对象
    public void initDefaultAccountConfig() throws InterruptedException {

        int retryCount = DEFAULT_RETRY_COUNT - 1;

        while (retryCount > 0) {
            // exponential fallback
            Thread.sleep((DEFAULT_RETRY_COUNT - retryCount) * 1000L);
            retryCount--;

            boolean changed = false;
            GovernanceConfig governanceConfig = governanceConfigRepository.getGovernanceConfig();
            if (governanceConfig == null) {
                governanceConfig = new GovernanceConfig();
                changed = true;
            }

            // 基线路由
            SwimmingLane baseSwimmingLane =
                GovernanceConfigHelper.getSwimmingLane(governanceConfig, appName, RouteConstant.TAG_BASE);
            if (baseSwimmingLane == null) {
                GovernanceConfigHelper.addSwimmingLane(governanceConfig, appName, createBaseSwimmingLane());
                changed = true;
            }

            // 本地tag路由
            String localTag = serviceMetadata.getMetadata(RouteConstant.TAG);
            if (StringUtils.hasText(localTag)) {
                SwimmingLane swimmingLane = GovernanceConfigHelper.getSwimmingLane(governanceConfig, appName, localTag);
                if (swimmingLane == null) {
                    GovernanceConfigHelper.addSwimmingLane(governanceConfig, appName, createSwimmingLane(localTag));
                    changed = true;
                }
            }

            // 本地account路由
            String accounts = serviceMetadata.getMetadata(AccountRouteConstant.METADATA_KEY_ACCOUNT);
            if (StringUtils.hasText(accounts)) {
                Set<String> accountSet = StringUtils.commaDelimitedListToSet(accounts);
                if (!StringUtils.hasText(localTag)) {
                    localTag = accountSet.iterator().next();
                    SwimmingLane swimmingLane =
                        GovernanceConfigHelper.getSwimmingLane(governanceConfig, appName, localTag);
                    if (swimmingLane == null) {
                        GovernanceConfigHelper.addSwimmingLane(governanceConfig, appName, createSwimmingLane(localTag));
                    }
                }
                for (String account : accountSet) {
                    if (account.equals(localTag)) {
                        continue; // 本地tag忽略
                    }
                    SwimmingLane swimmingLane =
                        GovernanceConfigHelper.getSwimmingLane(governanceConfig, appName, account);
                    if (swimmingLane == null) {
                        swimmingLane = createSwimmingLane(account);
                        GovernanceConfigHelper.addSwimmingLane(governanceConfig, appName, swimmingLane);
                        changed = true;
                    }
                    String fallbackTag = swimmingLane.getFallbackTag();
                    if (!localTag.equals(fallbackTag)) {
                        swimmingLane.setFallbackTag(localTag);
                        changed = true;
                    }
                }

                // 处理递归关系
                // scenario:
                // - config account [a,b], tag a and fallback b to a
                // - stop app
                // - config account [b,a], tag b and fallback a to b
                // - b -> a -> b, recursive
                SwimmingLane localTagSwimmingLane =
                    GovernanceConfigHelper.getSwimmingLane(governanceConfig, appName, localTag);
                if (accountSet.contains(localTagSwimmingLane.getFallbackTag())) {
                    localTagSwimmingLane.setFallbackTag(null);
                    changed = true;
                }
            }

            if (!changed) {
                // not changed
                break;
            }

            // cas
            if (governanceConfigRepository.saveGovernanceConfig(governanceConfig)) {
                break;
            }
        }
    }

    public SwimmingLane createBaseSwimmingLane() {
        SwimmingLane swimmingLane = new SwimmingLane();
        swimmingLane.setTag(RouteConstant.TAG_BASE);
        swimmingLane.setRatio(100);
        return swimmingLane;
    }

    public SwimmingLane createSwimmingLane(String tag) {
        SwimmingLane swimmingLane = new SwimmingLane();
        swimmingLane.setTag(tag);
        return swimmingLane;
    }
}
