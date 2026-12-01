
package io.github.hyfsy.frame.core.route.dubbo.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ConditionalOnClass(name = "org.apache.dubbo.rpc.Invoker")
@Import({DubboServiceConfiguration.class, DubboTransmissionConfiguration.class,
        DubboContextConfiguration.class, DubboRouteConfiguration.class})
public class DubboConfiguration {

}
