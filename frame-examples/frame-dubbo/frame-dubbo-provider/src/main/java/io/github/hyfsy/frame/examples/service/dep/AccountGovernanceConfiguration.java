
package io.github.hyfsy.frame.examples.service.dep;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.route.ServiceMetadata;

@Configuration
@ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".governance.enabled", matchIfMissing = true)
public class AccountGovernanceConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AccountMetadataAware accountMetadataAware() {
        return new AccountMetadataAware();
    }

    // @Bean
    // @ConditionalOnMissingBean
    // public AccountRestConditionMatcher accountRestConditionMatcher() {
    // return new AccountRestConditionMatcher();
    // }

    @Order(0)
    @Bean
    @ConditionalOnMissingBean
    public AccountSwimmingLaneFilter accountSwimmingLaneFilter() {
        return new AccountSwimmingLaneFilter();
    }

    @Bean
    @ConditionalOnMissingBean
    public AccountGovernanceConfigPublisher accountGovernanceConfigPublisher() {
        return new AccountGovernanceConfigPublisher();
    }

    @Configuration
    @ConditionalOnClass(name = "org.apache.rocketmq.spring.core.RocketMQTemplate")
    public static class AccountRMQGovernanceConfiguration {
        @Bean
        @ConditionalOnMissingBean
        public AccountMessageConditionMatcher accountMessageConditionMatcher(ServiceMetadata serviceMetadata) {
            return new AccountMessageConditionMatcher(serviceMetadata);
        }
    }

    // tag在动态路由场景效果不明显，动态路由相当于建了多个泳道
}
