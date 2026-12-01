

package io.github.hyfsy.frame.core;

import io.github.hyfsy.frame.core.util.ApplicationContextUtil;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 框架自动配置
 *
 * @since 1.0.0
 * @author hyf
 */
@Configuration
public class FrameAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ApplicationContextUtil applicationContextUtil() {
        return new ApplicationContextUtil();
    }
}
