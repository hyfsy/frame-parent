

package io.github.hyfsy.frame.api.docs.swagger;

import static org.springdoc.core.Constants.*;

import java.util.List;
import java.util.Locale;

import io.github.hyfsy.frame.api.docs.constant.OpenApiConstant;
import org.springdoc.core.*;
import org.springdoc.core.customizers.SpringDocCustomizers;
import org.springdoc.webflux.api.MultipleOpenApiWebFluxResource;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fasterxml.jackson.core.JsonProcessingException;

import io.swagger.v3.oas.annotations.Operation;
import reactor.core.publisher.Mono;

/**
 * 覆盖原本 springdoc 的路由，通过网关直接打通后端服务
 *
 * @author hyf
 * @since 1.0.0
 */
public class SpringDocsOverrideController {

    @ResponseBody
    @Operation(hidden = true)
    @GetMapping(value = API_DOCS_URL + OpenApiConstant.API_DOCS_DEFAULT_SERVICE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<byte[]> openApiDefault() {
        return Mono.empty();
    }

    public static class MultipleOpenApiWebFluxResourceExt extends MultipleOpenApiWebFluxResource {

        public MultipleOpenApiWebFluxResourceExt(List<GroupedOpenApi> groupedOpenApis, ObjectFactory<OpenAPIService> defaultOpenAPIBuilder, AbstractRequestService requestBuilder, GenericResponseService responseBuilder, OperationService operationParser, SpringDocConfigProperties springDocConfigProperties, SpringDocProviders springDocProviders, SpringDocCustomizers springDocCustomizers) {
            super(groupedOpenApis, defaultOpenAPIBuilder, requestBuilder, responseBuilder, operationParser, springDocConfigProperties, springDocProviders, springDocCustomizers);
        }

        @ResponseBody
        @Operation(hidden = true)
        @GetMapping(value = OpenApiConstant.API_DOCS_EXT + API_DOCS_URL + "/{group}", produces = MediaType.APPLICATION_JSON_VALUE)
        @Override
        public Mono<byte[]> openapiJson(ServerHttpRequest serverHttpRequest, String apiDocsUrl, String group, Locale locale) throws JsonProcessingException {
            return Mono.empty();
        }

        @ResponseBody
        @Operation(hidden = true)
        @GetMapping(value = OpenApiConstant.API_DOCS_EXT + DEFAULT_API_DOCS_URL_YAML + "/{group}", produces = APPLICATION_OPENAPI_YAML)
        @Override
        public Mono<byte[]> openapiYaml(ServerHttpRequest serverHttpRequest, String apiDocsUrl, String group, Locale locale) throws JsonProcessingException {
            return Mono.empty();
        }

    }

}
