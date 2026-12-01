

package io.github.hyfsy.frame.core.exception;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.github.hyfsy.frame.common.reflect.Reflect;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.ExceptionDepthComparator;
import org.springframework.core.Ordered;
import org.springframework.core.ResolvableType;
import org.springframework.core.annotation.Order;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.api.*;
import io.github.hyfsy.frame.api.i18n.I18N;
import io.github.hyfsy.frame.api.model.ApiResultV4;
import io.github.hyfsy.frame.api.model.Command;
import io.github.hyfsy.frame.api.model.Query;
import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.Loggers;

/**
 * v4 api异常处理切面
 *
 * @since 1.0.0
 * @author hyf
 */
@Aspect
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
public class ApiExceptionHandlerAspect implements InitializingBean {

    private static final boolean SLOW_API_LOG_ENABLED =
        Boolean.parseBoolean(System.getProperty(FrameConstants.PROPERTY_PREFIX + ".api.v4.slow-api-log-enabled", "true"));
    private static final Long SLOW_API_THRESHOLD =
        Long.parseLong(System.getProperty(FrameConstants.PROPERTY_PREFIX + ".api.v4.slow-api-threshold", "500"));

    @Autowired(required = false)
    private List<BusinessExceptionTranslator<?>> businessExceptionTranslators = new ArrayList<>();

    private final Map<Class<? extends Throwable>, BusinessExceptionTranslator<?>> businessExceptionTranslatorMap =
        new ConcurrentHashMap<>();

