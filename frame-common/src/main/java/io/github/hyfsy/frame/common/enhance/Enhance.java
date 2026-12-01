
package io.github.hyfsy.frame.common.enhance;

import java.util.*;

public class Enhance {

    private final List<EnhanceClass> enhanceClasses = new ArrayList<>();

    public List<EnhanceClass> getEnhanceClasses() {
        return enhanceClasses;
    }

    public Enhance addEnhanceClass(EnhanceClass enhanceClass) {
        enhanceClasses.add(enhanceClass);
        return this;
    }

}
