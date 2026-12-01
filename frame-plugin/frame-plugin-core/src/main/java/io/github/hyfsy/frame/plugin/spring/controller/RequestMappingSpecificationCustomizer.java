
package io.github.hyfsy.frame.plugin.spring.controller;

import io.github.hyfsy.frame.plugin.spring.PluginSpecificationCustomizer;
import io.github.hyfsy.frame.plugin.spring.PluginSpecification;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

public class RequestMappingSpecificationCustomizer implements PluginSpecificationCustomizer {
    @Override
    public void customize(PluginSpecification specification) {
        specification.addConfiguration(RequestMappingHandlerMapping.class);
        specification.addConfiguration(RequestMappingRefresher.class);
    }
}
