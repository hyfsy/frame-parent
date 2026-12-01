package io.github.hyfsy.frame.websocket.examples.javax;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.ByteBuffer;
import java.util.concurrent.CopyOnWriteArraySet;

import javax.websocket.*;
import javax.websocket.server.PathParam;

// @Configuration
public class JavaxWebSocketClientConfig {

    public static final String URL = "http://localhost:8081/api/v4/ws/test";

    public static void main(String[] args) throws URISyntaxException, DeploymentException, IOException {
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        Session session = container.connectToServer(WebSocketClient.class, new URI(URL));
        session.getAsyncRemote().sendText("xxx");
    }

    @ClientEndpoint
    // @Component
    public static class WebSocketClient {

        private static final CopyOnWriteArraySet<Session> sessions = new CopyOnWriteArraySet<>();

        @OnOpen
        public void onOpen(Session session, EndpointConfig config, @PathParam("type") String type) {
            sessions.add(session);
            System.out.println("Connected ... " + session.getId());
        }

        @OnClose
        public void onClose(Session session, CloseReason reason) {
            sessions.remove(session);
            System.out.println("Disconnected ... " + session.getId());
        }

        @OnError
        public void onError(Session session, Throwable throwable) {
            System.out.println("Error ... " + session.getId());
            throwable.printStackTrace();
        }

        @OnMessage
        public void onMessage(String message, Session session) throws IOException {
            System.out.println("Received message ... " + session.getId() + " " + message);
            // Broadcast message to all sessions
            for (Session s : sessions) {
                if (!s.equals(session)) {
                    s.getBasicRemote().sendText(message);
                    s.getAsyncRemote().sendPing(null);
                }
            }
        }

        @OnMessage
        public void onMessage(String message, ByteBuffer session /* or byte[] */) throws IOException {
        }

        @OnMessage
        public void onMessage(String message, PongMessage pong) throws IOException {
        }
    }
}