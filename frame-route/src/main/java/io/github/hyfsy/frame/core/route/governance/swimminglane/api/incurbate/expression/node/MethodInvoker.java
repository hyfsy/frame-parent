package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.node;

import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.expression.EvalContext;

import java.util.List;

public class MethodInvoker implements Node {

    private String methodName;
    private List<Node> arguments;

    public MethodInvoker(String methodName, List<Node> arguments) {
        this.methodName = methodName;
        this.arguments = arguments;
    }

    @Override
    public Object getValue(EvalContext context) {
        Object[] parameters = new Object[arguments.size()];
        for (int i = 0; i < arguments.size(); i++) {
            Node argument = arguments.get(i);
            parameters[i] = argument.getValue(context);
        }
        return Reflect.on(context.getValue()).call(methodName, parameters).get();
    }
}
