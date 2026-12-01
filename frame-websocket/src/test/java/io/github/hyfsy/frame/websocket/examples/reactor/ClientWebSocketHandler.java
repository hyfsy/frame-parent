
package io.github.hyfsy.frame.websocket.examples.reactor;

import java.net.URI;
import java.util.List;

import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketSession;
import org.springframework.web.reactive.socket.client.ReactorNettyWebSocketClient;

import reactor.core.publisher.Mono;

public class ClientWebSocketHandler implements WebSocketHandler {

    public static final String URL = "http://localhost:8081/api/v4/ws/test";

    public static void main(String[] args) throws Exception {
        ReactorNettyWebSocketClient webSocketClient = new ReactorNettyWebSocketClient();
        webSocketClient.execute(new URI(URL), new ClientWebSocketHandler()).subscribe();
    }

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

    @Override
    public List<String> getSubProtocols() {
        return WebSocketHandler.super.getSubProtocols();
    }
}
