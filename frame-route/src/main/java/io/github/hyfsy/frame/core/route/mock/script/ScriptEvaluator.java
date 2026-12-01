package io.github.hyfsy.frame.core.route.mock.script;

import java.util.Map;

public interface ScriptEvaluator {
    String getType();
    Object evaluate(ClassLoader classLoader, String codeScript, Map<String, Object> arguments);
}
