
package io.github.hyfsy.frame.core.route.governance;

import io.github.hyfsy.frame.core.route.governance.config.ConfigListener;
import io.github.hyfsy.frame.core.route.governance.config.ConfigParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;

import java.util.Objects;

public class DefaultGovernanceConfigRepository
    implements GovernanceConfigRepository, ApplicationEventPublisherAware, InitializingBean, DisposableBean {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultGovernanceConfigRepository.class);

    private final GovernanceProperties governanceProperties;
    private final ConfigListener       configListener;
    private final ConfigParser         configParser;

    private ApplicationEventPublisher publisher;

    private volatile GovernanceConfig governanceConfig;
    private volatile String oldConfig;

    private final ConfigListener.ConfigCallback callback = new ConfigListener.ConfigCallback() {
        @Override
        public void onConfigChanged(String config) {
            setGovernanceConfig(config, true);
        }
    };

    public DefaultGovernanceConfigRepository(GovernanceProperties governanceProperties, ConfigListener configListener,
        ConfigParser configParser) {
        this.governanceProperties = governanceProperties;
        this.configListener = configListener;
        this.configParser = configParser;
    }

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.publisher = applicationEventPublisher;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        initGovernanceConfigSubscriber();
    }

    @Override
    public void destroy() throws Exception {
        configListener.unsubscribe(governanceProperties.getConfig().getId(), callback);
    }

    @Override
    public GovernanceConfig getGovernanceConfig() {
        // TODO 提供clone的能力，防止暴露出去的对象被并发更改
        return governanceConfig;
    }

    @Override
    public boolean saveGovernanceConfig(GovernanceConfig governanceConfig) {
        String config = configParser.parse(governanceConfig);
        boolean changed = setGovernanceConfig(config, true);
        if (!changed) {
            return true;
        }

        boolean published = configListener.publish(governanceProperties.getConfig().getId(), config);
        if (!published) {
            LOG.warn("publish config content failed, configId: {}, content: {}",
                governanceProperties.getConfig().getId(), config);
        }

        return published;
    }

    private void initGovernanceConfigSubscriber() {
        configListener.subscribe(governanceProperties.getConfig().getId(), callback);
        // init
        String config = configListener.getConfig(governanceProperties.getConfig().getId());
        setGovernanceConfig(config, false);
    }

    private boolean setGovernanceConfig(String config, boolean publishEvent) {
        if (Objects.equals(oldConfig, config)) {
            return false;
        }
        this.oldConfig = config;
        GovernanceConfig governanceConfig = configParser.parse(config);
        // oldConfig null & config "" -> governanceConfig == this.governanceConfig
        if (governanceConfig == this.governanceConfig) {
            return false;
        }
        this.governanceConfig = governanceConfig;
        if (publishEvent) {
            publisher.publishEvent(new GovernanceConfigChangedEvent(this, governanceConfig));
        }
        return true;
    }
}
