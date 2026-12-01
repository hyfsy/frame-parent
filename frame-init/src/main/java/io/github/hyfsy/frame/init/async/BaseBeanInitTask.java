
package io.github.hyfsy.frame.init.async;

import org.springframework.beans.factory.BeanInitializationException;

import java.util.concurrent.Callable;

public abstract class BaseBeanInitTask implements Callable<Void> {

    private final String beanName;
    private final boolean canAsyncInit;
    private final BeanInitTypeEnum initMethod;

    public BaseBeanInitTask(String beanName, boolean canAsyncInit, BeanInitTypeEnum initMethod) {
        this.beanName = beanName;
        this.canAsyncInit = canAsyncInit;
        this.initMethod = initMethod;
    }

    protected abstract void doInit() throws Throwable;

    @Override
    public Void call() throws Exception {
        try {
            doInit();
        } catch (Exception e) {
            throw e;
        } catch (Throwable e) {
            throw new BeanInitializationException("Failed to async initialize bean with name '" + beanName + "'", e);
        }
        return null;
    }

    public String getBeanName() {
        return beanName;
    }

    public boolean isCanAsyncInit() {
        return canAsyncInit;
    }

    public BeanInitTypeEnum getInitMethod() {
        return initMethod;
    }
}
