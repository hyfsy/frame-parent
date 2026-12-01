package io.github.hyfsy.frame.core.route.shadow.baffle.webflux;

import io.github.hyfsy.frame.common.enhance.Enhance;
import io.github.hyfsy.frame.common.enhance.EnhanceClass;
import io.github.hyfsy.frame.common.enhance.EnhanceMethod;

public class WebClientEnhancer {

    public static Enhance getEnhance(WebClientEnhanceBehavior webClientEnhanceBehavior) {
        return new Enhance().addEnhanceClass(new EnhanceClass("org.springframework.web.reactive.function.client.DefaultWebClient")
                .addEnhanceMethod(EnhanceMethod.CONSTRUCTOR, webClientEnhanceBehavior)
        );
    }
}
