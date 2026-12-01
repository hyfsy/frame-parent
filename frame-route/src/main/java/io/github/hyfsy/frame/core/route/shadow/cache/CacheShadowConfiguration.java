package io.github.hyfsy.frame.core.route.shadow.cache;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.RedisCacheShadowConfiguration;
import io.github.hyfsy.frame.core.route.shadow.cache.spring.SpringCacheShadowConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({SpringCacheShadowConfiguration.class, RedisCacheShadowConfiguration.class})
public class CacheShadowConfiguration {
}
