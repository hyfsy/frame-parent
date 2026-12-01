
package io.github.hyfsy.frame.core.route.mock.script;

import io.github.hyfsy.frame.common.reflect.Reflect;

import java.util.HashMap;
import java.util.Map;

public class ScriptManager {

    private static final Map<String, ScriptEvaluator> scriptEvaluators = new HashMap<>();

    private static final ScriptManager INSTANCE = new ScriptManager();

    static {
        if (Reflect.exist("bsh.Interpreter")) {
            register(BshScriptEvaluatorRegistry.getInstance());
        }
        if (Reflect.exist("groovy.lang.GroovyShell")) {
            register(GroovyScriptEvaluatorRegistry.getInstance());
        }
    }

    public static ScriptManager getInstance() {
        return INSTANCE;
    }

    public ScriptEvaluator getScriptEvaluator(String type) {
        return scriptEvaluators.get(type);
    }

    public static void register(ScriptEvaluator scriptEvaluator) {
        scriptEvaluators.put(scriptEvaluator.getType(), scriptEvaluator);
    }

    private static class BshScriptEvaluatorRegistry {
        public static ScriptEvaluator getInstance() {
            return new BshScriptEvaluator();
        }
    }

    private static class GroovyScriptEvaluatorRegistry {
        public static ScriptEvaluator getInstance() {
            return new GroovyScriptEvaluator();
        }
    }
}
