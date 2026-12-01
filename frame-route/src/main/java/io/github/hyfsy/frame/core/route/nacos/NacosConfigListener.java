
package io.github.hyfsy.frame.core.route.nacos;

import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.governance.config.ConfigListener;
import org.springframework.util.CollectionUtils;

import com.alibaba.cloud.nacos.NacosConfigManager;
import com.alibaba.cloud.nacos.NacosConfigProperties;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.Listener;
import com.alibaba.nacos.api.exception.NacosException;

public class NacosConfigListener implements ConfigListener {

    // configId -> listeners
    private final Map<String, Set<NacosListener>> configIdListenerMap = new ConcurrentHashMap<>();
    // callback -> listener
    private final Map<ConfigCallback, NacosListener> callbackListenerMap = new ConcurrentHashMap<>();
    private final ConfigService configService;
    private final NacosConfigProperties nacosConfigProperties;
    private final NacosConfigGovernanceProperties nacosConfigGovernanceProperties;

    private long timeoutMillis = 3000L;
    private Executor executor;

    public NacosConfigListener(NacosConfigManager nacosConfigManager,
        NacosConfigGovernanceProperties nacosConfigGovernanceProperties) {
        this.configService = nacosConfigManager.getConfigService();
        this.nacosConfigProperties = nacosConfigManager.getNacosConfigProperties();
        this.nacosConfigGovernanceProperties = nacosConfigGovernanceProperties;
    }

    @Override
    public void subscribe(String configId, ConfigCallback callback) {
        try {
            NacosListener nacosListener = new NacosListener(callback);
            configService.addListener(configId, getGroup(), nacosListener);
            configIdListenerMap.computeIfAbsent(configId, k -> new HashSet<>());
            configIdListenerMap.get(configId).add(nacosListener);
            callbackListenerMap.putIfAbsent(callback, nacosListener);
        } catch (NacosException e) {
            // throw new IllegalStateException("subscribe failed", e);
            Loggers.ROUTE.error("Config subscribe failed, configId: " + configId, e);
        }
    }

    @Override
    public void unsubscribe(String configId, ConfigCallback callback) {
        Set<NacosListener> listeners = configIdListenerMap.get(configId);
        NacosListener listener = callbackListenerMap.get(callback);
        if (CollectionUtils.isEmpty(listeners) || listener == null || !listeners.remove(listener)) {
            Loggers.ROUTE.warn("Config unsubscribe failed, listener not exists, configId: " + configId);
            return;
        }
        configService.removeListener(configId, getGroup(), listener);
    }

    @Override
    public boolean publish(String configId, String config) {
        try {
            // type get from configId, not support in low version
            // TODO cas not support in low version
            return configService.publishConfig(configId, getGroup(), config);
        } catch (NacosException e) {
            // throw new IllegalStateException("publish failed", e);
            Loggers.ROUTE.error("Config publish failed, configId: " + configId + ", config: " + config, e);
            return false;
        }
    }

    @Override
    public String getConfig(String configId) {
        try {
            return configService.getConfig(configId, getGroup(), timeoutMillis);
        } catch (NacosException e) {
            // throw new IllegalStateException("get config failed", e);
            Loggers.ROUTE.error("Get config failed, configId: " + configId, e);
            return null;
        }
    }

    private String getGroup() {
        if (nacosConfigGovernanceProperties.isGroupIsolation()) {
            return nacosConfigProperties.getGroup();
        }
        return nacosConfigGovernanceProperties.getGlobalGroup();
    }

    public long getTimeoutMillis() {
        return timeoutMillis;
    }

    public void setTimeoutMillis(long timeoutMillis) {
        this.timeoutMillis = timeoutMillis;
    }

    public Executor getExecutor() {
        return executor;
    }

    public void setExecutor(Executor executor) {
        this.executor = executor;
    }

    private class NacosListener implements Listener {

        private final ConfigCallback callback;

        public NacosListener(ConfigCallback callback) {
            this.callback = callback;
        }

        @Override
        public Executor getExecutor() {
            return executor;
        }

        @Override
        public void receiveConfigInfo(String configInfo) {
            if (callback == null) {
                return;
            }
            callback.onConfigChanged(configInfo);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            NacosListener that = (NacosListener) o;
            return Objects.equals(callback, that.callback);
        }

        @Override
        public int hashCode() {
            return Objects.hash(callback);
        }
    }
}
