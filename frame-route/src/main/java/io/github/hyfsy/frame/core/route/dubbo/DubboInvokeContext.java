package io.github.hyfsy.frame.core.route.dubbo;

import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;

public class DubboInvokeContext {

    private final Invoker<?> invoker;
    private final Invocation invocation;

    public DubboInvokeContext(Invoker<?> invoker, Invocation invocation) {
        this.invoker = invoker;
        this.invocation = invocation;
    }

    public Invoker<?> getInvoker() {
        return invoker;
    }

    public Invocation getInvocation() {
        return invocation;
    }
}
