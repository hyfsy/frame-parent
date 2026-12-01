
package io.github.hyfsy.frame.plugin.spring.controller;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.handler.AbstractHandlerMethodMapping;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

public class RequestMappingRefresher2 implements ApplicationContextAware, InitializingBean {

    private ApplicationContext context;
    private Map<RequestMappingInfo, HandlerMethod> handlerMethods;
    private Object applicationRegistry;
    private Method registerMethod;
    private Method unregisterMethod;
    private boolean enabled = true;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        try {
            RequestMappingHandlerMapping mapping = context.getBean(RequestMappingHandlerMapping.class);
            this.handlerMethods = new HashMap<>(mapping.getHandlerMethods()); // copy

            Field mappingRegistryField =
                ReflectionUtils.findField(AbstractHandlerMethodMapping.class, "mappingRegistry");
            ReflectionUtils.makeAccessible(mappingRegistryField);
            this.applicationRegistry = ReflectionUtils.getField(mappingRegistryField, mapping);

            Class<?> clazz =
                Class.forName("org.springframework.web.servlet.handler.AbstractHandlerMethodMapping$MappingRegistry");
            this.registerMethod =
                ReflectionUtils.findMethod(clazz, "register", Object.class, Object.class, Method.class);
            ReflectionUtils.makeAccessible(this.registerMethod);
            this.unregisterMethod = ReflectionUtils.findMethod(clazz, "unregister", Object.class);
            ReflectionUtils.makeAccessible(this.unregisterMethod);

        } catch (NoSuchBeanDefinitionException ignored) {
            // not a web system
            enabled = false;
        } catch (Exception e) {
            throw new IllegalStateException("Get RequestMapping method failed", e);
        }
    }

    public Map<Class<?>, List<RequestMappingInfo>> getRequestMappingInfoMap(List<Class<?>> classes) {
        if (!enabled) {
            return Collections.emptyMap();
        }
        if (CollectionUtils.isEmpty(classes)) {
            return Collections.emptyMap();
        }

        Map<Class<?>, List<RequestMappingInfo>> requestMappingInfoMap = new HashMap<>();
        for (Class<?> clazz : classes) {
            for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMethods.entrySet()) {
                if (!match(entry.getValue(), clazz)) {
                    continue;
                }
                requestMappingInfoMap.putIfAbsent(clazz, new ArrayList<>());
                requestMappingInfoMap.get(clazz).add(entry.getKey());
            }
        }
        return requestMappingInfoMap;
    }

    public void register(List<Class<?>> classes) {
        if (!enabled) {
            return;
        }
        if (CollectionUtils.isEmpty(classes)) {
            return;
        }
        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMethods.entrySet()) {
            RequestMappingInfo requestMappingInfo = entry.getKey();
            HandlerMethod handlerMethod = entry.getValue();

            if (entry.getValue().getBean() instanceof String) {
                handlerMethod = new HandlerMethod(context.getBean((String)entry.getValue().getBean()),
                    entry.getValue().getMethod());
            }

            if (!match(handlerMethod, classes)) {
                continue;
            }

            try {
                ReflectionUtils.invokeMethod(registerMethod, applicationRegistry, requestMappingInfo,
                    handlerMethod.getBean(), handlerMethod.getMethod());
            } catch (IllegalStateException e) {
                if (!e.getMessage().startsWith("Ambiguous mapping")) {
                    throw e;
                }
            }
        }
    }

    public void unregister(List<Class<?>> classes) {
        if (!enabled) {
            return;
        }
        if (CollectionUtils.isEmpty(classes)) {
            return;
        }

        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMethods.entrySet()) {
            RequestMappingInfo requestMappingInfo = entry.getKey();
            HandlerMethod handlerMethod = entry.getValue();

            if (entry.getValue().getBean() instanceof String) {
                handlerMethod = new HandlerMethod(context.getBean((String)entry.getValue().getBean()),
                    entry.getValue().getMethod());
            }

            if (!match(handlerMethod, classes)) {
                continue;
            }
            ReflectionUtils.invokeMethod(unregisterMethod, applicationRegistry, requestMappingInfo);
        }
    }

    private boolean match(HandlerMethod handlerMethod, List<Class<?>> classes) {
        for (Class<?> clazz : classes) {
            boolean match = match(handlerMethod, clazz);
            if (match) {
                return true;
            }
        }
        return false;
    }

    private boolean match(HandlerMethod handlerMethod, Class<?> clazz) {
        if (handlerMethod.getBeanType().getName().equals(clazz.getName())) {
            // if (handlerMethod.getBeanType().equals(clazz)) {
            return true;
        }
        return false;
    }
}
