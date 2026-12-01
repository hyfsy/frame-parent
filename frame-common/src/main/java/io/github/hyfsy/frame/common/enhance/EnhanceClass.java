
package io.github.hyfsy.frame.common.enhance;

import java.util.ArrayList;
import java.util.List;

public class EnhanceClass {

    private final String className;
    private List<EnhanceMethod> enhanceMethods = new ArrayList<>();

    public EnhanceClass(Class<?> clazz) {
        this(clazz.getName());
    }

    public EnhanceClass(String className) {
        this.className = className;
    }

    public String getClassName() {
        return className;
    }

    public void setEnhanceMethods(List<EnhanceMethod> enhanceMethods) {
        this.enhanceMethods = enhanceMethods;
    }

    public List<EnhanceMethod> getEnhanceMethods() {
        return enhanceMethods;
    }

    public EnhanceClass addEnhanceMethod(EnhanceMethod enhanceMethod) {
        enhanceMethods.add(enhanceMethod);
        return this;
    }

    public EnhanceClass addEnhanceMethod(String name, EnhanceBehavior enhanceBehavior, Class<?>... argumentTypes) {
        EnhanceMethod enhanceMethod = new EnhanceMethod();
        enhanceMethod.setName(name);
        enhanceMethod.setArgumentTypeNames(argumentTypes);
        enhanceMethod.addEnhanceBehavior(enhanceBehavior);
        enhanceMethods.add(enhanceMethod);
        return this;
    }

    public EnhanceClass addEnhanceMethod(String name, EnhanceBehavior enhanceBehavior, String... argumentTypes) {
        EnhanceMethod enhanceMethod = new EnhanceMethod();
        enhanceMethod.setName(name);
        enhanceMethod.setArgumentTypeNames(argumentTypes);
        enhanceMethod.addEnhanceBehavior(enhanceBehavior);
        enhanceMethods.add(enhanceMethod);
        return this;
    }

    public EnhanceClass addEnhanceMethod(String name, EnhanceBehavior enhanceBehavior) {
        EnhanceMethod enhanceMethod = new EnhanceMethod();
        enhanceMethod.setName(name);
        enhanceMethod.setArgumentTypeNames((String[]) null);
        enhanceMethod.addEnhanceBehavior(enhanceBehavior);
        enhanceMethods.add(enhanceMethod);
        return this;
    }

    public EnhanceClass addEnhanceMethods(EnhanceBehavior enhanceBehavior, String... methodNames) {
        for (String methodName : methodNames) {
            EnhanceMethod enhanceMethod = new EnhanceMethod();
            enhanceMethod.setName(methodName);
            enhanceMethod.setArgumentTypeNames((String[]) null);
            enhanceMethod.addEnhanceBehavior(enhanceBehavior);
            enhanceMethods.add(enhanceMethod);
        }
        return this;
    }

    @Override
    public String toString() {
        return className;
    }
}
