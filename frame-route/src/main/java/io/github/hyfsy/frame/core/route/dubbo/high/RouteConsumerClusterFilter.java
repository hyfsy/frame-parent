//
// package io.github.hyfsy.frame.core.route.dubbo;
//
// import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER;
//
// import io.github.hyfsy.frame.core.route.TransmissionProviderManager;
// import io.github.hyfsy.frame.core.route.web.RequestContextProvider;
// import org.apache.dubbo.common.extension.Activate;
// import org.apache.dubbo.common.extension.ExtensionFactory;
// import org.apache.dubbo.common.extension.ExtensionLoader;
// import org.apache.dubbo.rpc.Invocation;
// import org.apache.dubbo.rpc.Invoker;
// import org.apache.dubbo.rpc.Result;
// import org.apache.dubbo.rpc.RpcException;
// import org.apache.dubbo.rpc.cluster.filter.ClusterFilter;
//
// import io.github.hyfsy.frame.core.route.RouteDataBinder;
// import org.springframework.util.CollectionUtils;
//
// import java.util.List;
// import java.util.concurrent.atomic.AtomicBoolean;
//
// @Activate(group = CONSUMER, order = -5000)  // after ConsumerContextFilter
// public class RouteConsumerClusterFilter implements ClusterFilter {
//
//     private final ExtensionFactory objectFactory = ExtensionLoader.getExtensionLoader(ExtensionFactory.class).getAdaptiveExtension();
//     private final AtomicBoolean initialized = new AtomicBoolean(false);
//     private RequestContextProvider requestContextProvider;
//     private TransmissionProviderManager transmissionProviderManager;
//
//     @Override
//     public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
//         init();
//         applyHeaders(invoker, invocation);
//         applyCookies(invoker, invocation);
//         applyParameters(invoker, invocation);
//         applyDefaultHeader(invoker, invocation);
//         return invoker.invoke(invocation);
//     }
//
//     private void applyHeaders(Invoker<?> invoker, Invocation invocation) {
//         if (transmissionProviderManager == null) {
//             return;
//         }
//         List<String> headerNames = transmissionProviderManager.getHeaderNames();
//         if (CollectionUtils.isEmpty(headerNames)) {
//             return;
//         }
//
//         if (requestContextProvider != null) {
//             for (String name : headerNames) {
//                 List<String> values = requestContextProvider.getHeader(name);
//                 if (!CollectionUtils.isEmpty(values)) {
//                     if (values.size() == 1) {
//                         invocation.setAttachment(name, values.get(0));
//                     } else {
//                         invocation.setAttachment(name, values);
//                     }
//                 }
//             }
//         }
//     }
//
//     private void applyCookies(Invoker<?> invoker, Invocation invocation) {
//     }
//
//     private void applyParameters(Invoker<?> invoker, Invocation invocation) {
//     }
//
//     private void applyDefaultHeader(Invoker<?> invoker, Invocation invocation) {
//         RouteDataBinder.rebind(invocation::setAttachment);
//     }
//
//     // 和spring之间有死锁问题，得用的时候再加载
//     private void init() {
//         if (initialized.compareAndSet(false, true)) {
//             requestContextProvider = objectFactory.getExtension(RequestContextProvider.class, "dynamicRequestContextProvider");
//             transmissionProviderManager = objectFactory.getExtension(TransmissionProviderManager.class, "transmissionProviderManager");
//         }
//     }
//
//     // public void setDynamicRequestContextProvider(RequestContextProvider requestContextProvider) {
//     //     this.requestContextProvider = requestContextProvider;
//     // }
//     //
//     // public void setTransmissionProviderManager(TransmissionProviderManager transmissionProviderManager) {
//     //     this.transmissionProviderManager = transmissionProviderManager;
//     // }
// }
