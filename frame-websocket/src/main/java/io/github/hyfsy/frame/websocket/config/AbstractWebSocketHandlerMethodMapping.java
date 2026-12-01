
package io.github.hyfsy.frame.websocket.config;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.EmbeddedValueResolverAware;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.lang.Nullable;
import org.springframework.util.ClassUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringValueResolver;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.method.HandlerMethod;

import io.github.hyfsy.frame.websocket.api.annotation.WebSocketController;
import io.github.hyfsy.frame.websocket.api.annotation.WebSocketMapping;

public class AbstractWebSocketHandlerMethodMapping
    implements InitializingBean, ApplicationContextAware, EmbeddedValueResolverAware {

    public static final Logger logger = LoggerFactory.getLogger(AbstractWebSocketHandlerMethodMapping.class);

    /**
     * Bean name prefix for target beans behind scoped proxies. Used to exclude those targets from handler method
     * detection, in favor of the corresponding proxies.
     * <p>
     * We're not checking the autowire-candidate status here, which is how the proxy target filtering problem is being
     * handled at the autowiring level, since autowire-candidate may have been turned to {@code false} for other
     * reasons, while still expecting the bean to be eligible for handler methods.
     * <p>
     * Originally defined in {@link org.springframework.aop.scope.ScopedProxyUtils} but duplicated here to avoid a hard
     * dependency on the spring-aop module.
     */
    private static final String SCOPED_TARGET_NAME_PREFIX = "scopedTarget.";

    private final MappingRegistry mappingRegistry = new MappingRegistry();
    private StringValueResolver embeddedValueResolver;
    private ApplicationContext context;

    public Map<WebSocketMappingInfo, HandlerMethod> getMappings() {
        return mappingRegistry.getMappings();
    }

    public CorsConfiguration getCorsConfiguration(HandlerMethod handlerMethod) {
        return mappingRegistry.getCorsConfiguration(handlerMethod);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        initHandlerMethods();
    }

    private void initHandlerMethods() {
        String[] beanNames = context.getBeanNamesForType(Object.class);

        for (String beanName : beanNames) {
            if (!beanName.startsWith(SCOPED_TARGET_NAME_PREFIX)) {
                Class<?> beanType = null;
                try {
                    beanType = context.getType(beanName);
                } catch (Throwable ex) {
                    // An unresolvable bean type, probably from a lazy bean - let's ignore it.
                    if (logger.isTraceEnabled()) {
                        logger.trace("Could not resolve type for bean '" + beanName + "'", ex);
                    }
                }
                if (beanType != null && isHandler(beanType)) {
                    detectHandlerMethods(beanName);
                }
            }
        }
    }

    private void detectHandlerMethods(final Object handler) {
        Class<?> handlerType = (handler instanceof String ? context.getType((String)handler) : handler.getClass());

        if (handlerType != null) {
            final Class<?> userType = ClassUtils.getUserClass(handlerType);
            Map<Method, WebSocketMappingInfo> methods =
                MethodIntrospector.selectMethods(userType, (MethodIntrospector.MetadataLookup<
                    WebSocketMappingInfo>)method -> getMappingForMethod(method, userType));
            methods.forEach((key, mapping) -> {
                Method invocableMethod = AopUtils.selectInvocableMethod(key, userType);
                registerHandlerMethod(handler, invocableMethod, mapping);
            });
        }
    }

    private String resolveCorsAnnotationValue(String value) {
        if (this.embeddedValueResolver != null) {
            String resolved = this.embeddedValueResolver.resolveStringValue(value);
            return (resolved != null ? resolved : "");
        } else {
            return value;
        }
    }

    private WebSocketMappingInfo getMappingForMethod(Method method, Class<?> handlerType) {
        WebSocketMappingInfo info = createWebSocketMappingInfo(method);
        if (info != null) {
            WebSocketMappingInfo typeInfo = createWebSocketMappingInfo(handlerType);
            if (typeInfo != null) {
                info = typeInfo.combine(info);
            }
        }
        return info;
    }

    private WebSocketMappingInfo createWebSocketMappingInfo(AnnotatedElement element) {
        WebSocketMapping webSocketMapping = AnnotatedElementUtils.findMergedAnnotation(element, WebSocketMapping.class);
        if (webSocketMapping == null) {
            return null;
        }
        WebSocketMappingInfo webSocketMappingInfo = new WebSocketMappingInfo();
        webSocketMappingInfo.name = webSocketMapping.name();
        webSocketMappingInfo.endpoints = resolveEmbeddedValuesInPatterns(webSocketMapping.path());
        return webSocketMappingInfo;
    }

    private String[] resolveEmbeddedValuesInPatterns(String[] patterns) {
        if (this.embeddedValueResolver == null) {
            return patterns;
        } else {
            String[] resolvedPatterns = new String[patterns.length];
            for (int i = 0; i < patterns.length; i++) {
                resolvedPatterns[i] = this.embeddedValueResolver.resolveStringValue(patterns[i]);
            }
            return resolvedPatterns;
        }
    }

    private boolean isHandler(Class<?> beanType) {
        return (AnnotatedElementUtils.hasAnnotation(beanType, WebSocketController.class)
            || AnnotatedElementUtils.hasAnnotation(beanType, WebSocketMapping.class));
    }

    private void registerHandlerMethod(Object handler, Method method, WebSocketMappingInfo mapping) {
        this.mappingRegistry.register(mapping, handler, method);
    }

    @Override
    public void setEmbeddedValueResolver(StringValueResolver resolver) {
        this.embeddedValueResolver = resolver;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }

    class MappingRegistry {

        private final Map<WebSocketMappingInfo, HandlerMethod> mappingLookup = new LinkedHashMap<>();

        private final Map<HandlerMethod, CorsConfiguration> corsLookup = new ConcurrentHashMap<>();

        private final ReentrantReadWriteLock readWriteLock = new ReentrantReadWriteLock();

        /**
         * Return all mappings and handler methods. Not thread-safe.
         *
         * @see #acquireReadLock()
         */
        public Map<WebSocketMappingInfo, HandlerMethod> getMappings() {
            return this.mappingLookup;
        }

        /**
         * Return CORS configuration. Thread-safe for concurrent use.
         */
        public CorsConfiguration getCorsConfiguration(HandlerMethod handlerMethod) {
            HandlerMethod original = handlerMethod.getResolvedFromHandlerMethod();
            return this.corsLookup.get(original != null ? original : handlerMethod);
        }

        /**
         * Acquire the read lock when using getMappings and getMappingsByUrl.
         */
        public void acquireReadLock() {
            this.readWriteLock.readLock().lock();
        }

        /**
         * Release the read lock after using getMappings and getMappingsByUrl.
         */
        public void releaseReadLock() {
            this.readWriteLock.readLock().unlock();
        }

        public void register(WebSocketMappingInfo mapping, Object handler, Method method) {
            this.readWriteLock.writeLock().lock();
            try {
                HandlerMethod handlerMethod = createHandlerMethod(handler, method);
                assertUniqueMethodMapping(handlerMethod, mapping);

                this.mappingLookup.put(mapping, handlerMethod);

                CorsConfiguration corsConfig = initCorsConfiguration(handler, method, mapping);
                if (corsConfig != null) {
                    this.corsLookup.put(handlerMethod, corsConfig);
                }

            } finally {
                this.readWriteLock.writeLock().unlock();
            }
        }

        private void assertUniqueMethodMapping(HandlerMethod newHandlerMethod, WebSocketMappingInfo mapping) {
            HandlerMethod handlerMethod = this.mappingLookup.get(mapping);
            if (handlerMethod != null && !handlerMethod.equals(newHandlerMethod)) {
                throw new IllegalStateException("Ambiguous mapping. Cannot map '" + newHandlerMethod.getBean()
                    + "' method \n" + newHandlerMethod + "\nto " + mapping + ": There is already '"
                    + handlerMethod.getBean() + "' bean method\n" + handlerMethod + " mapped.");
            }
        }

        public void unregister(WebSocketMappingInfo mapping) {
            this.readWriteLock.writeLock().lock();
            try {
                HandlerMethod handlerMethod = this.mappingLookup.remove(mapping);
                if (handlerMethod != null) {
                    this.corsLookup.remove(handlerMethod);
                }
            } finally {
                this.readWriteLock.writeLock().unlock();
            }
        }

        protected HandlerMethod createHandlerMethod(Object handler, Method method) {
            HandlerMethod handlerMethod;
            if (handler instanceof String) {
                String beanName = (String)handler;
                handlerMethod = new HandlerMethod(beanName, context.getAutowireCapableBeanFactory(), method);
            } else {
                handlerMethod = new HandlerMethod(handler, method);
            }
            return handlerMethod;
        }

        protected CorsConfiguration initCorsConfiguration(Object handler, Method method,
            WebSocketMappingInfo mappingInfo) {
            HandlerMethod handlerMethod = createHandlerMethod(handler, method);
            Class<?> beanType = handlerMethod.getBeanType();
            CrossOrigin typeAnnotation = AnnotatedElementUtils.findMergedAnnotation(beanType, CrossOrigin.class);
            CrossOrigin methodAnnotation = AnnotatedElementUtils.findMergedAnnotation(method, CrossOrigin.class);

            if (typeAnnotation == null && methodAnnotation == null) {
                return null;
            }

            CorsConfiguration config = new CorsConfiguration();
            updateCorsConfig(config, typeAnnotation);
            updateCorsConfig(config, methodAnnotation);

            if (CollectionUtils.isEmpty(config.getAllowedMethods())) {
                config.addAllowedMethod(RequestMethod.GET.name());
            }
            return config.applyPermitDefaultValues();
        }

        private void updateCorsConfig(CorsConfiguration config, @Nullable CrossOrigin annotation) {
            if (annotation == null) {
                return;
            }
            for (String origin : annotation.origins()) {
                config.addAllowedOrigin(resolveCorsAnnotationValue(origin));
            }
            for (RequestMethod method : annotation.methods()) {
                config.addAllowedMethod(method.name());
            }
            for (String header : annotation.allowedHeaders()) {
                config.addAllowedHeader(resolveCorsAnnotationValue(header));
            }
            for (String header : annotation.exposedHeaders()) {
                config.addExposedHeader(resolveCorsAnnotationValue(header));
            }

            String allowCredentials = resolveCorsAnnotationValue(annotation.allowCredentials());
            if ("true".equalsIgnoreCase(allowCredentials)) {
                config.setAllowCredentials(true);
            } else if ("false".equalsIgnoreCase(allowCredentials)) {
                config.setAllowCredentials(false);
            } else if (!allowCredentials.isEmpty()) {
                throw new IllegalStateException("@CrossOrigin's allowCredentials value must be \"true\", \"false\", "
                    + "or an empty string (\"\"): current value is [" + allowCredentials + "]");
            }

            if (annotation.maxAge() >= 0 && config.getMaxAge() == null) {
                config.setMaxAge(annotation.maxAge());
            }
        }

    }

    public static class WebSocketMappingInfo {
        @Nullable
        private String name;
        private String[] endpoints;

        public WebSocketMappingInfo combine(WebSocketMappingInfo info) {
            WebSocketMappingInfo webSocketMappingInfo = new WebSocketMappingInfo();
            webSocketMappingInfo.name = combineName(info.name);
            webSocketMappingInfo.endpoints = combineEndpoints(info.endpoints);
            return webSocketMappingInfo;
        }

        private String[] combineEndpoints(String[] endpoints) {
            Set<String> result = new HashSet<>();
            if (this.endpoints.length > 0 && endpoints.length > 0) {
                for (String endpoint : this.endpoints) {
                    for (String other : endpoints) {
                        if (!other.startsWith("/")) {
                            other = "/" + other;
                        }
                        result.add(endpoint + other);
                    }
                }
            } else if (this.endpoints.length > 0) {
                result.addAll(Arrays.asList(this.endpoints));
            } else if (endpoints.length > 0) {
                result.addAll(Arrays.asList(endpoints));
            }
            return result.toArray(new String[0]);
        }

        private String combineName(String name) {
            if (this.name == null) {
                return name;
            } else if (name == null) {
                return this.name;
            }
            return this.name + "#" + name;
        }

        @Nullable
        public String getName() {
            return name;
        }

        public String[] getEndpoints() {
            return endpoints;
        }

        @Override
        public boolean equals(Object obj) {
            return super.equals(obj);
        }
    }

}