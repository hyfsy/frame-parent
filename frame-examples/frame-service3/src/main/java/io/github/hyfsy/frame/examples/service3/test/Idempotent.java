//
// package io.github.hyfsy.frame.examples.service.test;
//
// import java.lang.annotation.*;
// import java.lang.reflect.Method;
// import java.lang.reflect.Type;
// import java.util.Arrays;
// import java.util.Map;
// import java.util.concurrent.ConcurrentHashMap;
// import java.util.concurrent.TimeUnit;
// import java.util.concurrent.atomic.AtomicInteger;
// import java.util.concurrent.locks.Condition;
// import java.util.concurrent.locks.Lock;
// import java.util.concurrent.locks.ReentrantLock;
//
// import javax.annotation.Resource;
//
// import org.aopalliance.aop.Advice;
// import org.aopalliance.intercept.MethodInterceptor;
// import org.aopalliance.intercept.MethodInvocation;
// import org.redisson.api.RedissonClient;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.aop.Pointcut;
// import org.springframework.aop.support.AbstractPointcutAdvisor;
// import org.springframework.aop.support.ComposablePointcut;
// import org.springframework.aop.support.annotation.AnnotationMatchingPointcut;
// import org.springframework.beans.BeanUtils;
// import org.springframework.beans.BeansException;
// import org.springframework.beans.factory.BeanFactory;
// import org.springframework.beans.factory.BeanFactoryAware;
// import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
// import org.springframework.context.EnvironmentAware;
// import org.springframework.core.annotation.AnnotatedElementUtils;
// import org.springframework.core.env.Environment;
// import org.springframework.stereotype.Component;
// import org.springframework.util.StringUtils;
// import org.springframework.util.function.SingletonSupplier;
// import org.springframework.web.context.request.RequestContextHolder;
// import org.springframework.web.context.request.ServletRequestAttributes;
//
// import com.alibaba.fastjson.JSON;
// import io.github.hyfsy.frame.common.constant.FrameConstants;
//
// @Documented
// @Retention(RetentionPolicy.RUNTIME)
// @Target(ElementType.METHOD)
// public @interface Idempotent {
//
//     String bizKey() default "";
//
//     long resultCacheTimeoutMillis() default -1L;
//
//     Class<? extends RepeatTokenProvider> tokenProvider() default RepeatTokenProvider.class;
//
//     Class<? extends RepeatResultCodec> resultCodec() default RepeatResultCodec.class;
//
//     Class<? extends RepeatHandler> repeatHandler() default RepeatHandler.class;
//
//     public interface RepeatTokenProvider {
//
//         String getToken(Object target, Method method, Object[] args);
//
//     }
//
//     public interface RepeatResultCodec {
//
//         Object encode(Object result);
//
//         Object decode(Object result, Type type);
//
//     }
//
//     public interface RepeatHandler {
//
//         Object handleRepeat(Object target, Method method, Object[] args, Object result);
//
//     }
//
//     public class HttpHeaderRepeatTokenProvider implements RepeatTokenProvider {
//
//         public static final RepeatTokenProvider INSTANCE = new HttpHeaderRepeatTokenProvider();
//
//         public static final String REPEAT_TOKEN_HEADER = "X-Repeat-Token";
//
//         @Override
//         public String getToken(Object target, Method method, Object[] args) {
//             ServletRequestAttributes requestAttributes =
//                 (ServletRequestAttributes)RequestContextHolder.getRequestAttributes();
//             if (requestAttributes != null) {
//                 String token = requestAttributes.getRequest().getHeader(REPEAT_TOKEN_HEADER);
//                 if (StringUtils.hasText(token)) {
//                     return token;
//                 }
//             }
//             return null;
//         }
//     }
//
//     public class FastJsonRepeatResultCodec implements RepeatResultCodec {
//
//         public static final RepeatResultCodec INSTANCE = new FastJsonRepeatResultCodec();
//
//         @Override
//         public Object encode(Object o) {
//             Class<?> componentType = o.getClass().getComponentType();
//             // 特殊处理
//             if (byte.class == componentType) {
//                 o = Arrays.toString((byte[])o);
//             } else if (char.class == componentType) {
//                 o = Arrays.toString((char[])o);
//             }
//             return JSON.toJSONString(o);
//         }
//
//         @Override
//         public Object decode(Object o, Type type) {
//             if (o instanceof String) {
//                 String json = o.toString();
//                 return JSON.parseObject(json, type);
//             }
//             return o;
//         }
//     }
//
//     public class DefaultRepeatHandler implements RepeatHandler {
//
//         public static final RepeatHandler INSTANCE = new DefaultRepeatHandler();
//
//         @Override
//         public Object handleRepeat(Object target, Method method, Object[] args, Object result) {
//             return result;
//         }
//     }
//
//     public interface RepeatResultRepository {
//         Lock getLock(String key);
//
//         void store(String key, Object value, long ttl);
//
//         Object load(String key);
//     }
//
//     @Deprecated
//     public class DefaultRepeatResultRepository implements RepeatResultRepository {
//
//         private static final RepeatResultRepository INSTANCE = new DefaultRepeatResultRepository();
//
//         public static RepeatResultRepository getInstance() {
//             return INSTANCE;
//         }
//
//         // TODO TTL
//         private final Map<String, TraceLock> locks = new ConcurrentHashMap<>();
//         // TODO TTL
//         private final Map<String, Object> results = new ConcurrentHashMap<>();
//
//         @Override
//         public Lock getLock(String key) {
//             return locks.compute(key, (k, v) -> {
//                 if (v != null && !v.isDeleted()) {
//                     return v;
//                 }
//                 return new TraceLock(new ReentrantLock());
//             });
//         }
//
//         @Override
//         public void store(String key, Object value, long ttl) {
//             results.put(key, value);
//         }
//
//         @Override
//         public Object load(String key) {
//             return results.get(key);
//         }
//
//         @Deprecated
//         private static class TraceLock implements Lock {
//
//             private final Lock delegate;
//             private final AtomicInteger state = new AtomicInteger();
//             private volatile boolean deleting = false;
//
//             public TraceLock(Lock delegate) {
//                 this.delegate = delegate;
//             }
//
//             @Override
//             public void lock() {
//                 checkState();
//                 delegate.lock();
//                 state.incrementAndGet();
//             }
//
//             @Override
//             public void lockInterruptibly() throws InterruptedException {
//                 checkState();
//                 delegate.lockInterruptibly();
//                 state.incrementAndGet();
//             }
//
//             @Override
//             public boolean tryLock() {
//                 checkState();
//                 boolean success = delegate.tryLock();
//                 if (success) {
//                     state.incrementAndGet();
//                 }
//                 return success;
//             }
//
//             @Override
//             public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
//                 checkState();
//                 boolean success = delegate.tryLock(time, unit);
//                 if (success) {
//                     state.incrementAndGet();
//                 }
//                 return success;
//             }
//
//             @Override
//             public void unlock() {
//                 checkState();
//                 delegate.unlock();
//                 state.decrementAndGet();
//             }
//
//             public boolean delete() {
//                 if (!deleting) {
//                     deleting = true;
//                 }
//                 return state.get() == 0;
//             }
//
//             private void checkState() {
//                 if (isDeleted()) {
//                     throw new IllegalStateException();
//                 }
//             }
//
//             public boolean isDeleted() {
//                 return deleting;
//             }
//
//             @Override
//             public Condition newCondition() {
//                 throw new UnsupportedOperationException();
//             }
//         }
//     }
//
//     @ConditionalOnClass(name = "org.redisson.api.RedissonClient")
//     @Component
//     public class RedissonRepeatResultRepository implements RepeatResultRepository {
//
//         @Resource
//         private RedissonClient client;
//
//         @Override
//         public Lock getLock(String key) {
//             return client.getLock(key);
//         }
//
//         @Override
//         public void store(String key, Object value, long timeoutMillis) {
//             client.getBucket(key).set(value, timeoutMillis, TimeUnit.MILLISECONDS);
//         }
//
//         @Override
//         public Object load(String key) {
//             return client.getBucket(key).get();
//         }
//     }
//
//     public abstract class AbstractAnnotationAdvisor extends AbstractPointcutAdvisor implements BeanFactoryAware {
//
//         private final Advice advice;
//
//         private final Pointcut pointcut;
//
//         public AbstractAnnotationAdvisor() {
//             this.advice = buildAdvice();
//             this.pointcut = buildPointcut(getAnnotationType());
//         }
//
//         @Override
//         public Pointcut getPointcut() {
//             return pointcut;
//         }
//
//         @Override
//         public Advice getAdvice() {
//             return advice;
//         }
//
//         protected abstract Class<? extends Annotation> getAnnotationType();
//
//         protected abstract Advice buildAdvice();
//
//         protected Pointcut buildPointcut(Class<? extends Annotation> annotationType) {
//             Pointcut cpc = new AnnotationMatchingPointcut(annotationType, true);
//             Pointcut mpc = new AnnotationMatchingPointcut(null, annotationType, true);
//             ComposablePointcut pointcut = new ComposablePointcut(cpc);
//             pointcut.union(mpc);
//             return pointcut;
//         }
//
//         @Override
//         public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
//             if (this.advice instanceof BeanFactoryAware) {
//                 ((BeanFactoryAware)this.advice).setBeanFactory(beanFactory);
//             }
//         }
//     }
//
//     @Component
//     public class IdempotentAnnotationAdvisor extends AbstractAnnotationAdvisor implements EnvironmentAware {
//
//         private Environment environment;
//
//         @Override
//         protected Class<? extends Annotation> getAnnotationType() {
//             return Idempotent.class;
//         }
//
//         @Override
//         protected Advice buildAdvice() {
//             AnnotationRepeatInterceptor interceptor = new AnnotationRepeatInterceptor();
//             interceptor.setResultCacheTimeoutMillis(
//                 Long.parseLong(environment.getProperty(AnnotationRepeatInterceptor.RESULT_CACHE_TIMEOUT_MILLIS_PROPERTY,
//                     String.valueOf(AnnotationRepeatInterceptor.DEFAULT_RESULT_CACHE_TIMEOUT_MILLIS))));
//             return interceptor;
//         }
//
//         @Override
//         public void setEnvironment(Environment environment) {
//             this.environment = environment;
//         }
//     }
//
//     public class AnnotationRepeatInterceptor implements MethodInterceptor, BeanFactoryAware {
//
//         private static final Logger LOGGER = LoggerFactory.getLogger(AnnotationRepeatInterceptor.class);
//
//         public static final String KEY_PREFIX = "IDEMPOTENT_";
//
//         private static final String NULL = "$RETURN$VOID$";
//
//         public static final String RESULT_CACHE_TIMEOUT_MILLIS_PROPERTY =
//             FrameConstants.PROPERTY_PREFIX + ".repeat.result-cache-timeout-millis";
//         public static final long DEFAULT_RESULT_CACHE_TIMEOUT_MILLIS = 24 * 60 * 60 * 1000L;
//
//         private final Map<Class<?>, RepeatTokenProvider> repeatTokenProviderMap = new ConcurrentHashMap<>();
//         private final Map<Class<?>, RepeatResultCodec> repeatResultCodecMap = new ConcurrentHashMap<>();
//         private final Map<Class<?>, RepeatHandler> repeatHandlerMap = new ConcurrentHashMap<>();
//
//         private SingletonSupplier<RepeatResultRepository> repeatResultRepository;
//
//         private long resultCacheTimeoutMillis = DEFAULT_RESULT_CACHE_TIMEOUT_MILLIS;
//
//         public void setResultCacheTimeoutMillis(long resultCacheTimeoutMillis) {
//             this.resultCacheTimeoutMillis = resultCacheTimeoutMillis;
//         }
//
//         @Override
//         public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
//             repeatResultRepository = new SingletonSupplier<>(() -> beanFactory.getBean(RepeatResultRepository.class),
//                 DefaultRepeatResultRepository::getInstance);
//         }
//
//         @Override
//         public Object invoke(MethodInvocation invocation) throws Throwable {
//
//             Idempotent idempotent = getIdempotent(invocation);
//             if (idempotent == null) {
//                 return invocation.proceed();
//             }
//
//             String token = getToken(invocation, idempotent);
//             if (!StringUtils.hasText(token)) {
//                 LOGGER.warn("Idempotent config exist but token not found, class: [{}], method: [{}]",
//                     invocation.getMethod().getDeclaringClass(), invocation.getMethod().getName());
//                 return invocation.proceed();
//             }
//
//             String key = getCacheKey(token, invocation, idempotent);
//             String lockKey = getLockKey(key);
//
//             Type resultType = invocation.getMethod().getGenericReturnType();
//
//             Lock lock = repeatResultRepository.obtain().getLock(lockKey);
//             lock.lock();
//             try {
//                 ResultWrapper resultWrapper = fetchResult(key, resultType, idempotent);
//                 if (resultWrapper != null) {
//                     RepeatHandler repeatHandler = getRepeatHandler(idempotent);
//                     return repeatHandler.handleRepeat(invocation.getThis(), invocation.getMethod(),
//                         invocation.getArguments(), resultWrapper.getResult());
//                 } else {
//                     Object result = invocation.proceed();
//                     storeResult(key, result, idempotent);
//                     return result;
//                 }
//             } finally {
//                 lock.unlock();
//             }
//
//         }
//
//         private Idempotent getIdempotent(MethodInvocation invocation) {
//             Idempotent idempotent = AnnotatedElementUtils.getMergedAnnotation(invocation.getMethod(), Idempotent.class);
//             if (idempotent == null) {
//                 idempotent = AnnotatedElementUtils.getMergedAnnotation(invocation.getMethod().getDeclaringClass(),
//                     Idempotent.class);
//             }
//             return idempotent;
//         }
//
//         private String getToken(MethodInvocation invocation, Idempotent idempotent) {
//             RepeatTokenProvider repeatTokenProvider = getRepeatTokenProvider(idempotent);
//             return repeatTokenProvider.getToken(invocation.getThis(), invocation.getMethod(),
//                 invocation.getArguments());
//         }
//
//         private String getCacheKey(String token, MethodInvocation invocation, Idempotent idempotent) {
//             String bizKey = idempotent.bizKey();
//             if (!StringUtils.hasText(bizKey)) {
//                 bizKey = invocation.getMethod().getDeclaringClass().getName() + "." + invocation.getMethod().getName();
//             }
//             return KEY_PREFIX + token + "." + bizKey;
//         }
//
//         private String getLockKey(String key) {
//             return key + ".lock";
//         }
//
//         private void storeResult(String key, Object result, Idempotent idempotent) {
//             RepeatResultCodec repeatResultCodec = getRepeatResultCodec(idempotent);
//             Object encodedResult = repeatResultCodec.encode(result);
//             if (encodedResult == null) {
//                 encodedResult = NULL;
//             }
//             repeatResultRepository.obtain().store(key, encodedResult, idempotent.resultCacheTimeoutMillis() != -1
//                 ? idempotent.resultCacheTimeoutMillis() : resultCacheTimeoutMillis);
//         }
//
//         private ResultWrapper fetchResult(String key, Type resultType, Idempotent idempotent) {
//             Object encodedResult = repeatResultRepository.obtain().load(key);
//             if (encodedResult == null) {
//                 return null;
//             }
//             if (encodedResult instanceof String && encodedResult.equals(NULL)) {
//                 return new ResultWrapper(null);
//             }
//
//             RepeatResultCodec repeatResultCodec = getRepeatResultCodec(idempotent);
//             Object decodedResult = repeatResultCodec.decode(encodedResult, resultType);
//             return new ResultWrapper(decodedResult);
//         }
//
//         private RepeatTokenProvider getRepeatTokenProvider(Idempotent idempotent) {
//             Class<? extends RepeatTokenProvider> repeatTokenProviderClass = idempotent.tokenProvider();
//             if (repeatTokenProviderClass == null || repeatTokenProviderClass == RepeatTokenProvider.class) {
//                 return HttpHeaderRepeatTokenProvider.INSTANCE;
//             } else {
//                 return repeatTokenProviderMap.computeIfAbsent(repeatTokenProviderClass,
//                     (k) -> BeanUtils.instantiateClass(repeatTokenProviderClass));
//             }
//         }
//
//         private RepeatResultCodec getRepeatResultCodec(Idempotent idempotent) {
//             Class<? extends RepeatResultCodec> repeatResultCodecClass = idempotent.resultCodec();
//             if (repeatResultCodecClass == null || repeatResultCodecClass == RepeatResultCodec.class) {
//                 return FastJsonRepeatResultCodec.INSTANCE;
//             } else {
//                 return repeatResultCodecMap.computeIfAbsent(repeatResultCodecClass,
//                     (k) -> BeanUtils.instantiateClass(repeatResultCodecClass));
//             }
//         }
//
//         private RepeatHandler getRepeatHandler(Idempotent idempotent) {
//             Class<? extends RepeatHandler> repeatHandlerClass = idempotent.repeatHandler();
//             if (repeatHandlerClass == null || repeatHandlerClass == RepeatHandler.class) {
//                 return DefaultRepeatHandler.INSTANCE;
//             } else {
//                 return repeatHandlerMap.computeIfAbsent(repeatHandlerClass,
//                     (k) -> BeanUtils.instantiateClass(repeatHandlerClass));
//             }
//         }
//     }
//
//     public class ResultWrapper {
//         private final Object result;
//
//         public ResultWrapper(Object result) {
//             this.result = result;
//         }
//
//         public Object getResult() {
//             return result;
//         }
//     }
// }
