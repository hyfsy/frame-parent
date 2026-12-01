
package io.github.hyfsy.frame.websocket.interceptor;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketMessageInterceptor;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketWebFilter;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketWebRequest;

import reactor.core.publisher.Mono;

@Order(Ordered.HIGHEST_PRECEDENCE)
public class ServiceNameMappingsGatewayWebSocketMessageInterceptor
    implements ServiceWebSocketMessageInterceptor, WebSocketWebFilter {

    private final ServiceNameMapping serviceNameMapping;

    public ServiceNameMappingsGatewayWebSocketMessageInterceptor(ServiceNameMapping serviceNameMapping) {
        this.serviceNameMapping = serviceNameMapping;
    }

    // filter更提前点
    @Override
    public Mono<Void> filter(WebSocketWebRequest request, WebSocketFilterChain chain) {
        WebSocketMessageV1 message = request.getMessage();
        String newService = serviceNameMapping.getReal(message.getService());
        message.setService(newService);
        return chain.filter(request);
    }

    @Override
    public WebSocketMessageV1 intercept(ServiceWebSocketSession session, WebSocketMessageV1 message, Stage stage) {
        // if (stage == Stage.CLIENT_RECEIVE) {
        // String newService = serviceNameMapping.getReal(message.getService());
        // message.setService(newService);
        // } else
        if (stage == Stage.CLIENT_SEND) {
            String serviceAlias = serviceNameMapping.getAlias(message.getService());
            message.setService(serviceAlias);
        }
        return message;
    }
}
