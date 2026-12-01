package io.github.hyfsy.frame.core.route.mock;

import java.util.List;

public class MockConfig {

    private boolean enabled;
    private String className;
    private String methodName;
    private List<String> argumentTypes;
    private String codeScript;
    private String codeScriptType = "bsh";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public List<String> getArgumentTypes() {
        return argumentTypes;
    }

    public void setArgumentTypes(List<String> argumentTypes) {
        this.argumentTypes = argumentTypes;
    }

    public String getCodeScript() {
        return codeScript;
    }

    public void setCodeScript(String codeScript) {
        this.codeScript = codeScript;
    }

    public String getCodeScriptType() {
        return codeScriptType;
    }

    public void setCodeScriptType(String codeScriptType) {
        this.codeScriptType = codeScriptType;
    }

    public String getKey() {
        return className + "." + methodName + "." + argumentTypes;
    }
}
