
package io.github.hyfsy.frame.swh;

import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.csp.ahas.shaded.com.alibaba.nacos.api.NacosFactory;
import com.alibaba.csp.ahas.shaded.com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.csp.ahas.shaded.com.alibaba.nacos.api.exception.NacosException;

public class SwitchConfigInitializer {

    private static final Logger LOG = LoggerFactory.getLogger(SwitchConfigInitializer.class);
    private static final Map<String, SwitchConfigListener> listenerMap = new ConcurrentHashMap<>();

    private final String appName;
    private final TagProvider tagProvider;
    private final CompatibleSwitchProperties properties;

    private Properties nacoProperties;
    private ConfigService configService;
    private String group;
    private long timeout;

    public SwitchConfigInitializer(Properties nacoProperties, String appName, TagProvider tagProvider,
        CompatibleSwitchProperties properties) {
        this.nacoProperties = nacoProperties;
        this.appName = appName;
        this.tagProvider = tagProvider;
        this.properties = properties;
        this.group = nacoProperties.getProperty("group", "DEFAULT_GROUP");
        this.timeout = Long.parseLong(nacoProperties.getProperty("timeout", "6000"));
        try {
            this.configService = NacosFactory.createConfigService(nacoProperties);
        } catch (NacosException e) {
            throw new RuntimeException("nacos config service create failed", e);
        }
    }

    public void addListener() {
        listenerMap.computeIfAbsent(getCacheKey(appName, properties.getDataId(), group), k -> {
            SwitchConfigListener switchConfigListener = new SwitchConfigListener(appName, tagProvider, properties);
            try {
                configService.addListener(properties.getDataId(), group, switchConfigListener);
            } catch (NacosException e) {
                throw new RuntimeException(e);
            }
            return switchConfigListener;
        });
    }

    public void removeListener() {
        SwitchConfigListener switchConfigListener =
            listenerMap.remove(getCacheKey(appName, properties.getDataId(), group));
        if (switchConfigListener != null) {
            configService.removeListener(properties.getDataId(), group, switchConfigListener);
        }
    }

    public Map<String, String> getConfig() {
        try {
            String config = configService.getConfig(properties.getDataId(), group, timeout);
            SwitchConfigListener switchConfigListener = listenerMap.get(appName);
            if (switchConfigListener == null) {
                return Collections.emptyMap();
            }
            return switchConfigListener.parse(config);
        } catch (Throwable t) {
            LOG.warn("[getConfigByAppName] getConfigByDataId failed - appName={}, dataId={}", appName,
                properties.getDataId(), t);
            return Collections.emptyMap();
        }
    }

    private String getCacheKey(String appName, String dataId, String group) {
        return appName + "_" + dataId + "_" + group;
    }
}
