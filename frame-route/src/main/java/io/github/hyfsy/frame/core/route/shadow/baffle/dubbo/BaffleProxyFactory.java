package io.github.hyfsy.frame.core.route.shadow.baffle.dubbo;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.shadow.baffle.*;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.extension.ExtensionFactory;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.rpc.*;

import java.lang.reflect.Type;

public class BaffleProxyFactory implements ProxyFactory {

    private final ExtensionFactory objectFactory = ExtensionLoader.getExtensionLoader(ExtensionFactory.class).getAdaptiveExtension();

    private final ProxyFactory delegate;

    private BaffleConfigs baffleConfigs;

    public BaffleProxyFactory(ProxyFactory delegate) {
        this.delegate = delegate;
        this.baffleConfigs = this.objectFactory.getExtension(BaffleConfigs.class, "baffleConfigsProxy");
    }

    @Override
    public <T> T getProxy(Invoker<T> invoker) throws RpcException {
        if (isConsumer(invoker)) {
            invoker = new BaffleInvoker<>(invoker, baffleConfigs);
        }
        return delegate.getProxy(invoker);
    }

    @Override
    public <T> T getProxy(Invoker<T> invoker, boolean generic) throws RpcException {
        if (isConsumer(invoker)) {
            invoker = new BaffleInvoker<>(invoker, baffleConfigs);
        }
        return delegate.getProxy(invoker, generic);
    }

    @Override
    public <T> Invoker<T> getInvoker(T proxy, Class<T> type, URL url) throws RpcException {
        Invoker<T> invoker = delegate.getInvoker(proxy, type, url);
        if (isConsumer(invoker)) {
            invoker = new BaffleInvoker<>(invoker, baffleConfigs);
        }
        return invoker;
    }

    private <T> boolean isConsumer(Invoker<T> invoker) {
        String parameter = invoker.getUrl().getParameter(CommonConstants.SIDE_KEY);
        return CommonConstants.CONSUMER.equals(parameter);
    }

    private static class BaffleInvoker<T> implements Invoker<T> {

        private Invoker<T> delegate;
        private BaffleConfigs baffleConfigs;

        private BaffleStrategy baffleStrategy = new DefaultBaffleStrategy();

        public BaffleInvoker(Invoker<T> delegate, BaffleConfigs baffleConfigs) {
            this.delegate = delegate;
            this.baffleConfigs = baffleConfigs;
        }

        @Override
        public Class<T> getInterface() {
            return delegate.getInterface();
        }

        @Override
        public Result invoke(Invocation invocation) throws RpcException {

            if (baffleConfigs == null || !baffleConfigs.isEnabled()) {
                return delegate.invoke(invocation);
            }

            RpcInvocation rpcInvocation = (RpcInvocation) invocation;

            ClassLoader classLoader = invocation.getClass().getClassLoader();
            String className = getInterfaceName(invocation);
            String methodName = invocation.getMethodName();
            Type returnType = rpcInvocation.getReturnType();
            Object[] args = rpcInvocation.getArguments();

            BaffleConfig baffleConfig = BaffleUtils.getConfigByRPC(baffleConfigs, className, methodName);

            BaffleStrategy.BaffleArgs baffleArgs = BaffleStrategy.BaffleArgs.create(returnType, classLoader)
                    .addArgument(BaffleStrategy.BaffleArgs.Key.CLASS, className)
                    .addArgument(BaffleStrategy.BaffleArgs.Key.METHOD, methodName)
                    .addArgument(BaffleStrategy.BaffleArgs.Key.ARGS, args)
                    .addArgument(BaffleStrategy.BaffleArgs.Key.URL, className + "#" + methodName)
                    .addArgument("invocation", invocation)
                    .addArgument(BaffleStrategy.BaffleArgs.Key.IS_INTERFACE, true)
                    .addArgument(BaffleStrategy.BaffleArgs.Key.LOGGER, Loggers.MOCK)
                    .setProcessCallback(new BaffleStrategy.ProcessCallback() {
                        @Override
                        public Object call(Object returnValue) throws Throwable {
                            return AsyncRpcResult.newDefaultAsyncResult(returnValue, null, invocation);
                        }
                    })
                    ;
            BaffleStrategy.BaffleResult result = baffleStrategy.process(baffleConfig, baffleArgs);
            if (result != BaffleStrategy.BaffleResult.CONTINUE) {
                return (Result) result.get();
            }
            return delegate.invoke(invocation);
        }

        // 不考虑
        @Override
        public URL getUrl() {
            return delegate.getUrl();
        }

        @Override
        public boolean isAvailable() {
            return delegate.isAvailable();
        }

        @Override
        public void destroy() {
            delegate.destroy();
        }

        private String getInterfaceName(Invocation invocation) {
            Invoker<?> invoker = invocation.getInvoker();
            if (invoker != null) {
                return invoker.getInterface().getCanonicalName();
            } else {
                // return invocation.getAttachment("interface");
                return invocation.getServiceName();
            }
        }
    }
}
