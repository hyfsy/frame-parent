
package io.github.hyfsy.frame.common.enhance;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EnhanceMethod {

    // 无需参数类型匹配
    public static final String STATIC_INITIALIZER = "<clinit>";
    // TODO 不支持参数类型匹配
    public static final String CONSTRUCTOR = "<init>";

    private String name;
    // null表示不匹配类型，空表示匹配无参
    private String[] argumentTypeNames;
    private List<EnhanceBehavior> enhanceBehaviors = new ArrayList<>();

    public String getName() {
        return name;
    }

    public EnhanceMethod setName(String name) {
        this.name = name;
        return this;
    }

    public String[] getArgumentTypeNames() {
        return argumentTypeNames;
    }

    public EnhanceMethod setArgumentTypeNames(Class<?>... argumentTypes) {
        if (argumentTypes == null) {
            this.argumentTypeNames = null;
        }
        else {
            this.argumentTypeNames = Arrays.stream(argumentTypes).map(Class::getName).toArray(String[]::new);
        }
        return this;
    }

    public EnhanceMethod setArgumentTypeNames(String... argumentTypeNames) {
        this.argumentTypeNames = argumentTypeNames;
        return this;
    }

    public List<EnhanceBehavior> getEnhanceBehaviors() {
        return enhanceBehaviors;
    }

    public EnhanceMethod setEnhanceBehaviors(List<EnhanceBehavior> enhanceBehaviors) {
        this.enhanceBehaviors = enhanceBehaviors;
        return this;
    }

    public EnhanceMethod addEnhanceBehavior(EnhanceBehavior enhanceBehavior) {
        enhanceBehaviors.add(enhanceBehavior);
        return this;
    }

    @Override
    public String toString() {
        String argTypes;
        if (argumentTypeNames == null) {
            argTypes = "*";
        }
        else if (argumentTypeNames.length == 0) {
            argTypes = "";
        }
        else {
            String typeString = Arrays.toString(argumentTypeNames);
            argTypes = typeString.substring(1, typeString.length() - 1);
        }
        return name + "(" + argTypes + ")";
    }
}
