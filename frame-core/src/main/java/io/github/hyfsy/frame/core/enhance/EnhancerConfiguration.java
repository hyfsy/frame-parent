
package io.github.hyfsy.frame.core.enhance;

import io.github.hyfsy.frame.common.enhance.Enhance;
import io.github.hyfsy.frame.common.enhance.EnhanceClass;
import io.github.hyfsy.frame.common.enhance.EnhanceListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConditionalOnClass(name = "org.aspectj.lang.annotation.Aspect")
public class EnhancerConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public SpringEnhancer springEnhancer(@Autowired(required = false) List<Enhance> enhances,
                                         @Autowired(required = false) List<EnhanceClass> enhanceClasses,
                                         @Autowired(required = false) List<EnhanceListener> enhanceListeners) {
        return new SpringEnhancer(enhances, enhanceClasses, enhanceListeners);
    }
}
