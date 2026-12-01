

package io.github.hyfsy.frame.api.docs.knife4j;

import static org.springdoc.core.Constants.CLASSPATH_RESOURCE_LOCATION;
import static org.springframework.util.AntPathMatcher.DEFAULT_PATH_SEPARATOR;

import io.github.hyfsy.frame.api.docs.constant.OpenApiConstant;
import org.springframework.web.reactive.config.ResourceHandlerRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;

/**
 * @author hyf
 * @since 1.0.0
 */
public class Knife4jWebFluxConfigurer implements WebFluxConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(OpenApiConstant.KNIFE4J_VISIT_PREFIX)
                .addResourceLocations(CLASSPATH_RESOURCE_LOCATION + DEFAULT_PATH_SEPARATOR + OpenApiConstant.KNIFE4J_INDEX_PAGE)
                .resourceChain(false)
                .addResolver(new Knife4jIndexPageResourceResolver());
    }
}
