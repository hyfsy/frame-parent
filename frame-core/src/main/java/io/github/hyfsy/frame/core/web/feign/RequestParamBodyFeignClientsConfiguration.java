
package io.github.hyfsy.frame.core.web.feign;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

public class RequestParamBodyFeignClientsConfiguration {

    @Autowired
    private FeignQueryProperties feignQueryProperties;

    @Bean
    @ConditionalOnMissingBean
    public FilterableQueryMapEncoder filterableQueryMapEncoder() {
        return new FilterableQueryMapEncoder(feignQueryProperties.getBlockList(), null);
    }
}
