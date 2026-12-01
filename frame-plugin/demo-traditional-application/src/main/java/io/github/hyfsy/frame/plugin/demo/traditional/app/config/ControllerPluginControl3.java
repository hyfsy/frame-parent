package io.github.hyfsy.frame.plugin.demo.traditional.app.config;

import io.github.hyfsy.frame.plugin.PluginControl;
import io.github.hyfsy.frame.plugin.api.spring.ControllerPlugin;
import io.github.hyfsy.frame.plugin.demo.traditional.app.ControllerRegistry;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.List;

public class ControllerPluginControl3 implements PluginControl<ControllerPlugin> {

    private final ControllerRegistry controllerRegistry;

    public ControllerPluginControl3(List<RequestMappingHandlerMapping> requestMappingHandlerMappings) {
        if (CollectionUtils.isEmpty(requestMappingHandlerMappings)) {
            throw new IllegalStateException("requestMappingHandlerMappings is empty");
        }
        RequestMappingHandlerMapping requestMappingHandlerMapping = requestMappingHandlerMappings.get(0);
        this.controllerRegistry = new ControllerRegistry(requestMappingHandlerMapping);
    }

    @Override
    public void enable(ControllerPlugin plugin) {
        List<Class<?>> classes = plugin.controllerClasses();
        if (CollectionUtils.isEmpty(classes)) {
            return;
        }
        for (Class<?> clazz : classes) {
            controllerRegistry.register(BeanUtils.instantiateClass(clazz));
        }
    }

    @Override
    public void disable(ControllerPlugin plugin) {
        List<Class<?>> classes = plugin.controllerClasses();
        if (CollectionUtils.isEmpty(classes)) {
            return;
        }
        for (Class<?> clazz : classes) {
            controllerRegistry.unregister(BeanUtils.instantiateClass(clazz));
        }
    }
}
