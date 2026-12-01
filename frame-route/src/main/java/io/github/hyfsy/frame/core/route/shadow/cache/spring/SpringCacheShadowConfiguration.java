package io.github.hyfsy.frame.core.route.shadow.cache.spring;

import io.github.hyfsy.frame.common.enhance.Enhance;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(CacheManager.class)
public class SpringCacheShadowConfiguration {

    @Bean
    public Enhance CacheManagerEnhance() {
        return CacheManagerEnhancer.getEnhance();
    }
}
