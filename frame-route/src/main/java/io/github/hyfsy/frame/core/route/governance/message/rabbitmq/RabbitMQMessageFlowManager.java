
package io.github.hyfsy.frame.core.route.governance.message.rabbitmq;

import java.util.List;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.governance.message.MessageGrayConfig;
import org.springframework.amqp.core.Message;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.governance.DynamicConditionMatcher;

public class RabbitMQMessageFlowManager {

    private final ServiceMetadata                                          serviceMetadata;
    private       MessageGrayConfig                                      messageGrayConfig;
    private       DynamicConditionMatcher<
            io.github.hyfsy.frame.core.route.governance.message.Message> messageConditionMatcher;

    public RabbitMQMessageFlowManager(ServiceMetadata serviceMetadata) {
        this.serviceMetadata = serviceMetadata;
    }

    public boolean clientFilter(Message message) {
        String localTag = serviceMetadata.getMetadata(RouteConstant.TAG);
        if (StringUtils.hasText(localTag)) {
            return tagClientFilter(message, localTag);
        } else {
            return baseClientFilter(message);
        }
    }

    private boolean tagClientFilter(Message message, String localTag) {

        // 1、非基线消息（不可消费）
        // 2、无tag消息（不可消费）
        String tag = (String)message.getMessageProperties().getHeaders().get(RouteConstant.TAG);
        if (tag == null) {
            return false;
        }

        // 3、tag匹配本地
        if (localTag.equals(tag)) {
            return true;
        }

        // 4、后门提供硬编码能力
        if (messageConditionMatcher != null) {
            boolean match = messageConditionMatcher.match(new RabbitMQMessage(message));
            if (match) {
                return true;
            }
        }

        return false;
    }

    private boolean baseClientFilter(Message message) {

        // 1、基线消息（可消费）
        String tag = (String)message.getMessageProperties().getHeaders().get(RouteConstant.TAG);
        if (tag == null) {
            return true;
        }

        // 2、非基线消息有消费者（看是否为忽略的tag）
        List<String> ignoredTags = messageGrayConfig.getIgnoredTags();
        boolean ignored = !CollectionUtils.isEmpty(ignoredTags) && ignoredTags.contains(tag);
        if (ignored) {
            return false;
        }

        // 3、非基线消息但无消费者（判断可消费）
        // 还需要这一层判断，即使没被忽略tag也不能随意的消费，比如：tag太多不想配置的情况
        // 此处拦截需要指定配置启用此功能才能消费，防止错误的操作
        boolean hasNoConsumer = messageGrayConfig.isConsumeNonBaselineMessage();
        // hasNoConsumer = getConsumerInfoFromBroker(tag) == null; // 动态不可控，暂时不实现，如灰度消费者宕机直接走base的异常情况
        if (hasNoConsumer) {
            return true;
        }

        // 4、后门提供硬编码能力
        if (messageConditionMatcher != null) {
            boolean match = messageConditionMatcher.match(new RabbitMQMessage(message));
            if (match) {
                return true;
            }
        }

        return false;
    }

    public MessageGrayConfig getMessageGrayConfig() {
        return messageGrayConfig;
    }

    public void setMessageGrayConfig(MessageGrayConfig messageGrayConfig) {
        this.messageGrayConfig = messageGrayConfig;
    }

    public DynamicConditionMatcher<io.github.hyfsy.frame.core.route.governance.message.Message>
        getMessageConditionMatcher() {
        return messageConditionMatcher;
    }

    public void setMessageConditionMatcher(DynamicConditionMatcher<
            io.github.hyfsy.frame.core.route.governance.message.Message> messageConditionMatcher) {
        this.messageConditionMatcher = messageConditionMatcher;
    }
}
