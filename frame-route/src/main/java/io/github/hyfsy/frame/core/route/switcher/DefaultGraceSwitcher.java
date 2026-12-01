
package io.github.hyfsy.frame.core.route.switcher;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ClassUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

public class DefaultGraceSwitcher implements GraceSwitcher {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultGraceSwitcher.class);

    private final Map<String, CustomSwitchProvider> customSwitchProviders = new ConcurrentHashMap<>();

    @Autowired
    private SwitcherConfigs switcherConfigs;
    @Autowired
    private RequestContextProvider requestContextProvider;
    @Autowired(required = false)
    private SwitchTagProvider switchTagProvider;
    @Autowired(required = false)
    private SwitchUserProvider switchUserProvider;
    @Autowired(required = false)
    private CustomSwitchProvider customSwitchProvider;

    @PostConstruct
    public void init() {
        if (switchTagProvider == null) {
            switchTagProvider = new DefaultSwitchTagProvider();
        }
        if (switchUserProvider == null) {
            switchUserProvider = new DefaultSwitchUserProvider(requestContextProvider);
        }
    }

    @Override
    public boolean isEnabled(String key) {
        SwitcherConfigs.SwitchConfig config = switcherConfigs.getConfig(key);
        if (config != null) {
            // 指定启用
            if (config.isEnabled()) {
                return true;
            }
            if (supportTag(config)) {
                return true;
            }
            if (supportUser(config)) {
                return true;
            }
            if (supportCustomClass(config)) {
                return true;
            }
        }
        // 全局兜底
        if (customSwitchProvider != null && customSwitchProvider.isEnabled(key)) {
            return true;
        }
        return false; // 默认拒绝
    }

    private boolean supportTag(SwitcherConfigs.SwitchConfig config) {
        List<String> supportTags = config.getTags();
        if (!CollectionUtils.isEmpty(supportTags)) {
            List<String> currentTags = switchTagProvider.getCurrentTags();
            if (!CollectionUtils.isEmpty(currentTags)) {
                for (String currentTag : currentTags) {
                    if (supportTags.contains(currentTag)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean supportUser(SwitcherConfigs.SwitchConfig config) {
        List<String> supportUsers = config.getUsers();
        if (!CollectionUtils.isEmpty(supportUsers)) {
            List<String> currentUsers = switchUserProvider.getCurrentUsers();
            if (!CollectionUtils.isEmpty(currentUsers)) {
                for (String currentUser : currentUsers) {
                    if (supportUsers.contains(currentUser)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean supportCustomClass(SwitcherConfigs.SwitchConfig config) {
        String customClass = config.getCustomClass();
        if (StringUtils.hasText(customClass)) {
            CustomSwitchProvider customSwitchProvider = customSwitchProviders.get(customClass);
            if (customSwitchProvider == null) {
                try {
                    Object o = BeanUtils.instantiateClass(ClassUtils.forName(customClass, getClass().getClassLoader()));
                    if (!(o instanceof CustomSwitchProvider)) {
                        throw new IllegalArgumentException(customClass + " not a CustomSwitchProvider instance");
                    }
                    customSwitchProvider = (CustomSwitchProvider)o;
                    customSwitchProviders.put(customClass, customSwitchProvider);
                } catch (Exception e) {
                    LOG.warn("customClass instance failed", e);
                }
            }
            if (customSwitchProvider != null) {
                if (customSwitchProvider.isEnabled(config.getKey())) {
                    return true;
                }
            }
        }
        return false;
    }
}
