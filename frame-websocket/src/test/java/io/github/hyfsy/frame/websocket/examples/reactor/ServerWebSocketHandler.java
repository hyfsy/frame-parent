
package io.github.hyfsy.frame.websocket.examples.reactor;

import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Mono;

public class ServerWebSocketHandler implements WebSocketHandler {

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        System.out.println("beforeHandshake");
        System.out.println("afterHandshake");
        System.out.println("afterConnectionEstablished");
        return session.receive().doOnNext(m -> {
            System.out.println("handleMessage");
        }).doOnError(e -> {
            System.out.println("handleTransportError");
        }).doOnTerminate(() -> {
            System.out.println("afterConnectionClosed");
        }).then();
    }
}
