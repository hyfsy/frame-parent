
package io.github.hyfsy.frame.core.route;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

import io.github.hyfsy.frame.common.concurrent.Baggage;

/**
 * 封装对RouteContext和Baggage对象的操作
 */
public class RouteDataBinder {

    private static final String HEADER_BAGGAGE = "X-Frame-Baggage";

    public static RouteData getRouteData() {
        RouteData routeData = RouteContext.get().getRouteData();
        // 没有绑定过，则初始化一个默认的
        if (routeData == null) {
            routeData = createDefaultRouteData();
            RouteContext.get().setRouteData(routeData);
        }
        return routeData;
    }

    public static RouteData bindList(Function<String, List<String>> valueProvider) {
        return bind(k -> {
            List<String> values = valueProvider.apply(k);
            if (values != null && !values.isEmpty()) {
                return values.get(0);
            }
            return null;
        });
    }

    public static RouteData bind(Function<String, String> valueProvider) {

        Baggage.importUserData(valueProvider.apply(HEADER_BAGGAGE));

        RouteData routeData = new RouteData();
        routeData.setTag(valueProvider.apply(RouteConstant.TAG));
        routeData.setAppId(valueProvider.apply(RouteConstant.APP_ID));
        routeData.setTraceId(valueProvider.apply(RouteConstant.TRACE_ID));

        // 兜底，防止标丢失的未知情况，自动染色
        if (routeData.getTag() == null) {
            routeData.setTag(RouteEnv.getLocalTag());
        }

        // TODO 是否考虑这种情况：a -> b 后，流量染色成b？

        RouteContext.get().setRouteData(routeData);
        return routeData;
    }

    // @Deprecated
    // public static void refill(BiConsumer<String, String> kvConsumer) {
    //     rebind(kvConsumer);
    // }

    public static void rebind(BiConsumer<String, String> kvConsumer) {

        String userData = Baggage.exportUserData();
        if (userData != null) {
            kvConsumer.accept(HEADER_BAGGAGE, userData);
        }

        RouteData r = getRouteData();
        if (r.getTag() != null) {
            kvConsumer.accept(RouteConstant.TAG, r.getTag());
        }
        if (r.getTraceId() != null) {
            kvConsumer.accept(RouteConstant.TRACE_ID, r.getTraceId());
        }

        // 链路往下传递时更改为当前的appId
        String appId = RouteEnv.getLocalAppId();
        if (appId != null) {
            kvConsumer.accept(RouteConstant.APP_ID, appId);
        }

    }

    public static void unbind() {
        Baggage.remove();
    }

    private static RouteData createDefaultRouteData() {
        RouteData routeData = new RouteData();
        routeData.setTag(RouteEnv.getLocalTag());
        return routeData;
    }
}
