
package io.github.hyfsy.frame.websocket.gateway;

import java.net.URI;

import io.github.hyfsy.frame.websocket.api.discovery.WebSocketServiceDiscovery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.HttpHeaders;

public class DefaultWebSocketServiceDiscovery implements WebSocketServiceDiscovery {

    @Autowired
    private LoadBalancerClient loadBalancer;

    @Override
    public URI findWebSocketService(URI uri, HttpHeaders headers, String serviceId, String serviceEndpoint) {

        // TODO 会话粘连 or 一致性哈希
        // TODO 服务变动移除已建立的连接，如泳道场景

        // ServiceInstance instance = RouteRequestContext.with(new GatewayWebSocketRouteRequest(uri, headers),
        // () -> loadBalancer.choose(serviceId));
        ServiceInstance instance = loadBalancer.choose(serviceId);

        if (instance == null) {
            return null;
        }

        // if the `lb:<scheme>` mechanism was used, use `<scheme>` as the default,
        // if the loadbalancer doesn't provide one.
        String overrideScheme = instance.isSecure() ? "wss" : "ws";

        URI templateURI = URI.create(overrideScheme + "://localhost");
        URI requestUrl = loadBalancer.reconstructURI(instance, templateURI);

        return requestUrl;
    }
}
