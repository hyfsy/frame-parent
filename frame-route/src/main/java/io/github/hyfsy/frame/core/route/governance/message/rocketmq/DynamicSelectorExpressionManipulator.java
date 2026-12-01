
package io.github.hyfsy.frame.core.route.governance.message.rocketmq;

import java.util.ArrayList;
import java.util.List;

import org.apache.rocketmq.spring.annotation.SelectorType;
import org.springframework.beans.factory.annotation.Autowired;

public class DynamicSelectorExpressionManipulator {

    @Autowired
    private List<SelectorExpressionManipulator> selectorExpressionManipulatorList = new ArrayList<>();

    public SelectorExpressionManipulator.Pair manipulate(SelectorType selectorType, String selectorExpression) {

        SelectorExpressionManipulator.Pair pair = new SelectorExpressionManipulator.Pair();
        pair.setSelectorType(selectorType);
        pair.setSelectorExpression(selectorExpression);

        for (SelectorExpressionManipulator selectorExpressionManipulator : selectorExpressionManipulatorList) {
            pair = selectorExpressionManipulator.manipulate(pair);
        }

        return pair;
    }
}
