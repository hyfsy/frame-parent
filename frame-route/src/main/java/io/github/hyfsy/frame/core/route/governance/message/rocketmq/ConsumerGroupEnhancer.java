
package io.github.hyfsy.frame.core.route.governance.message.rocketmq;

import java.lang.reflect.AnnotatedElement;
import java.util.Map;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.ServiceMetadata;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListenerBeanPostProcessor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.util.StringUtils;

public class ConsumerGroupEnhancer implements RocketMQMessageListenerBeanPostProcessor.AnnotationEnhancer {

    private final ObjectProvider<ServiceMetadata> serviceMetadata;

    private final ObjectProvider<RocketMQMessageFlowManager> messageFlowManager;

    public ConsumerGroupEnhancer(ObjectProvider<ServiceMetadata> serviceMetadata,
        ObjectProvider<RocketMQMessageFlowManager> messageFlowManager) {
        this.serviceMetadata = serviceMetadata;
        this.messageFlowManager = messageFlowManager;
    }

    @Override
    public Map<String, Object> apply(Map<String, Object> properties, AnnotatedElement annotatedElement) {

        RocketMQMessageFlowManager messageFlowManagerV = messageFlowManager.getIfAvailable();
        if (messageFlowManagerV == null) {
            return properties;
        }
        if (!messageFlowManagerV.getMessageGrayConfig().isEnabled()) {
            return properties;
        }

        ServiceMetadata serviceMetadataV = this.serviceMetadata.getIfAvailable();
        if (serviceMetadataV == null) {
            return properties;
        }

        // 对于基线服务，即使启用也忽略
        String tag = serviceMetadataV.getMetadata(RouteConstant.TAG);
        if (!StringUtils.hasText(tag)) {
            return properties;
        }

        String consumerGroupPrefix = messageFlowManagerV.getConsumerGroupPrefix();
        // 修改消费组为自定义组
        String consumerGroup = (String)properties.get("consumerGroup");
        properties.put("consumerGroup", consumerGroupPrefix + "%" + consumerGroup);

        return properties;
    }
}
