//
// package io.github.hyfsy.frame.core.route.dubbo;
//
// import org.apache.dubbo.common.URL;
// import org.apache.dubbo.common.extension.Activate;
// import org.apache.dubbo.rpc.cluster.router.state.StateRouter;
// import org.apache.dubbo.rpc.cluster.router.state.StateRouterFactory;
//
// import io.github.hyfsy.frame.core.route.governance.ServerPredicateManager;
//
// @Activate(order = Integer.MIN_VALUE + 100)
// public class RouteStateRouterFactory implements StateRouterFactory {
//
//     public static final String NAME = "route";
//
//     private ServerPredicateManager serverPredicateManager;
//
//     @SuppressWarnings("rawtypes")
//     private volatile StateRouter router;
//
//     @SuppressWarnings("unchecked")
//     @Override
//     public <T> StateRouter<T> getRouter(Class<T> interfaceClass, URL url) {
//         if (router != null) {
//             return router;
//         }
//         synchronized (this) {
//             if (router == null) {
//                 router = createRouter(url);
//             }
//         }
//         return router;
//     }
//
//     private <T> StateRouter<T> createRouter(URL url) {
//         return new RouteStateRouter<>(url, serverPredicateManager);
//     }
//
//     public void setServerPredicateManager(ServerPredicateManager serverPredicateManager) {
//         this.serverPredicateManager = serverPredicateManager;
//     }
// }
