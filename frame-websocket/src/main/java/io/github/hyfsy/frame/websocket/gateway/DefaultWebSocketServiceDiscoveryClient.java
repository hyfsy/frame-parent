
package io.github.hyfsy.frame.websocket.gateway;

import java.net.URI;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.springframework.http.HttpHeaders;

import io.github.hyfsy.frame.websocket.api.discovery.WebSocketServiceDiscovery;
import io.github.hyfsy.frame.websocket.api.discovery.WebSocketServiceDiscoveryClient;
import io.github.hyfsy.frame.websocket.api.discovery.WebSocketServiceDiscoveryExecution;
import io.github.hyfsy.frame.websocket.api.discovery.WebSocketServiceDiscoveryInterceptor;

public class DefaultWebSocketServiceDiscoveryClient implements WebSocketServiceDiscoveryClient {

    private final WebSocketServiceDiscovery webSocketServiceDiscovery;
    private final List<WebSocketServiceDiscoveryInterceptor> webSocketServiceDiscoveryInterceptors;

    public DefaultWebSocketServiceDiscoveryClient(WebSocketServiceDiscovery webSocketServiceDiscovery,
        List<WebSocketServiceDiscoveryInterceptor> webSocketServiceDiscoveryInterceptors) {
        this.webSocketServiceDiscovery = webSocketServiceDiscovery;
        this.webSocketServiceDiscoveryInterceptors = webSocketServiceDiscoveryInterceptors == null
            ? Collections.emptyList() : webSocketServiceDiscoveryInterceptors;
    }

    @Override
    public URI findWebSocketService(URI uri, HttpHeaders headers, String serviceId, String serviceEndpoint) {
        return new DefaultWebSocketServiceDiscoveryExecution().execute(uri, headers, serviceId, serviceEndpoint);
    }

    public class DefaultWebSocketServiceDiscoveryExecution implements WebSocketServiceDiscoveryExecution {

        private final Iterator<WebSocketServiceDiscoveryInterceptor> iterator;

        public DefaultWebSocketServiceDiscoveryExecution() {
            this.iterator = webSocketServiceDiscoveryInterceptors.iterator();
        }

        @Override
        public URI execute(URI uri, HttpHeaders headers, String serviceId, String serviceEndpoint) {
            if (this.iterator.hasNext()) {
                WebSocketServiceDiscoveryInterceptor nextInterceptor = this.iterator.next();
                return nextInterceptor.intercept(uri, headers, serviceId, serviceEndpoint, this);
            } else {
                return webSocketServiceDiscovery.findWebSocketService(uri, headers, serviceId, serviceEndpoint);
            }
        }
    }
}
