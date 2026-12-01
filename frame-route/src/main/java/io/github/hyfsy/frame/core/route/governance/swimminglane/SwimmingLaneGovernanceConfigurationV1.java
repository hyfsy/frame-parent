package io.github.hyfsy.frame.core.route.governance.swimminglane;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import io.github.hyfsy.frame.core.route.governance.swimminglane.filter.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import java.util.List;

@ConditionalOnProperty(
        value = FrameConstants.PROPERTY_PREFIX + ".route.swimming-lane.version",
        matchIfMissing = true,
        havingValue = "1"
)
public class SwimmingLaneGovernanceConfigurationV1 {

    @Bean
    @ConditionalOnMissingBean
    public SwimmingLaneFlowManager swimmingLaneFlowManager(GovernanceConfigRepository governanceConfigRepository,
                                                           @Autowired(required = false) List<SwimmingLaneFilter> filtersProvider) {
        return new SwimmingLaneFlowManager(governanceConfigRepository, filtersProvider);
    }

    @Order(1000)
    @Bean
    @ConditionalOnMissingBean
    public SwimmingLaneServerPredicate swimmingLaneServerPredicate(SwimmingLaneFlowManager swimmingLaneFlowManager) {
        return new SwimmingLaneServerPredicate(swimmingLaneFlowManager);
    }

    // 每个过滤器的逻辑都有点冲突
    @Configuration
    public static class SwimmingLaneFilterConfiguration {

        @Order(Ordered.HIGHEST_PRECEDENCE + 1000)
        @Bean
        @ConditionalOnMissingBean
        public StrictModeSwimmingLaneFilter strictModeSwimmingLaneFilter() {
            return new StrictModeSwimmingLaneFilter();
        }

        @Order(500)
        @Bean
        @ConditionalOnMissingBean
        public DynamicTagSwimmingLaneFilter dynamicTagSwimmingLaneFilter() {
            return new DynamicTagSwimmingLaneFilter();
        }

        @Order(1000)
        @Bean
        @ConditionalOnMissingBean
        public TagSwimmingLaneFilter tagSwimmingLaneFilter() {
            return new TagSwimmingLaneFilter();
        }

        @Order(Ordered.LOWEST_PRECEDENCE - 2000)
        @Bean
        @ConditionalOnMissingBean
        public RatioSwimmingLaneFilter ratioSwimmingLaneFilter() {
            return new RatioSwimmingLaneFilter();
        }

        @Order(Ordered.LOWEST_PRECEDENCE - 1000)
        @Bean
        @ConditionalOnMissingBean
        public BaselineSwimmingLaneFilter baselineSwimmingLaneFilter() {
            return new BaselineSwimmingLaneFilter();
        }

    }
}
