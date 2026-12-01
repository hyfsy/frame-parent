package io.github.hyfsy.frame.core.route.dubbo;

public interface IDubboRouteRequest {

    String serviceName();
    String group();
    String version();
    String methodName();
    String[] paramTypes();
    Object[] arguments();

}
