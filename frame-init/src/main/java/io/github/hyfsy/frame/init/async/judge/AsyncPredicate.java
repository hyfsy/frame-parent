
package io.github.hyfsy.frame.init.async.judge;

import java.util.function.BiPredicate;

public interface AsyncPredicate extends BiPredicate<String, Object> {

    /**
     * 
     * @param s beanName
     * @param o bean
     * @return whether this bean needs async initialize
     */
    @Override
    boolean test(String s, Object o);

    /**
     * null indicate method setting
     */
    default Boolean matchValue() {
        return null;
    }
}
