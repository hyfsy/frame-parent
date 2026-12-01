package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression;

public class EvalContext {
    private Object rootValue;
    private Object value;
    public EvalContext(Object value) {
        this.rootValue = value;
        this.value = value;
    }
    public EvalContext(EvalContext context, Object value) {
        this.rootValue = context.getRootValue();
        this.value = value;
    }

    public Object getRootValue() {
        return rootValue;
    }

    public Object getValue() {
        return value;
    }
}
