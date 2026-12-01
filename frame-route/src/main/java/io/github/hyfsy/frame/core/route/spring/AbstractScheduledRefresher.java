package io.github.hyfsy.frame.core.route.spring;

import io.github.hyfsy.frame.common.concurrent.NamedThreadFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;

import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public abstract class AbstractScheduledRefresher implements InitializingBean, DisposableBean {

    private final ScheduledThreadPoolExecutor scheduledThreadPoolExecutor =
            new ScheduledThreadPoolExecutor(1, new NamedThreadFactory(getThreadNamePrefix(), 1));

    protected final Logger log = LoggerFactory.getLogger(getClass());

    @Override
    public void afterPropertiesSet() throws Exception {
        scheduledThreadPoolExecutor.scheduleWithFixedDelay(this::refresh, getInitialDelay(), getDelay(), getUnit());
    }

    @Override
    public void destroy() throws Exception {
        scheduledThreadPoolExecutor.shutdown();
    }

    protected void refresh() {
        try {
            doRefresh();
        } catch (Throwable e) {
            log.error("Failed to refresh " + getClass().getName(), e);
        }
    }

    protected abstract void doRefresh() throws Throwable;

    protected String getThreadNamePrefix() {
        return getClass().getSimpleName() + "_Shadow-Config-Refresher-";
    }

    protected int getInitialDelay() {
        return 5;
    }

    protected long getDelay() {
        return 5;
    }

    protected TimeUnit getUnit() {
        return TimeUnit.SECONDS;
    }
}
