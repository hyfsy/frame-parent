package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.node;


import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.EvalContext;

public class StringLiteral implements Node {
    private String value;
    private boolean singleQuote;

    public StringLiteral(String value, boolean singleQuote) {
        this.value = value;
        this.singleQuote = singleQuote;
    }

    @Override
    public Object getValue(EvalContext context) {
        return value;
    }

    public boolean isSingleQuote() {
        return singleQuote;
    }
}
