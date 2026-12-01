

package io.github.hyfsy.frame.api.docs.config;

import static org.springdoc.core.Constants.SPRINGDOC_USE_MANAGEMENT_PORT;
import static org.springframework.util.AntPathMatcher.DEFAULT_PATH_SEPARATOR;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.hyfsy.frame.api.docs.constant.OpenApiConstant;
import io.github.hyfsy.frame.api.docs.knife4j.Knife4jWebFluxConfigurer;
import io.github.hyfsy.frame.api.docs.swagger.*;
import org.springdoc.core.*;
import org.springdoc.core.customizers.SpringDocCustomizers;
import org.springdoc.webflux.api.MultipleOpenApiWebFluxResource;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.Ordered;
import org.springframework.web.reactive.HandlerMapping;
import org.springframework.web.reactive.config.WebFluxConfigurer;
import org.springframework.web.reactive.handler.SimpleUrlHandlerMapping;

/**
 * 仅支持网关作聚合
 * <p>
 * TODO not support actuator endpoint
 * <p>
 * TODO 动态感知服务变化变更
 *
 * @author hyf
 * @since 1.0.0
 */
@Configuration
@ConditionalOnProperty(name = "springdoc.api-docs.enabled", matchIfMissing = true)
@ConditionalOnClass(value = {GlobalFilter.class, MultipleOpenApiWebFluxResource.class})
@AutoConfigureBefore(value = {SpringDocConfiguration.class, SpringDocGroupedOpenApiConfiguration.class})
public class SpringDocAggregateConfiguration {

    @Configuration
    public static class SpringDocGatewayConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public ServiceNameListProvider serviceNameListProvider() {
            return new DefaultServiceNameListProvider();
        }

        @Bean
        @ConditionalOnMissingBean
        public RouteLocator serviceApiDocsRouteLocator(RouteLocatorBuilder builder,
                                                       ServiceNameListProvider serviceNameListProvider,
                                                       @Value(Constants.API_DOCS_URL) String url) {

            RouteLocatorBuilder.Builder routes = builder.routes();

            List<String> serviceNameList = serviceNameListProvider.getWithoutSelf();
            for (String serviceName : serviceNameList) {
                routes.route(url + "-" + serviceName, p -> p
                        .path(url + DEFAULT_PATH_SEPARATOR + serviceName)
                        .uri(OpenApiConstant.SUPPORT_SCHEME + "://" + serviceName + url));
            }

            return new OrderedRouteLocator(routes.build(), Ordered.HIGHEST_PRECEDENCE + 1000);
        }

        @Bean
        @ConditionalOnMissingBean
        public ApiDocsStripSuffixRouteFilter serviceApiDocsStripSuffixRouteFilter() {
            return new ApiDocsStripSuffixRouteFilter();
        }

        /**
         * 因为 common 配置路由映射 /**，导致静态资源也全部路由到common，gateway内部的资源无法加载到，此处进行兼容
         */
        @Bean
        @ConditionalOnMissingBean
        public SimpleUrlHandlerMapping swaggerUiHandlerMapping(
            @Autowired(required = false) @Qualifier("resourceHandlerMapping") HandlerMapping handlerMapping) {
            SimpleUrlHandlerMapping swaggerUiHandlerMapping = new SimpleUrlHandlerMapping();

            if (handlerMapping instanceof SimpleUrlHandlerMapping) {
                SimpleUrlHandlerMapping resourceHandlerMapping = (SimpleUrlHandlerMapping) handlerMapping;
                Map<String, ?> resourceUrlMap = resourceHandlerMapping.getUrlMap();

                List<String> patterns = Arrays.asList(
                        OpenApiConstant.WEBJARS_VISIT_PREFIX,
                        OpenApiConstant.KNIFE4J_VISIT_PREFIX);

                Map<String, Object> uiUrlMap = new LinkedHashMap<>();
                for (String pattern : patterns) {
                    if (resourceUrlMap.containsKey(pattern)) {
                        Object handler = resourceUrlMap.get(pattern);
                        uiUrlMap.put(pattern, handler);
                    }
                }
                swaggerUiHandlerMapping.setUrlMap(uiUrlMap);
            }

            swaggerUiHandlerMapping.setOrder(0); // before RoutePredicateHandlerMapping
            return swaggerUiHandlerMapping;
        }
    }

    @Configuration
    public static class SpringDocApiExportConfiguration {

        // placeholder to trigger MultipleOpenApiSupportConfiguration and override default group settings
        @Bean
        @ConditionalOnMissingBean
        public GroupedOpenApi groupedOpenApi() {
            return GroupedOpenApi.builder()
                    .group(OpenApiConstant.DEFAULT_GROUP)
                    .pathsToMatch(OpenApiConstant.API_DOCS_MATCH_PATH)
                    .build();
        }

        @Bean("groupedOpenApiRegister")
        public GroupedOpenApiRegister groupedOpenApiRegister(ServiceNameListProvider serviceNameListProvider) {
            return new GroupedOpenApiRegister(serviceNameListProvider);
        }

        @Bean
        @ConditionalOnMissingBean
        public SpringDocsOverrideController springDocsOverrideController() {
            return new SpringDocsOverrideController();
        }

        @DependsOn("groupedOpenApiRegister")
        @Bean
        // @ConditionalOnMissingBean
        @ConditionalOnProperty(name = SPRINGDOC_USE_MANAGEMENT_PORT, havingValue = "false", matchIfMissing = true)
        public MultipleOpenApiWebFluxResource multipleOpenApiResource(List<GroupedOpenApi> groupedOpenApis,
                                                                      ObjectFactory<OpenAPIService> defaultOpenAPIBuilder, AbstractRequestService requestBuilder,
                                                                      GenericResponseService responseBuilder, OperationService operationParser,
                                                                      SpringDocConfigProperties springDocConfigProperties,
                                                                      SpringDocProviders springDocProviders, SpringDocCustomizers springDocCustomizers) {
            return new SpringDocsOverrideController.MultipleOpenApiWebFluxResourceExt(groupedOpenApis,
                    defaultOpenAPIBuilder, requestBuilder,
                    responseBuilder, operationParser,
                    springDocConfigProperties,
                    springDocProviders, springDocCustomizers);
        }
    }

    @Configuration
    @ConditionalOnProperty(name = {"springdoc.api-docs.enabled", "springdoc.knife4j-ui.enabled"}, matchIfMissing = true)
    @ConditionalOnClass(value = WebFluxConfigurer.class)
    @EnableConfigurationProperties(SpringDocExtensionConfigProperties.class)
    public static class SpringDocKnife4jConfiguration {

        @Bean
        public Knife4jWebFluxConfigurer knife4jWebFluxConfigurer() {
            return new Knife4jWebFluxConfigurer();
        }
    }
}