    @Override
    public void afterPropertiesSet() throws Exception {
        for (BusinessExceptionTranslator<?> businessExceptionTranslator : businessExceptionTranslators) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> clazz =
                (Class<? extends Throwable>)ResolvableType.forClass(businessExceptionTranslator.getClass())
                    .as(BusinessExceptionTranslator.class).getGeneric().getRawClass();
            BusinessExceptionTranslator<?> exceptionTranslator = businessExceptionTranslatorMap.get(clazz);
            // ignore the later one
            if (exceptionTranslator != null) {
                Loggers.API.warn("The exception type duplicated in [{}, {}], ignore {}",
                    exceptionTranslator.getClass().getName(), businessExceptionTranslator.getClass().getName(),
                    businessExceptionTranslator.getClass().getName());
                continue;
            }
            businessExceptionTranslatorMap.put(clazz, businessExceptionTranslator);
        }
    }

    @Pointcut("@annotation(io.github.hyfsy.frame.api.ApiExceptionHandler)")
    public void apiPointcut() {}

    @Around(value = "apiPointcut() && @annotation(annotation)")
    public Object handleException(ProceedingJoinPoint pjp, ApiExceptionHandler annotation) throws Throwable {

        // 该切面仅支持v4的接口?
        if (!support(pjp)) {
            return pjp.proceed();
        }

        long start = System.currentTimeMillis();
        try {
            return execute(pjp, annotation);
        } catch (BusinessException e) {
            throw businessToApiException(annotation, e);
        } catch (ApiException e) {
            throw e;
        } catch (Throwable t) {
            // TODO 兼容以前的内容，不需要兼容时可删除
            LegacyExceptionHandler.handleIfMatch(annotation, t);
            throw apiExceptionTranslate(annotation, t);
        } finally {
            logRequestInfo(pjp, annotation, start);
        }
    }

    /**
     * @param pjp pjp
     * @return v4的接口返回true，否则返回false
     */
    protected boolean support(ProceedingJoinPoint pjp) {
        // void ...
        // Class<?> returnType = getReturnType(pjp);
        // return returnType != null && ApiResultV4.class.isAssignableFrom(returnType);
        return true;
    }

    protected Class<?> getReturnType(ProceedingJoinPoint pjp) {
        Signature signature = pjp.getSignature();
        if (signature instanceof MethodSignature) {
            return ((MethodSignature)signature).getReturnType();
        }
        return null;
    }

    protected void setApiId(ApiResultV4<?> response, ApiExceptionHandler annotation) {
        if (response != null && response.getApiId() == null) {
            response.setApiId(annotation.apiId());
        }
    }

    protected Object execute(ProceedingJoinPoint pjp, ApiExceptionHandler annotation) throws Throwable {
        Object result = pjp.proceed();
        if (result instanceof ApiResultV4) {
            setApiId((ApiResultV4<?>)result, annotation);
        }
        return result;
    }

    private ApiException businessToApiException(ApiExceptionHandler annotation, BusinessException e) {
        // api 的 errorInfo 优先度大于 BusinessException 的 errorInfo
        String errorInfo = StringUtils.hasText(annotation.errorInfo()) ? getMessage(annotation.errorInfo(), annotation.errorInfo(), null)
                : getMessage(e.getErrorInfo(), e.getErrorInfo(), e.getArgs());
        throw new ApiException(annotation.apiId(), e.getErrorCode().getCode(), e.getErrorCode().name(), errorInfo, e);
    }

    public static class LegacyExceptionHandler {
        public static void handleIfMatch(ApiExceptionHandler annotation, Throwable t) {
            if ("io.github.hyfsy.common.exception.SystemRuntimeException".equals(t.getClass().getName())) {
                SystemRuntimeExceptionHandler.handle(annotation, t);
            }
        }
    }

    public static class SystemRuntimeExceptionHandler {
        public static void handle(ApiExceptionHandler annotation, Throwable t) {
            // TODO
            int errorCode = Reflect.on(t).call("getErrorCode").get();
            String origMessage = Reflect.on(t).call("getOrigMessage").get();
            Object[] args = Reflect.on(t).callSilence("getArgs").get();
            throw new ApiException(annotation.apiId(), errorCode, FrameErrorCode.BUSINESS_ERROR.name(),
                    getMessage(origMessage, origMessage, args), t);

            // SystemRuntimeException e = (SystemRuntimeException)t;
            // Object[] args = null;
            // if (Reflect.on(e).existMethod("getArgs")) {
            //     args = e.getArgs();
            // }
            // throw new ApiException(annotation.apiId(), e.getErrorCode(), FrameErrorCode.BUSINESS_ERROR.name(),
            //     getMessage(e.getOrigMessage(), args), e);
        }
    }

    private void logRequestInfo(ProceedingJoinPoint pjp, ApiExceptionHandler annotation, long start) {
        if (!SLOW_API_LOG_ENABLED) {
            return;
        }

        long elapsed = System.currentTimeMillis() - start;
        boolean slowApi = elapsed >= SLOW_API_THRESHOLD;

        if (slowApi || Loggers.API.isDebugEnabled()) {

            String apiLogInfo = annotation.apiId() + "|" + elapsed + "ms";

            if (slowApi) {
                String args = getSimpleParameterString(pjp);
                apiLogInfo = apiLogInfo + "|" + args;
                Loggers.API.warn(apiLogInfo);
            } else {
                Loggers.API.debug(apiLogInfo);
            }

        }
    }

    private String getSimpleParameterString(ProceedingJoinPoint pjp) {
        MethodSignature methodSignature = (MethodSignature)pjp.getSignature();
        Class<?>[] parameterTypes = methodSignature.getParameterTypes();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parameterTypes.length; i++) {
            if (!isSimpleParameterType(parameterTypes[i])) {
                continue;
            }
            if (sb.length() != 0) {
                sb.append(",");
            }
            sb.append(methodSignature.getParameterNames()[i]).append(":").append(pjp.getArgs()[i]);
        }
        return sb.toString();
    }

    private boolean isSimpleParameterType(Class<?> clazz) {
        return Query.class.isAssignableFrom(clazz) || Command.class.isAssignableFrom(clazz)
            || BeanUtils.isSimpleProperty(clazz) || Collection.class.isAssignableFrom(clazz)
            || Map.class.isAssignableFrom(clazz);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private ApiException apiExceptionTranslate(ApiExceptionHandler annotation, Throwable t) {
        BusinessException e = null;

        if (!CollectionUtils.isEmpty(businessExceptionTranslatorMap)) {
            BusinessExceptionTranslator businessExceptionTranslator = businessExceptionTranslatorMap
                .get(ExceptionDepthComparator.findClosestMatch(businessExceptionTranslatorMap.keySet(), t));
            try {
                e = businessExceptionTranslator.translate(t);
            } catch (BusinessException ex) {
                e = ex; // used for throw directly
            } catch (Throwable bet) {
                Loggers.API.error("BusinessExceptionTranslator execute failed", bet);
            }
        }

        if (e == null) {
            e = new BusinessException(FrameErrorCode.INTERNAL_ERROR, t.getMessage(), t);
        }

        throw businessToApiException(annotation, e);
    }

    private static String getMessage(String code, String defaultMessage, Object[] args) {
        try {
            return I18N.getMessage(code, defaultMessage, LocaleContextHolder.getLocale(), args);
        } catch (Throwable e) {
            // api异常处理层作为兜底，不允许出现例外情况
            Loggers.API.error("Failed to parse message, code: {}", code, e);
            return code;
        }
    }
}
