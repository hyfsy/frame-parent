package io.github.hyfsy.frame.websocket.gateway;

import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.web.reactive.socket.WebSocketSession;

import io.github.hyfsy.frame.common.concurrent.NamedThreadFactory;
import io.github.hyfsy.frame.websocket.Loggers;

import reactor.core.scheduler.Schedulers;

public class SessionManager implements InitializingBean, DisposableBean {

    @Override
    public void afterPropertiesSet() throws Exception {
        initSessionExpireTask();
    }

    @Override
    public void destroy() throws Exception {
        if (sessionExpireCheckExecutor != null) {
            sessionExpireCheckExecutor.shutdown();
        }
    }

    private void initSessionExpireTask() {
        sessionExpireCheckExecutor =
                Executors.newSingleThreadScheduledExecutor(new NamedThreadFactory("GatewaySessionExpireCheckExecutor", 1));
        sessionExpireCheckExecutor.scheduleWithFixedDelay(this::checkExpireSession, expirationCheckIntervalTimeMillis,
                expirationCheckIntervalTimeMillis, TimeUnit.MILLISECONDS);
    }

    public static final long expirationCheckIntervalTimeMillis = 60_000; // 1m
    public static final long expirationTimeMillis = 10 * 60_000; // 10m

    private ScheduledExecutorService sessionExpireCheckExecutor;
    private final List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();

    private void removeSessionFromExpirationCheckTask(WebSocketSession session) {
        boolean removed = sessions.remove(session);
        if (removed) {
            session.close().doOnError(e -> Loggers.WEBSOCKET.error("Close upstream session failed", e))
                    .subscribeOn(Schedulers.elastic()).subscribe();
        }
    }

    private void addSessionToExpirationCheckTask(WebSocketSession session) {
        sessions.add(session);
    }

    private void checkExpireSession() {
        long expiredTimeMillis = System.currentTimeMillis() - expirationTimeMillis;
        for (WebSocketSession session : sessions) {
            Map<String, GatewayWebSocketSession> gatewayWsSessions = getGatewayWsSessions(session);
            for (Map.Entry<String, GatewayWebSocketSession> entry : gatewayWsSessions.entrySet()) {
                GatewayWebSocketSession gatewayWebSocketSession = entry.getValue();
                long lastAccessedTime = gatewayWebSocketSession.getLastAccessedTime();
                if (lastAccessedTime < expiredTimeMillis) {
                    Loggers.WEBSOCKET.info("Expire gatewayWsSession: {}", gatewayWebSocketSession.getServiceId());
                    closeGatewayWsSession(session, gatewayWebSocketSession.getServiceId());
                }
            }
        }
    }

    private void closeGatewayWsSession(WebSocketSession session, String serviceId) {
        String upStreamSessionKey = getUpStreamSessionKey(serviceId);
        Map<String, GatewayWebSocketSession> gatewayWsSessions = getGatewayWsSessions(session);
        synchronized (gatewayWsSessions) {
            GatewayWebSocketSession gatewayWebSocketSession = gatewayWsSessions.remove(upStreamSessionKey);
            if (gatewayWebSocketSession != null) {
                gatewayWebSocketSession.close().subscribeOn(Schedulers.elastic()).subscribe();
                Loggers.WEBSOCKET.info("GatewayWsSession closed manually, serviceId: {}", serviceId);
            }
        }
    }

    public static final String GATEWAY_WEBSOCKET_UPSTREAM_SESSIONS = "GATEWAY_WEBSOCKET_UPSTREAM_SESSIONS";

    private Map<String, GatewayWebSocketSession> getGatewayWsSessions(WebSocketSession session) {
        Map<String, GatewayWebSocketSession> webSocketSessionMap =
                (Map<String, GatewayWebSocketSession>)session.getAttributes().get(GATEWAY_WEBSOCKET_UPSTREAM_SESSIONS);
        if (webSocketSessionMap == null) {
            Map<String, GatewayWebSocketSession> tempWebSocketSessionMap = new ConcurrentHashMap<>();
            session.getAttributes().putIfAbsent(GATEWAY_WEBSOCKET_UPSTREAM_SESSIONS, tempWebSocketSessionMap);
            webSocketSessionMap =
                    (Map<String, GatewayWebSocketSession>)session.getAttributes().get(GATEWAY_WEBSOCKET_UPSTREAM_SESSIONS);
        }
        return webSocketSessionMap;
    }

    private String getUpStreamSessionKey(String serviceId) {
        // String serviceId = message.getService();
        // String endpoint = message.getEndpoint();
        // return serviceId + "#" + endpoint;
        return serviceId;
    }
}
