
package io.github.hyfsy.frame.core.route.governance.message.rocketmq;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.apache.rocketmq.common.message.MessageConst;
import org.apache.rocketmq.spring.annotation.SelectorType;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.governance.message.FilterSide;

/**
 * 服务端过滤
 */
public class TagToExpressionManipulator implements SelectorExpressionManipulator {

    private final RocketMQMessageFlowManager messageFlowManager;

    public TagToExpressionManipulator(RocketMQMessageFlowManager messageFlowManager) {
        this.messageFlowManager = messageFlowManager;
    }

    @Override
    public Pair manipulate(Pair pair) {

        if (messageFlowManager.getMessageGrayConfig().getFilterSide() == FilterSide.CLIENT) {
            return pair;
        }

        if (pair.getSelectorType() == SelectorType.TAG) {

            String selectorExpression = pair.getSelectorExpression();

            boolean selectorExpressionNotEmpty =
                StringUtils.hasText(selectorExpression) && !"*".equals(selectorExpression);

            if (selectorExpressionNotEmpty) {
                String[] tags = selectorExpression.split("\\|\\|");
                String tagExpression = Arrays.stream(tags).map(t -> "'" + t + "'").collect(Collectors.joining(", "));
                selectorExpression = "(" + MessageConst.PROPERTY_TAGS + " is not null and " + MessageConst.PROPERTY_TAGS + " in (" + tagExpression + "))";
                pair.setSelectorExpression(selectorExpression);
                pair.setSelectorType(SelectorType.SQL92);
            }
        }

        return pair;
    }
}
