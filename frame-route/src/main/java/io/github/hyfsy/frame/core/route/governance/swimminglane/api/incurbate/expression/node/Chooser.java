package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.node;

import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.EvalContext;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Map;

public class Chooser implements Node {
    private Node expression;

    public Chooser(Node expression) {
        this.expression = expression;
    }

    @Override
    public Object getValue(EvalContext context) {
        Object value = context.getValue();
        Object index = expression.getValue(context);
        if (value instanceof Collection) {
            if (index instanceof Number) {
                int idx = ((Number) index).intValue();
                int i = 0;
                for (Object o : ((Collection<?>) value)) {
                    if (idx == i) {
                        return o;
                    }
                    i++;
                }
                throw new IndexOutOfBoundsException(String.valueOf(idx));
            }
            throw new IllegalStateException("index not java.lang.Number: " + index);
        }
        else if (value.getClass().isArray()) {
            if (index instanceof Number) {
                int idx = ((Number) index).intValue();
                return Array.get(value, idx);
            }
            throw new IllegalStateException("index not java.lang.Number: " + index);
        }
        else if (value instanceof Map) {
            return ((Map<?, ?>) value).get(index);
        }
        throw new IllegalStateException("value not java.util.Map or java.util.Collection or array: " + value);
    }
}
