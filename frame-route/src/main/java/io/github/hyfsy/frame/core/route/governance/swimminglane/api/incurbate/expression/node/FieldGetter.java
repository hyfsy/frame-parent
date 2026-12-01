package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.node;

import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.EvalContext;

public class FieldGetter implements Node {
    private String fieldName;

    public FieldGetter(String fieldName) {
        this.fieldName = fieldName;
    }

    @Override
    public Object getValue(EvalContext context) {
        return Reflect.on(context.getValue()).get(fieldName);
    }
}
