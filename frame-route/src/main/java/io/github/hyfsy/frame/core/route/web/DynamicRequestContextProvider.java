
package io.github.hyfsy.frame.core.route.web;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.*;
import java.util.function.BiFunction;

import javax.annotation.PostConstruct;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.RouteContext;
import io.github.hyfsy.frame.core.route.spring.SpringConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.MultiValueMap;

/**
 * 获取当前请求的上下文信息
 */
public class DynamicRequestContextProvider implements RequestContextProvider {

    @Autowired(required = false)
    private List<RequestContextLookupStrategy<?>> requestContextLookupStrategies = new ArrayList<>();
    private Map<Class<?>, RequestContextLookupStrategy<?>> requestContextLookupStrategyMap = new HashMap<>();

    @PostConstruct
    public void init() {
        for (RequestContextLookupStrategy<?> requestContextLookupStrategy : requestContextLookupStrategies) {
            // TODO check
            Type genericInterface = requestContextLookupStrategy.getClass().getGenericInterfaces()[0];
            ParameterizedType parameterizedType = (ParameterizedType)genericInterface;
            Type requestType = parameterizedType.getActualTypeArguments()[0];
            requestContextLookupStrategyMap.put((Class<?>)requestType, requestContextLookupStrategy);
        }
    }

    @Override
    public MultiValueMap<String, String> getHeaders() {
        return executeInRequest(RequestContextLookupStrategy::getHeaders, SpringConstants.EMPTY_MULTI_VALUE_MAP);
    }

    @Override
    public List<String> getHeader(String name) {
        return executeInRequest((strategy, request) -> strategy.getHeader(request, name), Collections.emptyList());
    }

    @Override
    public MultiValueMap<String, String> getCookies() {
        return executeInRequest(RequestContextLookupStrategy::getCookies, SpringConstants.EMPTY_MULTI_VALUE_MAP);
    }

    @Override
    public List<String> getCookie(String name) {
        return executeInRequest((strategy, request) -> strategy.getCookie(request, name), Collections.emptyList());
    }

    @Override
    public MultiValueMap<String, String> getParameters() {
        return executeInRequest(RequestContextLookupStrategy::getParameters, SpringConstants.EMPTY_MULTI_VALUE_MAP);
    }

    @Override
    public List<String> getParameter(String name) {
        return executeInRequest((strategy, request) -> strategy.getParameter(request, name), Collections.emptyList());
    }

    @Override
    public URI getURI() {
        return executeInRequest(RequestContextLookupStrategy::getURI, null);
    }

    @Override
    public String getMethod() {
        return executeInRequest(RequestContextLookupStrategy::getMethod, null);
    }

    private <T, S> T executeInRequest(BiFunction<RequestContextLookupStrategy<S>, S, T> requestOperation,
        T defaultValue) {
        RequestContextLookupStrategy<S> requestContextLookupStrategy =
            (RequestContextLookupStrategy<S>)getRequestContextLookupStrategy();
        S request = getRequest();

        if (requestContextLookupStrategy == null || request == null) {
            return defaultValue;
        }

        return requestOperation.apply(requestContextLookupStrategy, request);
    }

    private RequestContextLookupStrategy<?> getRequestContextLookupStrategy() {
        Object request = getRequest();
        if (request == null) {
            // Loggers.ROUTE.warn("Failed to find RequestContextLookupStrategy, request is null");
            // throw new IllegalStateException("request is null");
            return null;
        }
        for (Map.Entry<Class<?>, RequestContextLookupStrategy<?>> entry : requestContextLookupStrategyMap.entrySet()) {
            if (entry.getKey().isAssignableFrom(request.getClass())) {
                return entry.getValue();
            }
        }
        Loggers.ROUTE.warn("Failed to find RequestContextLookupStrategy, request type: " + request.getClass());
        // throw new IllegalStateException("requestContextLookupStrategy is null, request type: " +
        // request.getClass());
        return null;
        // RequestContextLookupStrategy<?> requestContextLookupStrategy =
        // requestContextLookupStrategyMap.get(request.getClass());
        // if (requestContextLookupStrategy == null) {
        // Loggers.ROUTE.warn("Failed to find RequestContextLookupStrategy, request type: " + request.getClass());
        // // throw new IllegalStateException("requestContextLookupStrategy is null, request type: " +
        // // request.getClass());
        // return null;
        // }
        // return requestContextLookupStrategy;
    }

    protected <S> S getRequest() {
        return RouteContext.get().getRequest();
    }
}
