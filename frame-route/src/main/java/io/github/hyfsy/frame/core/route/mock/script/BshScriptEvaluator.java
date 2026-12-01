
package io.github.hyfsy.frame.core.route.mock.script;

import bsh.Interpreter;
import bsh.NameSpace;
import io.github.hyfsy.frame.common.reflect.Reflect;

import java.util.Map;

public class BshScriptEvaluator implements ScriptEvaluator {

    private static final Interpreter interpreter = new Interpreter();

    @Override
    public String getType() {
        return "bsh";
    }

    @Override
    public Object evaluate(ClassLoader classLoader, String codeScript, Map<String, Object> arguments) {
        try {
            NameSpace nameSpace = new NameSpace(interpreter.getNameSpace(), String.valueOf(Thread.currentThread().getId()));
            // 非必要不刷新ClassLoader
            ClassLoader externalClassLoader = Reflect.on(interpreter.getClassManager()).get("externalClassLoader");
            if (externalClassLoader != classLoader) {
                interpreter.setClassLoader(classLoader);
            }
            if (arguments != null) {
                for (Map.Entry<String, Object> entry : arguments.entrySet()) {
                    nameSpace.setVariable(entry.getKey(), entry.getValue(), false);
                }
            }
            return interpreter.eval(codeScript, nameSpace);
        } catch (Exception e) {
            throw new RuntimeException("Failed to execute BeanShell script: " + codeScript, e);
        }
    }
}
