
package io.github.hyfsy.frame.core.route.governance.lossless.grace;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.LongAdder;

import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConfig;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConstants;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessState;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.serviceregistry.AbstractAutoServiceRegistration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.governance.lossless.event.GraceShutdownStartedEvent;

public class GraceShutdownService implements ApplicationContextAware {

    private volatile ExecutorService graceShutdownExecutor;
    private volatile Future<?> graceShutdownFuture;

    @Autowired
    private LosslessConfig                     losslessConfig;
    @Autowired(required = false)
    private AbstractAutoServiceRegistration<?> autoServiceRegistration;
    @Autowired
    private LosslessNoticeService              losslessNoticeService;

    private final LongAdder requestCount = new LongAdder();

    private ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }

    // 要考虑api异步调用情况
    public void increaseRequestCount() {
        requestCount.increment();
    }

    public void decreaseRequestCount() {
        requestCount.decrement();
    }

    public long getRequestCount() {
        return requestCount.sum();
    }

    // 支持多次调用
    public void executeShutdown() {

        if (losslessConfig == null || !losslessConfig.isEnabled()) {
            return;
        }

        fixRequestCountBefore();
        synchronized (this) {
            if (graceShutdownFuture == null) {
                graceShutdownExecutor = Executors.newSingleThreadExecutor();
                graceShutdownFuture = graceShutdownExecutor.submit(this::graceShutdown);
            }
        }
        try {
            graceShutdownFuture.get();
        } catch (Exception e) {
            Loggers.ROUTE.error("Wait grace shutdown future failed", e);
        }
        fixRequestCountAfter();
        synchronized (this) {
            if (graceShutdownExecutor != null) {
                graceShutdownExecutor.shutdown();
                graceShutdownExecutor = null;
            }
        }
    }

    private void graceShutdown() {

        LosslessState.markTerminating();

        if (context != null) {
            context.publishEvent(new GraceShutdownStartedEvent(this));
        }

        if (autoServiceRegistration != null) {
            autoServiceRegistration.stop();
        }
        // TODO 多注册中心情况也需要同步关闭

        losslessNoticeService.notifyGoAway();

        waitForAllRequestCompleted();
    }

    // 流量入口检查是否所有请求都完毕才下下线
    private void waitForAllRequestCompleted() {

        // 关闭前强制等待一段时间
        try {
            long waitNotifyTimeMillis = losslessConfig.getGrace().getWaitNotifyTime() * 1000L;
            Thread.sleep(waitNotifyTimeMillis);
        } catch (InterruptedException e) {
            Loggers.ROUTE.error("Wait notify interrupted", e);
        }

        long shutdownWaitTimeMillis = losslessConfig.getGrace().getWaitShutdownTime() * 1000L;
        long shutdownWaitCheckTimeMillis = losslessConfig.getGrace().getWaitShutdownCheckTime() * 1000L;
        while (getRequestCount() > 0 && shutdownWaitTimeMillis > 0) {
            Loggers.ROUTE.info("Wait all request complete, remained request count: " + getRequestCount());
            try {
                Thread.sleep(shutdownWaitCheckTimeMillis);
            } catch (InterruptedException e) {
                Loggers.ROUTE.error("Wait all request complete interrupted");
            }
            shutdownWaitTimeMillis -= shutdownWaitCheckTimeMillis;
        }
        long requestCount = getRequestCount();
        if (requestCount > 0) {
            Loggers.ROUTE.error("Graceful shutdown timeout, remained request count: " + requestCount);
        } else {
            Loggers.ROUTE.info("Graceful shutdown completed");
        }
    }

    private void fixRequestCountBefore() {
        if (isFromRequestGraceShutdown()) {
            decreaseRequestCount();
        }
    }

    private void fixRequestCountAfter() {
        if (isFromRequestGraceShutdown()) {
            increaseRequestCount();
        }
    }

    // 接口请求也会统计，此处先减去
    private boolean isFromRequestGraceShutdown() {
        StackTraceElement[] stackTrace = new Exception().getStackTrace();
        if (Thread.currentThread().getName().equals(LosslessConstants.GRACE_SHUTDOWN_THREAD_NAME)) {
            // jvm hook
        } else if (stackTrace[stackTrace.length - 1].getClassName()
            .equals("org.springframework.context.support.AbstractApplicationContext$1")
            && stackTrace[stackTrace.length - 1].getMethodName().equals("run")) {
            // spring hook
        } else {
            return true;
        }
        return false;
    }
}
