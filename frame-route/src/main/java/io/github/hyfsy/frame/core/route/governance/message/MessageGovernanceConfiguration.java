
package io.github.hyfsy.frame.core.route.governance.message;

import io.github.hyfsy.frame.core.route.governance.message.rabbitmq.RabbitMQGovernanceConfiguration;
import io.github.hyfsy.frame.core.route.governance.message.rocketmq.RocketMQGovernanceConfiguration;
import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({RocketMQGovernanceConfiguration.class, RabbitMQGovernanceConfiguration.class})
public class MessageGovernanceConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MessageGrayConfig messageGrayConfig(@SpringApplicationName String appName,
        GovernanceConfigRepository governanceConfigRepository) {
        return new MessageGrayConfigProxy(appName, governanceConfigRepository);
    }

    @Bean
    @ConditionalOnMissingBean
    public MessageGrayConfigRefreshSupporter messageGrayConfigRefreshSupporter2() {
        return new MessageGrayConfigRefreshSupporter();
    }
}
