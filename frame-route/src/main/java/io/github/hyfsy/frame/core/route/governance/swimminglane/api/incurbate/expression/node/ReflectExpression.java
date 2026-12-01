package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.node;

import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.EvalContext;

public class ReflectExpression implements Node {
    private Node reflect;
    private Node chooser;
    private Node next;

    public ReflectExpression(Node reflect, Node chooser, Node next) {
        this.reflect = reflect;
        this.chooser = chooser;
        this.next = next;
    }

    @Override
    public Object getValue(EvalContext context) {
        Object value = reflect.getValue(context);
        if (chooser != null) {
            value = chooser.getValue(new EvalContext(context, value));
        }
        if (next != null) {
            value = next.getValue(new EvalContext(context, value));
        }
        return value;
    }
}
