
package io.github.hyfsy.frame.websocket.reactor.session;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LocalSessions {

    // TODO 定时扫描已被close的session，考虑get到null的情况？
    private static final Map<Object, ClientWebSocketSession> clientSessionMap = new ConcurrentHashMap<>();
    private static final Map<Object, ServerWebSocketSession> serverSessionMap = new ConcurrentHashMap<>();

    public static ClientWebSocketSession getClientWebSocketSession(Object session) {
        ClientWebSocketSession clientWebSocketSession = clientSessionMap.get(session);
        if (clientWebSocketSession == null) {
            throw new IllegalStateException("Session hasn't been registered");
        }
        return clientWebSocketSession;
    }

    public static void registerClientWebSocketSession(Object session, ClientWebSocketSession clientWebSocketSession) {
        clientSessionMap.put(session, clientWebSocketSession);
    }

    public static void deregisterClientWebSocketSession(Object session) {
        clientSessionMap.remove(session);
    }

    public static ServerWebSocketSession getServerWebSocketSession(Object session) {
        ServerWebSocketSession serverWebSocketSession = serverSessionMap.get(session);
        if (serverWebSocketSession == null) {
            throw new IllegalStateException("Session hasn't been registered");
        }
        return serverWebSocketSession;
    }

    public static void registerServerWebSocketSession(Object session, ServerWebSocketSession serverWebSocketSession) {
        serverSessionMap.put(session, serverWebSocketSession);
    }

    public static void deregisterServerWebSocketSession(Object session) {
        serverSessionMap.remove(session);
    }
}
