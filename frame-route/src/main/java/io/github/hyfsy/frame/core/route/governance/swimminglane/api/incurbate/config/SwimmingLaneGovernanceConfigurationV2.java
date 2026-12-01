package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.config;


import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.governance.config.ConfigListener;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;

@ConditionalOnProperty(
        value = FrameConstants.PROPERTY_PREFIX + ".route.swimming-lane.version",
        matchIfMissing = false,
        havingValue = "2"
)
public class SwimmingLaneGovernanceConfigurationV2 {

    @Order(1000)
    @Bean
    @ConditionalOnMissingBean
    public SwimmingLaneGroupServerPredicate swimmingLaneGroupServerPredicate() {
        return new SwimmingLaneGroupServerPredicate();
    }

    @Order(2000)
    @Bean
    @ConditionalOnMissingBean
    public TagRouteServerPredicate tagRouteServerPredicate() {
        return new TagRouteServerPredicate();
    }

    @Bean
    @ConditionalOnMissingBean
    public GovernanceRepository governanceRepository(ConfigListener configListener) {
        return new NacosGovernanceRepository(configListener);
    }

    @Bean
    public NacosAppInfoInitializer nacosAppInfoInitializer() {
        return new NacosAppInfoInitializer();
    }

    public static class NacosAppInfoInitializer implements EnvironmentAware {

        @Override
        public void setEnvironment(Environment environment) {
            Reflect.on(AppInfo.class).set("namespaceId", environment.getProperty(AppInfo.KEY_NAMESPACE_ID,
                    environment.getProperty("spring.cloud.nacos.discovery.namespace", AppInfo.DEFAULT_NAMESPACE_ID)));
        }
    }

}
