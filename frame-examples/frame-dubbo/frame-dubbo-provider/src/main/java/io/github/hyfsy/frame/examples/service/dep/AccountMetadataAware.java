
package io.github.hyfsy.frame.examples.service.dep;

import java.util.Map;

import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.discovery.metadata.DiscoveryMetadataAware;

public class AccountMetadataAware implements DiscoveryMetadataAware {

    public static final String CONSUMER_GROUP_PREFIX = "message.consumerGroupPrefix";

    @Override
    public void setMetadataMap(Map<String, String> metadata) {

        // 依赖情况，注意添加顺序
        String account = metadata.get(AccountRouteConstant.METADATA_KEY_ACCOUNT);
        if (!StringUtils.hasText(account)) {
            return;
        }

        String uniqueAccount = account.split(",")[0];
        // 兼容旧版本
        metadata.computeIfAbsent(RouteConstant.TAG, k -> uniqueAccount);

        if (ClassUtils.isPresent("org.apache.rocketmq.spring.core.RocketMQTemplate", getClass().getClassLoader())) {
            metadata.computeIfAbsent(CONSUMER_GROUP_PREFIX, k -> uniqueAccount);
        }
    }
}
