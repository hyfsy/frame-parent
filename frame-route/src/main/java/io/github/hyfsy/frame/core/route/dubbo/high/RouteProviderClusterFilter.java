//
// package io.github.hyfsy.frame.core.route.dubbo;
//
// import static org.apache.dubbo.common.constants.CommonConstants.PROVIDER;
//
// import io.github.hyfsy.frame.core.route.RouteContext;
// import org.apache.dubbo.common.extension.Activate;
// import org.apache.dubbo.rpc.Invocation;
// import org.apache.dubbo.rpc.Invoker;
// import org.apache.dubbo.rpc.Result;
// import org.apache.dubbo.rpc.RpcException;
// import org.apache.dubbo.rpc.cluster.filter.ClusterFilter;
//
// import io.github.hyfsy.frame.core.route.RouteDataBinder;
//
// @Activate(group = PROVIDER, order = -5000)  // after ContextFilter
// public class RouteProviderClusterFilter implements ClusterFilter {
//
//     @Override
//     public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
//         RouteContext.get().setRequest(new DubboInvokeContext(invoker, invocation));
//         RouteDataBinder.bind(invocation::getAttachment);
//         try {
//             return invoker.invoke(invocation);
//         } finally {
//             RouteDataBinder.unbind();
//         }
//     }
// }
