
package io.github.hyfsy.frame.core.route.governance.swimminglane.request;

import java.util.concurrent.Callable;

import io.github.hyfsy.frame.common.util.ExceptionUtil;

// TODO package是否改为public?
public class RouteRequestContext {

    private static final ThreadLocal<RouteRequest> requestThreadLocal = new ThreadLocal<>();

    public static RouteRequest getRequest() {
        return requestThreadLocal.get();
    }

    public static void setRequest(RouteRequest request) {
        requestThreadLocal.set(request);
    }

    public static void removeRequest() {
        requestThreadLocal.remove();
    }

    public static <T> T with(RouteRequest request, Callable<T> callback) {
        RouteRequest oldRequest = getRequest();
        setRequest(request);
        try {
            return callback.call();
        } catch (Exception e) {
            ExceptionUtil.snakyThrow(e);
            return null;
        } finally {
            if (oldRequest == null) {
                removeRequest();
            }
            else {
                setRequest(oldRequest);
            }
        }
    }
}
