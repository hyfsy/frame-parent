
package io.github.hyfsy.frame.core.route.dubbo;

import static org.apache.dubbo.common.constants.CommonConstants.PROVIDER;

import io.github.hyfsy.frame.core.route.RouteContext;
import io.github.hyfsy.frame.core.route.RouteDataBinder;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.*;

@Activate(group = PROVIDER, order = -5000)  // after ContextFilter
public class RouteProviderFilter implements Filter {

    @Override
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        RouteContext.get().setRequest(new DubboInvokeContext(invoker, invocation));
        RouteDataBinder.bind(invocation::getAttachment);
        try {
            return invoker.invoke(invocation);
        } finally {
            RouteDataBinder.unbind();
        }
    }
}
