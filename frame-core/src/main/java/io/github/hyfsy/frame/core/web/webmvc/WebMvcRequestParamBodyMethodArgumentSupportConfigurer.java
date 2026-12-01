
package io.github.hyfsy.frame.core.web.webmvc;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

public class WebMvcRequestParamBodyMethodArgumentSupportConfigurer implements WebMvcConfigurer {

    @Autowired
    private List<HttpMessageConverter<?>> httpMessageConverters;

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new WebMvcRequestParamBodyMethodProcessor(httpMessageConverters));
    }
}
