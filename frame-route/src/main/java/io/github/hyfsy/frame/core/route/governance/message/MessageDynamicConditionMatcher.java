
package io.github.hyfsy.frame.core.route.governance.message;

import io.github.hyfsy.frame.core.route.governance.DynamicConditionMatcher;

/**
 * 所有消息都不匹配的最后的硬编码兜底
 */
public interface MessageDynamicConditionMatcher extends DynamicConditionMatcher<Message> {

    /**
     * 消息过滤的额外条件，返回null或空字符串则拒绝
     * 
     * @return 扩展条件sql
     */
    String getExtConditionSql();
}
