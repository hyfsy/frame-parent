
package io.github.hyfsy.frame.core.web;

import io.github.hyfsy.frame.api.RequestParamBody;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import com.fasterxml.jackson.core.JsonParser;

// @Configuration
// @ConditionalOnClass(value = {ObjectMapper.class, Jackson2ObjectMapperBuilder.class})
// public static class JacksonFrameAutoConfiguration {
// @Bean
// @ConditionalOnMissingBean
// public JacksonParserAllowUnquotedControlCharsFeatureEnabler
// jacksonParserAllowUnquotedControlCharsFeatureEnabler() {
// return new JacksonParserAllowUnquotedControlCharsFeatureEnabler();
// }
// }

// /test?a=a%09%20a

/**
 * 影响范围太大，且有安全问题，暂不支持使用
 * <p>
 * 或添加配置：spring.jackson.parser.allow-unquoted-control-chars=true
 * <p>
 * 通过 {@link RequestParamBody#escape)}处理
 */
@Deprecated
class JacksonParserAllowUnquotedControlCharsFeatureEnabler implements Jackson2ObjectMapperBuilderCustomizer {
    @Override
    public void customize(Jackson2ObjectMapperBuilder builder) {
        // RequestParamBodyUtils遇到的问题
        // jackson解析value时，value存在非法的控制字符，此处支持解析
        // 可覆盖该类不支持，写这个类主要方便不用配置
        builder.featuresToEnable(JsonParser.Feature.ALLOW_UNQUOTED_CONTROL_CHARS, true);
    }
}
