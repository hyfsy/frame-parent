
package io.github.hyfsy.frame.init;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ConfigurationProperties(RhinoBootTurboProperties.PREFIX)
public class RhinoBootTurboProperties {

    public static final String PREFIX = "spring.rhino-boot-turbo";

    /**
     * 启用开关
     */
    private boolean enabled = true;
    /**
     * 自动挡还是手动挡
     */
    private boolean autoMode = true;
    /**
     * 异步线程池线程数
     */
    private int poolSize = Runtime.getRuntime().availableProcessors() * 2;
    /**
     * 异步线程池队列数
     */
    private int queueSize = 2000;
    /**
     * 一个bean异步等待init完成的超时时间
     */
    private long waitTimeoutMillis = 60000;
    /**
     * 手动挡配置，给定的beanName会异步初始化
     */
    private List<String> include = new ArrayList<>();
    /**
     * 手动挡配置，给定的beanName不会异步初始化，优先于include
     */
    private List<String> exclude = new ArrayList<>();
    /**
     * 手动挡配置，给定的beanName会跳过等待异步初始化
     */
    private List<String> skipWait = new ArrayList<>();
    /**
     * 指定环境才会启用，和{@link #enabled} 同级，默认启用
     */
    private List<String> activeProfiles = Arrays.asList("default", "dev", "test");

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAutoMode() {
        return autoMode;
    }

    public void setAutoMode(boolean autoMode) {
        this.autoMode = autoMode;
    }

    public int getPoolSize() {
        return poolSize;
    }

    public void setPoolSize(int poolSize) {
        this.poolSize = poolSize;
    }

    public int getQueueSize() {
        return queueSize;
    }

    public void setQueueSize(int queueSize) {
        this.queueSize = queueSize;
    }

    public long getWaitTimeoutMillis() {
        return waitTimeoutMillis;
    }

    public void setWaitTimeoutMillis(long waitTimeoutMillis) {
        this.waitTimeoutMillis = waitTimeoutMillis;
    }

    public List<String> getInclude() {
        return include;
    }

    public void setInclude(List<String> include) {
        this.include = include;
    }

    public List<String> getExclude() {
        return exclude;
    }

    public void setExclude(List<String> exclude) {
        this.exclude = exclude;
    }

    public List<String> getSkipWait() {
        return skipWait;
    }

    public void setSkipWait(List<String> skipWait) {
        this.skipWait = skipWait;
    }

    public List<String> getActiveProfiles() {
        return activeProfiles;
    }

    public void setActiveProfiles(List<String> activeProfiles) {
        this.activeProfiles = activeProfiles;
    }
}
