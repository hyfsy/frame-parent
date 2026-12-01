

package io.github.hyfsy.frame.core;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.exception.ApiExceptionControllerAdvice;
import io.github.hyfsy.frame.core.exception.webflux.WebFluxApiExceptionHandlerAspect;
import io.github.hyfsy.frame.core.exception.webmvc.TracedApiExceptionControllerAdvice;
import io.github.hyfsy.frame.core.properties.FrameApiV4Properties;
import io.github.hyfsy.frame.core.web.feign.FeignQueryProperties;
import io.github.hyfsy.frame.core.web.feign.RequestParamBodyAnnotatedParameterProcessor;
import io.github.hyfsy.frame.core.web.feign.RequestParamBodyFeignClientsConfiguration;
import io.github.hyfsy.frame.core.web.webflux.WebFluxRequestParamBodyMethodArgumentSupportConfigurer;
import io.github.hyfsy.frame.core.web.webmvc.WebMvcRequestParamBodyMethodArgumentSupportConfigurer;
import org.springframework.boot.autoconfigure.condition.*;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.AnnotatedParameterProcessor;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.annotation.PathVariableParameterProcessor;
import org.springframework.cloud.openfeign.annotation.QueryMapParameterProcessor;
import org.springframework.cloud.openfeign.annotation.RequestHeaderParameterProcessor;
import org.springframework.cloud.openfeign.annotation.RequestParamParameterProcessor;
import org.springframework.cloud.openfeign.support.SpringMvcContract;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.hyfsy.frame.core.exception.ApiExceptionHandlerAspect;

import feign.Feign;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
@Configuration
@ConditionalOnWebApplication
@ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "api.v4.enabled", matchIfMissing = true)
@EnableConfigurationProperties(FrameApiV4Properties.class)
public class FrameApiAutoConfiguration {

    @Configuration
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public static class WebMvcFrameApiAutoConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public TracedApiExceptionControllerAdvice tracedApiExceptionControllerAdvice() {
            return new TracedApiExceptionControllerAdvice();
        }

        @ConditionalOnClass(name = "org.aspectj.lang.annotation.Aspect")
        @Bean
        @ConditionalOnMissingBean
        public ApiExceptionHandlerAspect apiExceptionHandlerAspect() {
            return new ApiExceptionHandlerAspect();
        }

        @Bean
        @ConditionalOnMissingBean
        public WebMvcRequestParamBodyMethodArgumentSupportConfigurer
            webMvcRequestParamBodyMethodArgumentSupportConfigurer() {
            return new WebMvcRequestParamBodyMethodArgumentSupportConfigurer();
        }
    }

    @Configuration
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.REACTIVE)
    public static class WebFluxFrameApiAutoConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public ApiExceptionControllerAdvice apiExceptionControllerAdvice() {
            return new ApiExceptionControllerAdvice();
        }

        @ConditionalOnClass(name = "org.aspectj.lang.annotation.Aspect")
        @Bean
        @ConditionalOnMissingBean
        public WebFluxApiExceptionHandlerAspect webFluxApiExceptionHandlerAspect() {
            return new WebFluxApiExceptionHandlerAspect();
        }

        @Bean
        @ConditionalOnMissingBean
        public WebFluxRequestParamBodyMethodArgumentSupportConfigurer
            webFluxRequestParamBodyMethodArgumentSupportConfigurer() {
            return new WebFluxRequestParamBodyMethodArgumentSupportConfigurer();
        }

    }

    @Configuration
    @ConditionalOnWebApplication
    @ConditionalOnClass({Feign.class, AnnotatedParameterProcessor.class})
    @EnableConfigurationProperties(FeignQueryProperties.class)
    @EnableFeignClients(defaultConfiguration = RequestParamBodyFeignClientsConfiguration.class)
    public static class FeignRequestParamBodyConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public RequestParamBodyAnnotatedParameterProcessor requestParamBodyAnnotatedParameterProcessor() {
            return new RequestParamBodyAnnotatedParameterProcessor();
        }

        /**
         * 低版本openfeign使用
         *
         * @see SpringMvcContract#getDefaultAnnotatedArgumentsProcessors
         * @deprecated 非api能力，需要放到其他业务模块内
         */
        @Deprecated
        @Configuration
        @ConditionalOnMissingClass("org.springframework.cloud.openfeign.annotation.RequestPartParameterProcessor")
        public static class LowOpenFeignVersionFeignRequestParamBodyAutoConfiguration {

            @Bean
            public PathVariableParameterProcessor pathVariableParameterProcessor() {
                return new PathVariableParameterProcessor();
            }

            @Bean
            public RequestParamParameterProcessor requestParamParameterProcessor() {
                return new RequestParamParameterProcessor();
            }

            @Bean
            public RequestHeaderParameterProcessor requestHeaderParameterProcessor() {
                return new RequestHeaderParameterProcessor();
            }

            @Bean
            public QueryMapParameterProcessor queryMapParameterProcessor() {
                return new QueryMapParameterProcessor();
            }
        }
    }
}
