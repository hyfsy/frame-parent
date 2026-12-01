
package io.github.hyfsy.frame.core.route.governance.message.rocketmq;

import org.apache.rocketmq.spring.annotation.SelectorType;

public interface SelectorExpressionManipulator {

    Pair manipulate(Pair pair);

    class Pair {

        private SelectorType selectorType;
        private String selectorExpression;

        public SelectorType getSelectorType() {
            return selectorType;
        }

        public void setSelectorType(SelectorType selectorType) {
            this.selectorType = selectorType;
        }

        public String getSelectorExpression() {
            return selectorExpression;
        }

        public void setSelectorExpression(String selectorExpression) {
            this.selectorExpression = selectorExpression;
        }
    }
}
