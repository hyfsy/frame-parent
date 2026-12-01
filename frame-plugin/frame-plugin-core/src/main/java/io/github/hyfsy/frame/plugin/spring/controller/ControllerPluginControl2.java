
package io.github.hyfsy.frame.plugin.spring.controller;

import io.github.hyfsy.frame.plugin.PluginControl;
import io.github.hyfsy.frame.plugin.api.spring.ControllerPlugin;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;

import java.util.*;
import java.util.stream.Collectors;

public class ControllerPluginControl2 implements PluginControl<ControllerPlugin> {

    public static final String API_KEY = "api";

    private final RequestMappingRefresher2 requestMappingRefresher2;

    public ControllerPluginControl2(RequestMappingRefresher2 requestMappingRefresher2) {
        this.requestMappingRefresher2 = requestMappingRefresher2;
    }

    @Override
    public void install(ControllerPlugin plugin, Map<String, Object> attributes) {
        Map<String, List<String>> urlMap = new HashMap<>();
        Map<Class<?>, List<RequestMappingInfo>> requestMappingInfoMap =
            requestMappingRefresher2.getRequestMappingInfoMap(plugin.controllerClasses());
        requestMappingInfoMap.forEach((k, v) -> {
            List<String> urlList = v.stream().map(this::urlMap).collect(Collectors.toList());
            urlMap.put(k.getName(), urlList);
        });
        attributes.put(API_KEY, urlMap);
    }

    @Override
    public void uninstall(ControllerPlugin plugin, Map<String, Object> attributes) {
        attributes.remove(API_KEY);
    }

    @Override
    public void enable(ControllerPlugin plugin) {
        requestMappingRefresher2.register(plugin.controllerClasses());
    }

    @Override
    public void disable(ControllerPlugin plugin) {
        requestMappingRefresher2.unregister(plugin.controllerClasses());
    }

    private String urlMap(RequestMappingInfo m) {
        String method = RequestMethod.GET.name();
        if (!m.getMethodsCondition().getMethods().isEmpty()) {
            method = m.getMethodsCondition().getMethods().iterator().next().name();
        }
        String url = "/";
        if (!m.getPatternsCondition().getPatterns().isEmpty()) {
            url = m.getPatternsCondition().getPatterns().iterator().next();
        }
        return method + ":" + url;
    }

}
