
package io.github.hyfsy.frame.core.route.governance.lossless.delay;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConfig;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConstants;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessState;
import io.github.hyfsy.frame.core.route.governance.lossless.event.DelayRegisterEndedEvent;
import io.github.hyfsy.frame.core.route.governance.lossless.event.DelayRegisterStartedEvent;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import io.github.hyfsy.frame.common.util.ExceptionUtil;
import io.github.hyfsy.frame.core.route.discovery.MetadataKey;
import io.github.hyfsy.frame.core.route.governance.lossless.event.RegisterDelayFinishedEvent;
import io.github.hyfsy.frame.core.route.governance.lossless.event.RegisterDelayStartedEvent;

/**
 * 用于启动过程中的异步初始化，此处阻塞延迟
 */
public class LosslessAsyncDelayService implements ApplicationContextAware {

    @Autowired
    private LosslessConfig  losslessConfig;
    @Autowired
    private ServiceMetadata serviceMetadata;

    private ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }

    // TODO 反复操作会对注册功能造成影响，事件发布多次等情况的处理
    // TODO 支持重复调用
    public <T> Future<T> delayRegister(CallThrowable<T> registerCommand) {

        CallThrowableAdapter<T> callable = new CallThrowableAdapter<>(registerCommand);

        // 正常注册-同步
        if (!losslessConfig.isEnabled()) {
            return CompletableFuture.completedFuture(callable.call());
        }

        // 同步操作必须在主线程内执行，否则可能和main产生死锁关系（例如：容器bean创建过程中单例池加锁，发布事件时查找监听器列表时获取单例池锁）

        // 延迟注册-同步
        if (!losslessConfig.getDelay().isAsync()) {
            return CompletableFuture.completedFuture(doDelayRegister(callable));
        }

        // 延迟注册-异步
        FutureTask<T> delayTask = new FutureTask<>(() -> doDelayRegister(callable));
        Thread t = new Thread(delayTask, LosslessConstants.REGISTER_DELAY_THREAD_NAME);
        t.start();
        return delayTask;
    }

    public interface CallThrowable<V> {
        V call() throws Throwable;
    }

    private static class CallThrowableAdapter<V> implements Callable<V> {
        private final CallThrowable<V> delegate;

        public CallThrowableAdapter(CallThrowable<V> delegate) {
            this.delegate = delegate;
        }

        @Override
        public V call() {
            try {
                return delegate.call();
            } catch (Throwable e) {
                ExceptionUtil.snakyThrow(e);
                return null;
            }
        }
    }

    private <V> V doDelayRegister(Callable<V> delegate) {
        context.publishEvent(new RegisterDelayStartedEvent(this));
        long delayTimeMillis = losslessConfig.getDelayTime() * 1000L;
        if (delayTimeMillis > 0) {
            try {
                Thread.sleep(delayTimeMillis);
            } catch (InterruptedException e) {
                Loggers.ROUTE.warn("Delay registration had been interrupted", e);
            }
        }
        addDelayRegisterMetadata();
        context.publishEvent(new RegisterDelayFinishedEvent(this));
        context.publishEvent(new DelayRegisterStartedEvent(this));
        try {
            V result = delegate.call();
            LosslessState.markRegistered();
            context.publishEvent(new DelayRegisterEndedEvent(this));
            return result;
        } catch (Throwable e) {
            Loggers.ROUTE.error("Delay register failed", e); // 防止用户看不到
            ExceptionUtil.snakyThrow(e);
            return null;
        }
    }

   private void addDelayRegisterMetadata() {
        // 注册前添加注册启动时间，用于预热
        serviceMetadata.putMetadata(MetadataKey.APP_REGISTER_TIMESTAMP, String.valueOf(System.currentTimeMillis()));
    }
}
