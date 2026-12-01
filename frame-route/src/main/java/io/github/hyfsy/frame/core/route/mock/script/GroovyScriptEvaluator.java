package io.github.hyfsy.frame.core.route.mock.script;

import groovy.lang.Binding;
import groovy.lang.GroovyShell;
import org.codehaus.groovy.control.CompilerConfiguration;

import java.util.Map;

public class GroovyScriptEvaluator implements ScriptEvaluator {

    private static final CompilerConfiguration compilerConfiguration = new CompilerConfiguration();

    @Override
    public String getType() {
        return "groovy";
    }

    @Override
    public Object evaluate(ClassLoader classLoader, String codeScript, Map<String, Object> arguments) {
        try {
            GroovyShell groovyShell = new GroovyShell(classLoader, new Binding(arguments), compilerConfiguration);
            return groovyShell.evaluate(codeScript);
        } catch (Exception e) {
            throw new RuntimeException("Failed to execute BeanShell script: " + codeScript, e);
        }
    }
}
