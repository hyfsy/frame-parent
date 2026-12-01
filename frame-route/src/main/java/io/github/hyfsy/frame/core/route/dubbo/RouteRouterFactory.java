
package io.github.hyfsy.frame.core.route.dubbo;

import io.github.hyfsy.frame.core.route.governance.ServerPredicateManager;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.cluster.Router;
import org.apache.dubbo.rpc.cluster.RouterFactory;

@Activate(order = Integer.MIN_VALUE + 100)
public class RouteRouterFactory implements RouterFactory {

    public static final String NAME = "route";

    private ServerPredicateManager serverPredicateManager;

    private volatile Router router;

    @Override
    public Router getRouter(URL url) {
        if (router != null) {
            return router;
        }
        synchronized (this) {
            if (router == null) {
                router = createRouter(url);
            }
        }
        return router;
    }

    private Router createRouter(URL url) {
        return new RouteRouter(url, serverPredicateManager);
    }

    public void setServerPredicateManager(ServerPredicateManager serverPredicateManager) {
        this.serverPredicateManager = serverPredicateManager;
    }
}
