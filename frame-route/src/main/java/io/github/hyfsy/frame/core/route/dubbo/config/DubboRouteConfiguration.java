
package io.github.hyfsy.frame.core.route.dubbo.config;

import org.springframework.boot.autoconfigure.condition.AnyNestedCondition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

@Configuration
@Conditional(DubboRouteConfiguration.AnyLevelRouterAvailable.class)
public class DubboRouteConfiguration {

    static class AnyLevelRouterAvailable extends AnyNestedCondition {

        AnyLevelRouterAvailable() {
            super(ConfigurationPhase.REGISTER_BEAN);
        }

        @ConditionalOnClass(name = "org.apache.dubbo.rpc.cluster.RouterFactory")
        static class LowLevelRouterAvailable {

        }

        @ConditionalOnClass(name = "org.apache.dubbo.rpc.cluster.router.state.StateRouterFactory")
        static class HighLevelRouterAvailable {

        }

    }
}
