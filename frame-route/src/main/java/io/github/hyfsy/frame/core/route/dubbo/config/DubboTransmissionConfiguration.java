
package io.github.hyfsy.frame.core.route.dubbo.config;

import org.springframework.boot.autoconfigure.condition.AnyNestedCondition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

@Configuration
@Conditional(DubboTransmissionConfiguration.AnyLevelFilterAvailable.class)
public class DubboTransmissionConfiguration {

    static class AnyLevelFilterAvailable extends AnyNestedCondition {

        AnyLevelFilterAvailable() {
            super(ConfigurationPhase.REGISTER_BEAN);
        }

        @ConditionalOnClass(name = "org.apache.dubbo.rpc.Filter")
        static class LowLevelFilterAvailable {

        }

        @ConditionalOnClass(name = "org.apache.dubbo.rpc.cluster.filter.ClusterFilter")
        static class HighLevelFilterAvailable {

        }

    }
}
