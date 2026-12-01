package io.github.hyfsy.frame.core.route.dubbo;

import io.github.hyfsy.frame.core.route.governance.swimminglane.request.RouteRequestContext;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.*;

import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER;

@Activate(group = CONSUMER, order = -5000)  // after ConsumerContextFilter
public class DubboRouteRequestConsumerFilter implements Filter {
    @Override
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        return RouteRequestContext.with(new DubboRouteRequest(invoker, invocation), () -> invoker.invoke(invocation));
    }
}
