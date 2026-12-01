
package io.github.hyfsy.frame.core.route.governance.message;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.context.ApplicationListener;

import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfig;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigChangedEvent;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;

/**
 * 添加自动刷新
 */
public class MessageGrayConfigRefreshSupporter
    implements ApplicationListener<GovernanceConfigChangedEvent>, ApplicationEventPublisherAware {

    @SpringApplicationName
    private String appName;

    private ApplicationEventPublisher publisher;

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.publisher = applicationEventPublisher;
    }

    @Override
    public void onApplicationEvent(GovernanceConfigChangedEvent event) {
        GovernanceConfig governanceConfig = event.getGovernanceConfig();
        MessageGrayConfig messageGrayConfig = GovernanceConfigHelper.getMessageGrayConfig(governanceConfig, appName);
        publisher.publishEvent(new MessageGrayConfigChangedEvent(this, messageGrayConfig));
    }
}
