
package io.github.hyfsy.frame.plugin.spring.controller;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.util.ClassUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.handler.AbstractHandlerMethodMapping;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

public class RequestMappingRefresher implements ApplicationContextAware, InitializingBean {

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
            this.handlerMethods = context.getBean(RequestMappingHandlerMapping.class).getHandlerMethods();
            Field mappingRegistryField =
                ReflectionUtils.findField(AbstractHandlerMethodMapping.class, "mappingRegistry");
            ReflectionUtils.makeAccessible(mappingRegistryField);
            RequestMappingHandlerMapping parentMapping =
                context.getParent().getBean(RequestMappingHandlerMapping.class);
            this.applicationRegistry = ReflectionUtils.getField(mappingRegistryField, parentMapping);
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
            if (handlerMethod.getBeanType().equals(ClassUtils.getUserClass(context.getBean(clazz)))) {
                return true;
            }
        }
        return false;
    }
}
