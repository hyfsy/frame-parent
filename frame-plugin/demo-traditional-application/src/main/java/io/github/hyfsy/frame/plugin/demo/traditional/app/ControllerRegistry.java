package io.github.hyfsy.frame.plugin.demo.traditional.app;

import io.github.hyfsy.frame.common.reflect.Reflect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.MethodIntrospector;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 控制器注册工具类
 * 提供运行时动态注册和取消注册控制器到 Spring RequestMapping 的功能
 */
public class ControllerRegistry {

    private static final Logger log = LoggerFactory.getLogger(ControllerRegistry.class);

    private final RequestMappingHandlerMapping handlerMapping;
    private final Map<String, RegisteredControllerInfo> registeredControllers = new ConcurrentHashMap<>();

    /**
     * 构造函数
     *
     * @param handlerMapping Spring 的 RequestMappingHandlerMapping
     */
    public ControllerRegistry(RequestMappingHandlerMapping handlerMapping) {
        this.handlerMapping = handlerMapping;
    }

    /**
     * 注册控制器
     *
     * @param controller 控制器对象
     * @return 注册的控制器信息
     */
    public RegisteredControllerInfo register(Object controller) {
        Class<?> controllerClass = AopUtils.getTargetClass(controller);
        String key = getKey(controller);

        if (registeredControllers.containsKey(key)) {
            log.warn("Controller '{}' is already registered", key);
            return registeredControllers.get(key);
        }

        Map<Method, RequestMappingInfo> methodMappings = MethodIntrospector.selectMethods(controllerClass,
                (MethodIntrospector.MetadataLookup<RequestMappingInfo>) method -> getMappingForMethod(method, controllerClass));
        methodMappings.forEach((method, mapping) -> {
            Method invocableMethod = AopUtils.selectInvocableMethod(method, controllerClass);
            registerHandlerMethod(controller, invocableMethod, mapping);
        });
        RegisteredControllerInfo info = new RegisteredControllerInfo(controllerClass, controller, methodMappings);
        registeredControllers.put(key, info);
        log.info("Controller '{}' registered with {} method(s)", key, methodMappings.size());
        return info;
    }

    private RequestMappingInfo getMappingForMethod(Method method, Class<?> handlerType) {
        return Reflect.on(handlerMapping).call("getMappingForMethod", method, handlerType).get();
    }

    private void registerHandlerMethod(Object handler, Method method, RequestMappingInfo mapping) {
        Reflect.on(handlerMapping).call("registerHandlerMethod", handler, method, mapping);
    }

    /**
     * 取消注册控制器
     *
     * @param controller 控制器对象
     * @return 是否成功取消注册
     */
    public boolean unregister(Object controller) {
        String key = getKey(controller);
        RegisteredControllerInfo info = registeredControllers.get(key);
        if (info == null) {
            return false;
        }

        for (RequestMappingInfo mapping : info.getMethodMappings().values()) {
            handlerMapping.unregisterMapping(mapping);
        }

        registeredControllers.remove(key);
        log.info("Controller '{}' unregistered", key);
        return true;
    }

    /**
     * 批量注册控制器
     *
     * @param controllers 控制器对象数组
     * @return 注册的控制器信息列表
     */
    public List<RegisteredControllerInfo> registerAll(Object... controllers) {
        List<RegisteredControllerInfo> result = new ArrayList<>();
        for (Object controller : controllers) {
            result.add(register(controller));
        }
        return result;
    }

    /**
     * 批量取消注册控制器
     *
     * @param controllers 控制器对象数组
     * @return 成功取消注册的 bean 名称列表
     */
    public List<String> unregisterAll(Object... controllers) {
        List<String> result = new ArrayList<>();
        for (Object controller : controllers) {
            if (unregister(controller.getClass().getName())) {
                result.add(controller.getClass().getName());
            }
        }
        return result;
    }

    /**
     * 检查控制器是否已注册
     *
     * @param controller 控制器对象
     * @return 是否已注册
     */
    public boolean isRegistered(Object controller) {
        return registeredControllers.containsKey(getKey(controller));
    }

    /**
     * 获取已注册控制器的数量
     *
     * @return 数量
     */
    public int size() {
        return registeredControllers.size();
    }

    /**
     * 获取所有已注册的控制器信息
     *
     * @return 已注册的控制器信息列表
     */
    public List<RegisteredControllerInfo> getAllRegistered() {
        return new ArrayList<>(registeredControllers.values());
    }

    private String getKey(Object controller) {
        return AopUtils.getTargetClass(controller).getName();
    }

    /**
     * 已注册的控制器信息
     */
    public static class RegisteredControllerInfo {
        private final Object controller;
        private final Class<?> controllerClass;
        private final Map<Method, RequestMappingInfo> methodMappings;

        public RegisteredControllerInfo(Class<?> controllerClass, Object controller,
                                       Map<Method, RequestMappingInfo> methodMappings) {
            this.controllerClass = controllerClass;
            this.controller = controller;
            this.methodMappings = methodMappings;
        }

        public Object getController() {
            return controller;
        }

        public Class<?> getControllerClass() {
            return controllerClass;
        }

        public Map<Method, RequestMappingInfo> getMethodMappings() {
            return methodMappings;
        }

        public int getMethodCount() {
            return methodMappings.size();
        }

        @Override
        public String toString() {
            return "RegisteredControllerInfo{" +
                    "controller=" + controller +
                    ", controllerClass=" + controllerClass +
                    ", methodMappings=" + methodMappings +
                    '}';
        }
    }

}