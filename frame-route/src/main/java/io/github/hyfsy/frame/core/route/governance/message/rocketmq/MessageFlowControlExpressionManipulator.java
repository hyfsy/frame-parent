
package io.github.hyfsy.frame.core.route.governance.message.rocketmq;

import io.github.hyfsy.frame.core.route.governance.message.FilterSide;
import org.apache.rocketmq.spring.annotation.SelectorType;

import org.springframework.util.StringUtils;

/**
 * 服务端过滤
 */
public class MessageFlowControlExpressionManipulator implements SelectorExpressionManipulator {

    private final RocketMQMessageFlowManager messageFlowManager;

    public MessageFlowControlExpressionManipulator(RocketMQMessageFlowManager messageFlowManager) {
        this.messageFlowManager = messageFlowManager;
    }

    @Override
    public Pair manipulate(Pair pair) {

        if (messageFlowManager.getMessageGrayConfig().getFilterSide() == FilterSide.CLIENT) {
            return pair;
        }

        String selectorExpression = pair.getSelectorExpression();
        boolean selectorExpressionNotEmpty = StringUtils.hasText(selectorExpression) && !"*".equals(selectorExpression);

        // 检查非法情况
        if (pair.getSelectorType() == SelectorType.TAG) {
            if (selectorExpressionNotEmpty) {
                throw new IllegalStateException("Not support tag selectorExpression");
            }
        }

        String conditionSql92 = messageFlowManager.serverFilterSql();

        if (selectorExpressionNotEmpty && StringUtils.hasText(conditionSql92)) {
            pair.setSelectorExpression(selectorExpression + " and (" + conditionSql92 + ")");
        } else if (StringUtils.hasText(conditionSql92)) {
            pair.setSelectorExpression(conditionSql92);
            pair.setSelectorType(SelectorType.SQL92);
        }

        return pair;
    }
}
