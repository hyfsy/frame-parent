package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.node;

import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.EvalContext;

public class NullLiteral implements Node {

    @Override
    public Object getValue(EvalContext context) {
        return null;
    }
}
