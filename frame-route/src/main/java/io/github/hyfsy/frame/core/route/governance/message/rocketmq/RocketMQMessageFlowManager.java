
package io.github.hyfsy.frame.core.route.governance.message.rocketmq;

import java.util.List;
import java.util.stream.Collectors;

import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.governance.DynamicConditionMatcher;
import io.github.hyfsy.frame.core.route.governance.message.Message;
import io.github.hyfsy.frame.core.route.governance.message.MessageDynamicConditionMatcher;
import io.github.hyfsy.frame.core.route.governance.message.MessageGrayConfig;

// 1、基线客户端过滤（本地无tag）
// 消息不存在tag，接收
// 消息存在tag且在ignore里，拒绝
// 消息存在tag且不在ignore里且允许基线消费，接收
// 消息存在tag且不在ignore里且不允许基线消费且本地用户表里支持消费该消息，接收
// 其他，拒绝
// 2、基线服务端过滤（本地无tag，支持动态订阅）
// 消息不存在tag，接收
// 消息存在tag且在ignore里，拒绝
// 消息存在tag且不在ignore里且允许基线消费，接收
// 消息存在tag且不在ignore里且不允许基线消费且本地用户表里支持消费该消息，接收
// 其他，拒绝
// tag is null or (tag not in ('ignored1', 'ignored2') and (consumeNonBaselineMessage or !consumeNonBaselineMessage and
// tag in ('account1', 'account')))
// 3、灰度客户端过滤（本地有tag）
// 消息存在tag且匹配本地tag，接收
// 其他，拒绝
// 4、灰度服务端过滤（本地有tag，支持动态订阅）
// 消息存在tag且匹配本地tag，接收
// 其他，拒绝
// tag is not null and tag = 'localTag'

/**
 *
 */
public class RocketMQMessageFlowManager {

    public static final String CONSUMER_GROUP_PREFIX = "message.consumerGroupPrefix";
    public static final String DEFAULT_CONSUMER_GROUP_PREFIX = RouteConstant.TAG_GRAY;

    private static final String SHORT_CIRCUIT_SQL = "(1 <> 1)";

    private final ServiceMetadata serviceMetadata;
    private MessageGrayConfig messageGrayConfig;
    private DynamicConditionMatcher<Message> messageConditionMatcher;

    public RocketMQMessageFlowManager(ServiceMetadata serviceMetadata) {
        this.serviceMetadata = serviceMetadata;
    }

    public String getConsumerGroupPrefix() {
        String consumerGroupPrefix = serviceMetadata.getMetadata(CONSUMER_GROUP_PREFIX);
        if (!StringUtils.hasText(consumerGroupPrefix)) {
            consumerGroupPrefix = DEFAULT_CONSUMER_GROUP_PREFIX;
        }
        return consumerGroupPrefix;
    }

    public boolean clientFilter(MessageExt message) {
        String localTag = serviceMetadata.getMetadata(RouteConstant.TAG);
        if (StringUtils.hasText(localTag)) {
            return tagClientFilter(message, localTag);
        } else {
            return baseClientFilter(message);
        }
    }

    private boolean tagClientFilter(MessageExt message, String localTag) {

        // 1、非基线消息（不可消费）
        // 2、无tag消息（不可消费）
        String tag = message.getUserProperty(RouteConstant.TAG);
        if (tag == null) {
            return false;
        }

        // 3、tag匹配本地
        if (localTag.equals(tag)) {
            return true;
        }

        // 4、后门提供硬编码能力
        if (messageConditionMatcher != null) {
            boolean match = messageConditionMatcher.match(new RocketMQMessage(message));
            if (match) {
                return true;
            }
        }

        return false;
    }

    private boolean baseClientFilter(MessageExt message) {

        // 1、基线消息（可消费）
        String tag = message.getUserProperty(RouteConstant.TAG);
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
            boolean match = messageConditionMatcher.match(new RocketMQMessage(message));
            if (match) {
                return true;
            }
        }

        return false;
    }

    // https://rocketmq.apache.org/docs/featureBehavior/07messagefilter/
    public String serverFilterSql() {
        String localTag = serviceMetadata.getMetadata(RouteConstant.TAG);
        if (StringUtils.hasText(localTag)) {
            return tagServerFilterSql(localTag);
        } else {
            return baseServerFilterSql();
        }
    }

    private String tagServerFilterSql(String localTag) {
        String defaultSql = RouteConstant.TAG + " is not null and " + RouteConstant.TAG + " = '" + localTag + "'";

        // 非基线消费且没有值，则拒绝
        String extConditionSql = "";
        if (messageConditionMatcher instanceof MessageDynamicConditionMatcher) {
            extConditionSql = ((MessageDynamicConditionMatcher)messageConditionMatcher).getExtConditionSql();
        }
        if (StringUtils.hasText(extConditionSql)) {
            defaultSql = "(" + defaultSql + ") or (" + extConditionSql + ")";
        }
        return defaultSql;
    }

    private String baseServerFilterSql() {

        // tag is null or (tag not in ('ignored1', 'ignored2') and (consumeNonBaselineMessage or
        // !consumeNonBaselineMessage and tag in ('account1', 'account')))

        List<String> ignoredTags = getMessageGrayConfig().getIgnoredTags();
        boolean consumeNonBaselineMessage = getMessageGrayConfig().isConsumeNonBaselineMessage();

        // 非基线消费且没有值，则拒绝
        String extConditionSql = "";
        if (messageConditionMatcher instanceof MessageDynamicConditionMatcher) {
            extConditionSql = ((MessageDynamicConditionMatcher)messageConditionMatcher).getExtConditionSql();
        }

        String consumeNonBaselineSql = consumeNonBaselineMessage ? ""
            : (StringUtils.hasText(extConditionSql) ? "(" + extConditionSql + ")" : SHORT_CIRCUIT_SQL /* 默认拒绝 */ );

        String ignoredTagsSql = CollectionUtils.isEmpty(ignoredTags) ? "" : RouteConstant.TAG + " not in ("
            + ignoredTags.stream().map(t -> "'" + t + "'").collect(Collectors.joining(",")) + ")";

        String checkTagSql;
        // short circuit
        if (SHORT_CIRCUIT_SQL.equals(consumeNonBaselineSql)) {
            checkTagSql = "";
        } else if (StringUtils.hasText(ignoredTagsSql) && StringUtils.hasText(consumeNonBaselineSql)) {
            checkTagSql = ignoredTagsSql + " and " + consumeNonBaselineSql;
        } else {
            checkTagSql = ignoredTagsSql + consumeNonBaselineSql;
        }

        String filterSql = RouteConstant.TAG + " is null";
        if (StringUtils.hasText(checkTagSql)) {
            filterSql = "(" + filterSql + ") or (" + checkTagSql + ")";
        }

        return filterSql;
    }

    public MessageGrayConfig getMessageGrayConfig() {
        return messageGrayConfig;
    }

    public void setMessageGrayConfig(MessageGrayConfig messageGrayConfig) {
        this.messageGrayConfig = messageGrayConfig;
    }

    public DynamicConditionMatcher<Message> getMessageConditionMatcher() {
        return messageConditionMatcher;
    }

    public void setMessageConditionMatcher(DynamicConditionMatcher<Message> messageConditionMatcher) {
        this.messageConditionMatcher = messageConditionMatcher;
    }
}
