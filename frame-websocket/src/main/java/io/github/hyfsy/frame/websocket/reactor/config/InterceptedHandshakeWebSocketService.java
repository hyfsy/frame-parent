
package io.github.hyfsy.frame.websocket.reactor.config;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Supplier;

import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.util.Assert;
import org.springframework.web.reactive.socket.HandshakeInfo;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.server.RequestUpgradeStrategy;
import org.springframework.web.reactive.socket.server.support.HandshakeWebSocketService;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import org.springframework.web.util.WebUtils;

import reactor.core.publisher.Mono;

// TODO WebSocketHttpRequestHandler
public class InterceptedHandshakeWebSocketService extends HandshakeWebSocketService {

    // TODO
    private final Set<String> allowedOrigins = new LinkedHashSet<>();

    public InterceptedHandshakeWebSocketService() {
        super();
    }

    public InterceptedHandshakeWebSocketService(RequestUpgradeStrategy upgradeStrategy) {
        super(upgradeStrategy);
    }

    public void setAllowedOrigins(Collection<String> allowedOrigins) {
        Assert.notNull(allowedOrigins, "Allowed origins Collection must not be null");
        this.allowedOrigins.clear();
        this.allowedOrigins.addAll(allowedOrigins);
    }

    public Collection<String> getAllowedOrigins() {
        return Collections.unmodifiableSet(this.allowedOrigins);
    }

    public RequestUpgradeStrategy wrap(RequestUpgradeStrategy upgradeStrategy) {

        RequestUpgradeStrategy delegate = new RequestUpgradeStrategy() {

            @Override
            public Mono<Void> upgrade(ServerWebExchange exchange, WebSocketHandler webSocketHandler, String subProtocol,
                Supplier<HandshakeInfo> handshakeInfoFactory) {

                if (!beforeHandshake(exchange, webSocketHandler, subProtocol, handshakeInfoFactory)) {
                    return handleBadRequest(exchange, "Handshake request rejected, Origin header value "
                        + exchange.getRequest().getHeaders().getOrigin() + " not allowed");
                }

                return upgradeStrategy.upgrade(exchange, webSocketHandler, subProtocol, handshakeInfoFactory);
            }
        };

        return delegate;
    }

    private Mono<Void> handleBadRequest(ServerWebExchange exchange, String reason) {
        if (logger.isDebugEnabled()) {
            logger.debug(exchange.getLogPrefix() + reason);
        }
        return Mono.error(new ServerWebInputException(reason));
    }

    private boolean beforeHandshake(ServerWebExchange exchange, WebSocketHandler webSocketHandler, String subProtocol,
        Supplier<HandshakeInfo> handshakeInfoFactory) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();
        if (!WebUtils.isSameOrigin(request) && !WebUtils.isValidOrigin(request, this.allowedOrigins)) {
            response.setStatusCode(HttpStatus.FORBIDDEN);
            if (logger.isDebugEnabled()) {
                logger.debug("Handshake request rejected, Origin header value " + request.getHeaders().getOrigin()
                    + " not allowed");
            }
            return false;
        }
        return true;
    }
}
