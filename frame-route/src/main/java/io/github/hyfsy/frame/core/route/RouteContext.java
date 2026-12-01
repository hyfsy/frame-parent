

package io.github.hyfsy.frame.core.route;

import io.github.hyfsy.frame.common.concurrent.Baggage;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */

public class RouteContext {

    private static final String KEY = RouteContext.class.getName();

    private RouteData routeData;
    private Object request;

    public static RouteContext get() {
        RouteContext context = (RouteContext)Baggage.getAttachment(KEY);
        if (context == null) {
            context = new RouteContext();
            set(context);
        }
        return context;
    }

    @Deprecated
    public static void set(RouteContext context) {
        Baggage.putAttachment(KEY, context);
    }

    @Deprecated
    public static void remove() {
        Baggage.removeAttachment(KEY);
    }

    public void setRouteData(RouteData data) {
        this.routeData = data;
    }

    public RouteData getRouteData() {
        return this.routeData;
    }

    public <T> T getRequest() {
        return (T)request;
    }

    public <T> void setRequest(Object request) {
        this.request = request;
    }
}
