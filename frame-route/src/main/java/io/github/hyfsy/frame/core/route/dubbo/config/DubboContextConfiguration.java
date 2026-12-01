
package io.github.hyfsy.frame.core.route.dubbo.config;

import io.github.hyfsy.frame.core.route.dubbo.DubboRequestContextLookupStrategy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(name = "org.apache.dubbo.rpc.Invoker")
public class DubboContextConfiguration {

    // context
    @Bean
    @ConditionalOnMissingBean
    public DubboRequestContextLookupStrategy dubboRequestContextLookupStrategy() {
        return new DubboRequestContextLookupStrategy();
    }

}
