package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.node;

import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.EvalContext;

public class IntegerLiteral implements Node {
    private String value;

    public IntegerLiteral(String value) {
        this.value = value;
    }

    @Override
    public Object getValue(EvalContext context) {
        return Integer.parseInt(value);
    }
}
