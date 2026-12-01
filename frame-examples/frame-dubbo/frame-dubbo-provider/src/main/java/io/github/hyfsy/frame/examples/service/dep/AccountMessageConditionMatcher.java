
package io.github.hyfsy.frame.examples.service.dep;

import java.util.stream.Collectors;

import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.governance.message.Message;
import io.github.hyfsy.frame.core.route.governance.message.MessageDynamicConditionMatcher;

/**
 * 自定义与本地account匹配的消息
 */
public class AccountMessageConditionMatcher implements MessageDynamicConditionMatcher {

    private final ServiceMetadata serviceMetadata;

    public AccountMessageConditionMatcher(ServiceMetadata serviceMetadata) {
        this.serviceMetadata = serviceMetadata;
    }

    @Override
    public boolean match(Message message) {
        String tag = message.getHeader(RouteConstant.TAG);
        String accounts = serviceMetadata.getMetadata(AccountRouteConstant.METADATA_KEY_ACCOUNT);
        return StringUtils.commaDelimitedListToSet(accounts).contains(tag);
    }

    @Override
    public String getExtConditionSql() {
        // 没有account，表示没有兜底的允许条件，拒绝
        String accounts = serviceMetadata.getMetadata(AccountRouteConstant.METADATA_KEY_ACCOUNT);
        if (!StringUtils.hasText(accounts)) {
            return null;
        }
        String inCondition = StringUtils.commaDelimitedListToSet(accounts).stream().map(a -> "'" + a + "'")
            .collect(Collectors.joining(","));
        return RouteConstant.TAG + " is not null and " + RouteConstant.TAG + " in (" + inCondition + ")";
    }
}
