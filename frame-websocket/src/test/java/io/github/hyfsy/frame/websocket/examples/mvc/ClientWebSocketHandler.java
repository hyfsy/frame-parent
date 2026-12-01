
package io.github.hyfsy.frame.websocket.examples.mvc;

import java.io.IOException;

import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;
import org.springframework.web.socket.*;
import org.springframework.web.socket.client.WebSocketClient;
import org.springframework.web.socket.client.WebSocketConnectionManager;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;

// @Component
public class ClientWebSocketHandler implements WebSocketHandler {

    public static final String URL = "http://localhost:8081/api/v4/ws/test";

    public static void main(String[] args) {

        WebSocketClient client = new StandardWebSocketClient();
        WebSocketHandler handler = new ClientWebSocketHandler();
        WebSocketConnectionManager manager = new WebSocketConnectionManager(client, handler, URL);
        manager.start();

        ListenableFuture<WebSocketSession> handshake = client.doHandshake(handler, URL);

        handshake.addCallback(new ListenableFutureCallback<WebSocketSession>() {
            @Override
            public void onFailure(Throwable ex) {

            }

            @Override
            public void onSuccess(WebSocketSession session) {
                try {
                    session.sendMessage(new TextMessage("xxx"));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });

    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {

    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {

    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {

    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {

    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }
}
