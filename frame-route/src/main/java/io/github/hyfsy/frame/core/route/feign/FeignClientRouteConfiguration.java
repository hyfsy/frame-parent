
package io.github.hyfsy.frame.core.route.feign;

import feign.Feign;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(Feign.class)
@EnableFeignClients(defaultConfiguration = FeignClientDecorationConfiguration.class)
public class FeignClientRouteConfiguration {}
