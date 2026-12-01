package io.github.hyfsy.frame.core.route.shadow.cache.spring;

import io.github.hyfsy.frame.common.enhance.Enhance;
import io.github.hyfsy.frame.common.enhance.EnhanceBehavior;
import io.github.hyfsy.frame.common.enhance.EnhanceClass;
import io.github.hyfsy.frame.common.enhance.Invocation;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

public class CacheManagerEnhancer {

    public static Enhance getEnhance() {
        return new Enhance().addEnhanceClass(new EnhanceClass(CacheManager.class)
                .addEnhanceMethod("getCache", new EnhanceBehavior() {
                    @Override
                    public Object invoke(Invocation invocation) throws Throwable {
                        Cache cache = (Cache) invocation.invoke();
                        return new ShadowCache(cache);
                    }
                }, String.class)
        );
    }

}
