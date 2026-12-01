//
// package io.github.hyfsy.frame.core.route.dubbo;
//
// import java.util.List;
// import java.util.Map;
// import java.util.stream.Collectors;
//
// import org.apache.dubbo.common.URL;
// import org.apache.dubbo.common.constants.CommonConstants;
// import org.apache.dubbo.common.utils.CollectionUtils;
// import org.apache.dubbo.common.utils.Holder;
// import org.apache.dubbo.rpc.Invocation;
// import org.apache.dubbo.rpc.Invoker;
// import org.apache.dubbo.rpc.RpcException;
// import org.apache.dubbo.rpc.cluster.router.RouterSnapshotNode;
// import org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter;
// import org.apache.dubbo.rpc.cluster.router.state.BitList;
//
// import io.github.hyfsy.frame.core.route.Server;
// import io.github.hyfsy.frame.core.route.governance.ServerPredicateManager;
//
// public class RouteStateRouter<T> extends AbstractStateRouter<T> {
//
//     private final ServerPredicateManager serverPredicateManager;
//
//     public RouteStateRouter(URL url, ServerPredicateManager serverPredicateManager) {
//         super(url);
//         this.serverPredicateManager = serverPredicateManager;
//     }
//
//     @SuppressWarnings({"rawtypes", "unchecked"})
//     @Override
//     protected BitList<Invoker<T>> doRoute(BitList<Invoker<T>> invokers, URL url, Invocation invocation,
//         boolean needToPrintMessage, Holder<RouterSnapshotNode<T>> routerSnapshotNodeHolder,
//         Holder<String> messageHolder) throws RpcException {
//         if (CollectionUtils.isEmpty(invokers)) {
//             return invokers;
//         }
//
//         String applicationName = url.getParameter(CommonConstants.APPLICATION_KEY); // dubbo.application.id
//         String serviceName = invocation.getServiceName(); // interface:version:group
//         List<InvokerAdapter<T>> servers =
//             invokers.stream().map(i -> new InvokerAdapter<>(i, invocation)).collect(Collectors.toList());
//         servers = serverPredicateManager.filter(applicationName, (List)servers);
//         return new BitList<>(servers.stream().map(InvokerAdapter::getInvoker).collect(Collectors.toList()));
//     }
//
//     private static class InvokerAdapter<T> implements Server {
//
//         private final Invoker<T> invoker;
//         private final Invocation invocation;
//
//         public InvokerAdapter(Invoker<T> invoker, Invocation invocation) {
//             this.invoker = invoker;
//             this.invocation = invocation;
//         }
//
//         @Override
//         public Map<String, String> getMetadata() {
//             return invoker.getUrl().getServiceParameters(invocation.getServiceName());
//         }
//
//         @Override
//         public String getHost() {
//             return invoker.getUrl().getHost();
//         }
//
//         @Override
//         public int getPort() {
//             return invoker.getUrl().getPort();
//         }
//
//         public Invoker<T> getInvoker() {
//             return invoker;
//         }
//     }
// }
