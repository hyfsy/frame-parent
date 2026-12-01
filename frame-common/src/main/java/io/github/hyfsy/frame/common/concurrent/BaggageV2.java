
package io.github.hyfsy.frame.common.concurrent;

import java.util.HashMap;
import java.util.Map;

@Deprecated
public class BaggageV2 {

    private BaggageV2() {}

    public static String getUserData(String key) {
        if (key == null) {
            return null;
        }
        RouteCtx routeCtx = RouteCtx.get();
        return routeCtx != null ? routeCtx.getUserData(key) : null;
    }

    public static String putUserData(String key, String value) {
        if (key == null || value == null) {
            return null;
        }
        return createContextIfNotExists(true).putUserData(key, value);
    }

    public static String removeUserData(String key) {
        if (key == null) {
            return null;
        }
        RouteCtx routeCtx = RouteCtx.get();
        return routeCtx != null ? routeCtx.removeUserData(key) : null;
    }

    public static Object getAttachment(String key) {
        if (key == null) {
            return null;
        }
        RouteCtx routeCtx = RouteCtx.get();
        return routeCtx != null ? routeCtx.getAttachment(key) : null;
    }

    public static Object putAttachment(String key, Object value) {
        if (key == null || value == null) {
            return null;
        }
        return createContextIfNotExists(true).putAttachment(key, value);
    }

    public static Object removeAttachment(String key) {
        if (key == null) {
            return null;
        }
        RouteCtx routeCtx = RouteCtx.get();
        return routeCtx != null ? routeCtx.removeAttachment(key) : null;
    }

    public static String getAttribute(String key) {
        RouteCtx routeCtx = RouteCtx.get();
        return routeCtx != null ? routeCtx.getAttribute(key) : null;
    }

    public static String putAttribute(String key, String value) {
        return createContextIfNotExists(true).putAttribute(key, value);
    }

    public static String removeAttribute(String key) {
        RouteCtx routeCtx = RouteCtx.get();
        return routeCtx != null ? routeCtx.removeAttribute(key) : null;
    }

    public static <T> T getAttachment(String key, Class<T> clazz) {
        RouteCtx routeCtx = RouteCtx.get();
        return routeCtx != null ? clazz.cast(routeCtx.getAttachment(key)) : null;
    }

    static RouteCtx createContextIfNotExists(boolean setToThreadLocal) {
        RouteCtx routeCtx = RouteCtx.get();
        if (routeCtx == null) {
            RouteCtx newRouteCtx = new RouteCtx();
            if (setToThreadLocal) {
                RouteCtx.set(newRouteCtx);
            }
            return newRouteCtx;
        } else {
            return routeCtx;
        }
    }

    public static void setRouteContext(Object routeCtx) {
        if (routeCtx instanceof Map) {
            RouteCtx newRouteCtx = RouteCtx.fromMap((Map<String, Object>) routeCtx);
            RouteCtx.set(newRouteCtx);
        }
        else if (routeCtx instanceof RouteCtx) {
            RouteCtx.set((RouteCtx) routeCtx);
        }
    }

    public static RouteCtx fromMap(Map<String, Object> map) {
        return RouteCtx.fromMap(map);
    }

    public static Map<String, Object> getContextMap() {
        RouteCtx routeCtx = RouteCtx.get();
        return routeCtx != null ? routeCtx.toMap() : new HashMap<>();
    }

    public static Map<String, String> getContextTransformMap() {
        Map contextMap = getContextMap();
        contextMap.remove(RouteCtx.ATTRIBUTES);
        contextMap.remove(RouteCtx.ATTACHMENTS);
        return contextMap;
    }
}
