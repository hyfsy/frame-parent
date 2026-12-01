package io.github.hyfsy.frame.core.route.shadow.mq;

import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import io.github.hyfsy.frame.core.route.shadow.mq.rabbitmq.RabbitMQShadowConfiguration;
import io.github.hyfsy.frame.core.route.shadow.mq.rocketmq.RocketMQShadowConfiguration;
import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({RabbitMQShadowConfiguration.class, RocketMQShadowConfiguration.class})
public class MQShadowConfiguration {

    // TODO
    // 改变topic等信息会导致消息被污染，消费方拿到的数据都是影子数据
    // 推荐的做法是发送消息时添加影子标记，然后消费方针对影子标记决定那个消费者消费

    @Bean
    @ConditionalOnMissingBean
    public ShadowMQConfigsProxy shadowMQConfigsProxy(@SpringApplicationName String appName,
                                                       GovernanceConfigRepository governanceConfigRepository) {
        return new ShadowMQConfigsProxy(appName, governanceConfigRepository);
    }

}
