
package io.github.hyfsy.frame.core.route.switcher;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

// @Configuration
// @ConditionalOnClass(name = "io.github.hyfsy.frame.core.route.switcher.GraceSwitcher")
@EnableConfigurationProperties(SwitcherConfigs.class)
public class GraceSwitcherConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public GraceSwitcher graceSwitcher() {
        return new DefaultGraceSwitcher();
    }
}
