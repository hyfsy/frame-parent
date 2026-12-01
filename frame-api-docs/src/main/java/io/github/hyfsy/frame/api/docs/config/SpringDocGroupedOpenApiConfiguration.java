

package io.github.hyfsy.frame.api.docs.config;

import io.github.hyfsy.frame.api.docs.constant.OpenApiConstant;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.hyfsy.frame.common.annotation.SpringApplicationName;

/**
 * 每个子服务暴露
 *
 * @since 1.0.0
 * @author hyf
 */
@Configuration
@ConditionalOnClass(GroupedOpenApi.class)
@ConditionalOnProperty(name = "springdoc.api-docs.enabled", matchIfMissing = true)
public class SpringDocGroupedOpenApiConfiguration {

    @SpringApplicationName
    private String name;

    @Bean
    @ConditionalOnMissingBean
    public GroupedOpenApi groupedOpenApi() {
        return GroupedOpenApi.builder()
                .group(name)
                .pathsToMatch(OpenApiConstant.API_DOCS_MATCH_PATH)
                .build();
    }

}
