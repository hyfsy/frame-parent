
package io.github.hyfsy.frame.core.web.webflux;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.core.Conventions;
import org.springframework.core.MethodParameter;
import org.springframework.core.ReactiveAdapterRegistry;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.bind.support.WebExchangeDataBinder;
import org.springframework.web.reactive.BindingContext;
import org.springframework.web.reactive.result.method.HandlerMethodArgumentResolverSupport;
import org.springframework.web.reactive.result.method.SyncHandlerMethodArgumentResolver;
import org.springframework.web.server.ServerWebExchange;

import io.github.hyfsy.frame.api.RequestParamBody;
import io.github.hyfsy.frame.core.Loggers;

/**
 * TODO 这种方式主要考虑到json解析情况存在非法字符经常容易报错，采用手动设置
 */
public class WebFluxRequestParamBodyMethodProcessorV2 extends HandlerMethodArgumentResolverSupport
    implements SyncHandlerMethodArgumentResolver {

    protected WebFluxRequestParamBodyMethodProcessorV2(ReactiveAdapterRegistry adapterRegistry) {
        super(adapterRegistry);
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(RequestParamBody.class);
    }

    @Override
    public Object resolveArgumentValue(MethodParameter parameter, BindingContext bindingContext,
        ServerWebExchange exchange) {

        MultiValueMap<String, String> queryParams = exchange.getRequest().getQueryParams();

        Class<?> parameterType = parameter.getParameterType();
        Object parameterObject;
        try {
            parameterObject = parameterType.newInstance();
        } catch (InstantiationException | IllegalAccessException e) {
            throw new RuntimeException("Parameter construct failed, type: " + parameterType.getName(), e);
        }

        fillParameter(parameterObject, queryParams, parameterType);

        Object[] hints = extractValidationHints(parameter);
        validate(parameterObject, hints, parameter, bindingContext, exchange);
        return parameterObject;
    }

    // 不考虑泛型情况
    private void fillParameter(Object parameterObject, MultiValueMap<String, String> queryParams,
        Class<?> parameterType) {
        if (parameterType == Object.class) {
            return;
        }
        // 是否用set方法，防止方法内存在特殊逻辑，用field就有问题的情况？
        Field[] declaredFields = parameterType.getDeclaredFields();
        for (Field declaredField : declaredFields) {
            List<String> values = queryParams.get(declaredField.getName());
            if (CollectionUtils.isEmpty(values)) {
                continue;
            }
            declaredField.setAccessible(true);
            Class<?> type = declaredField.getType();
            try {
                if (type.isAssignableFrom(List.class)) {
                    declaredField.set(parameterObject, new ArrayList<>(values));
                } else if (type.isAssignableFrom(Set.class)) {
                    declaredField.set(parameterObject, values.get(0));
                } else if (type == int.class) {
                    declaredField.set(parameterObject, Integer.parseInt(values.get(0)));
                } else if (type == Integer.class) {
                    declaredField.set(parameterObject, Integer.valueOf(values.get(0)));
                }
                // TODO
                else if (type == String.class) {
                    declaredField.set(parameterObject, values.get(0));
                } else {
                    Loggers.API.warn("Not support parameter type: " + type.getName() + ", ignored");
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        // parent field
        fillParameter(parameterObject, queryParams, parameterType.getSuperclass());
    }

    private Object[] extractValidationHints(MethodParameter parameter) {
        Annotation[] annotations = parameter.getParameterAnnotations();
        for (Annotation ann : annotations) {
            Validated validatedAnn = AnnotationUtils.getAnnotation(ann, Validated.class);
            if (validatedAnn != null || ann.annotationType().getSimpleName().startsWith("Valid")) {
                Object hints = (validatedAnn != null ? validatedAnn.value() : AnnotationUtils.getValue(ann));
                return (hints instanceof Object[] ? (Object[])hints : new Object[] {hints});
            }
        }
        return null;
    }

    private void validate(Object target, Object[] validationHints, MethodParameter param, BindingContext binding,
        ServerWebExchange exchange) {

        String name = Conventions.getVariableNameForParameter(param);
        WebExchangeDataBinder binder = binding.createDataBinder(exchange, target, name);
        binder.validate(validationHints);
        if (binder.getBindingResult().hasErrors()) {
            throw new WebExchangeBindException(param, binder.getBindingResult());
        }
    }

    enum FieldFiller {

        INT(int.class) {
            @Override
            public Object convert(Type type, List<String> values) {
                return Integer.parseInt(values.get(0));
            }
        }, //
        INTEGER(Integer.class) {
            @Override
            public Object convert(Type type, List<String> values) {
                return Integer.valueOf(values.get(0));
            }
        }, //
        STRING(String.class) {
            @Override
            public Object convert(Type type, List<String> values) {
                return values.get(0);
            }
        }, //
        SET(Set.class) {
            @Override
            public boolean match(Type type) {
                if (type instanceof Class) {
                    return ((Class<?>)type).isAssignableFrom(Set.class);
                }
                return super.match(type);
            }

            @Override
            public Object convert(Type type, List<String> values) {
                return new LinkedHashSet<>(values);
            }
        }, //
        LIST(List.class) {
            @Override
            public boolean match(Type type) {
                if (type instanceof Class) {
                    return ((Class<?>)type).isAssignableFrom(List.class);
                }
                return super.match(type);
            }

            @Override
            public Object convert(Type type, List<String> values) {
                // TODO List<Integer>
                return new ArrayList<>(values);
            }
        }, //
           // TODO class.isXXX
        UNKNOWN(Object.class) {
            @Override
            public boolean match(Type type) {
                return false;
            }

            @Override
            public Object convert(Type type, List<String> values) {
                Loggers.API.warn("Not support parameter type: " + type.getTypeName() + ", ignored");
                return null;
            }
        };

        private final Type type;

        FieldFiller(Type type) {
            this.type = type;
        }

        public static FieldFiller get(Type type) {
            for (FieldFiller filler : values()) {
                if (filler.match(type)) {
                    return filler;
                }
            }
            return FieldFiller.UNKNOWN;
        }

        public boolean match(Type type) {
            return this.type == type;
        }

        public abstract Object convert(Type type, List<String> values);
    }
}
