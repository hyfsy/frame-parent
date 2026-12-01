
package io.github.hyfsy.frame.core.route.shadow.mq;

import io.github.hyfsy.frame.common.enhance.EnhanceBehavior;
import io.github.hyfsy.frame.common.enhance.Invocation;
import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;

public class IndexStringAugumentShadowEnhanceBehavior implements EnhanceBehavior {

    private final int[] indexes;

    public IndexStringAugumentShadowEnhanceBehavior(int... indexes) {
        this.indexes = indexes;
    }

    @Override
    public Object invoke(Invocation invocation) throws Throwable {
        Object[] args = invocation.getArgs();
        shadowArguments(args);
        return invocation.invoke();
    }

    protected void shadowArguments(Object[] args) {
        if (args == null) {
            return;
        }
        for (int index : indexes) {
            Object arg = args[index];
            if (arg instanceof String) {
                args[index] = ShadowConstants.addShadowPrefix((String)arg);
            }
        }
    }
}
