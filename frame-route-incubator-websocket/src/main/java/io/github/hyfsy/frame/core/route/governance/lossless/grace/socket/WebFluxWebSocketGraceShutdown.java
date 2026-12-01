
package io.github.hyfsy.frame.core.route.governance.lossless.grace.socket;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import javax.annotation.Resource;

import io.github.hyfsy.frame.common.concurrent.NamedThreadFactory;
import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConfig;
import io.github.hyfsy.frame.core.route.governance.lossless.event.GraceShutdownStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketSession;

import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.websocket.api.*;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketHandlerDecorator;
import io.github.hyfsy.frame.websocket.reactor.AnnotationWebSocketHandler;
import io.github.hyfsy.frame.websocket.reactor.DefaultWebSocketChannel;
import io.github.hyfsy.frame.websocket.reactor.session.LocalSessions;
import io.github.hyfsy.frame.websocket.util.WebSocketMessageUtil;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

public class WebFluxWebSocketGraceShutdown
    implements ApplicationListener<GraceShutdownStartedEvent>, WebSocketHandlerDecorator {

    public static final String WEBSOCKET_NOTIFY_THREAD_NAME_PREFIX = "lossless-websocket-notify-thread";

    // TODO 暂时写死
    public static final PayloadType GRACE_CLOSE_PAYLOAD_TYPE = PayloadType.TEXT;

    @SpringApplicationName
    private String appName;

    @Resource
    private LosslessConfig losslessConfig;

    private final Map<String, Object> sessionMap = new ConcurrentHashMap<>();

    @Override
    public void onApplicationEvent(GraceShutdownStartedEvent event) {
        if (!losslessConfig.isEnabled() || !losslessConfig.isNotify()) {
            return;
        }

        // 这边没手动关闭，都是守护线程不影响
        ThreadPoolExecutor websocketNotifyExecutor = new ThreadPoolExecutor(10, 10, 1000L, TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<>(), new NamedThreadFactory(WEBSOCKET_NOTIFY_THREAD_NAME_PREFIX, 10));
        websocketNotifyExecutor.allowCoreThreadTimeOut(true);

        Collection<Object> webSocketSessions = sessionMap.values();

        if (Loggers.ROUTE.isDebugEnabled()) {
            Loggers.ROUTE.debug("Wait notice websocket sessions size: " + webSocketSessions.size());
        }

        for (Object session : webSocketSessions) {
            ServiceWebSocketSession serviceWebSocketSession = LocalSessions.getClientWebSocketSession(session);
            websocketNotifyExecutor.submit(() -> {
                try {
                    shutdownNotify(serviceWebSocketSession);
                } catch (Exception e) {
                    Loggers.ROUTE.error("Failed to notify websocket shutdown, sessionId: {}",
                        serviceWebSocketSession.getId(), e);
                }
            });
        }
    }

    @Override
    public WebSocketHandler decorate(WebSocketHandler webSocketHandler) {
        return new WebSocketHandler() {
            @Override
            public Mono<Void> handle(WebSocketSession session) {
                sessionMap.put(session.getId(), session);
                return webSocketHandler.handle(session).doOnTerminate(() -> {
                    sessionMap.remove(session.getId());
                });
            }

            @Override
            public List<String> getSubProtocols() {
                return webSocketHandler.getSubProtocols();
            }
        };
    }

    public void shutdownNotify(ServiceWebSocketSession session) {
        List<DefaultWebSocketChannel> webSocketChannels = AnnotationWebSocketHandler.getAllWebSocketChannels(session);
        WebSocketGraceResponse webSocketGraceResponse = new WebSocketGraceResponse();
        webSocketGraceResponse.setGrace(Boolean.TRUE);
        for (DefaultWebSocketChannel webSocketChannel : webSocketChannels) {
            WebSocketMessageV1 lastMessage = (WebSocketMessageV1)webSocketChannel.getAttributes().get("LAST_MESSAGE");
            if (lastMessage == null) {
                continue;
            }
            WebSocketGraceResponse.Channel channel = new WebSocketGraceResponse.Channel();
            channel.setService(webSocketChannel.getService());
            channel.setEndpoint(webSocketChannel.getEndpoint());
            channel.setLastMessage(lastMessage);
            webSocketGraceResponse.getChannels().add(channel);
        }
        WebSocketMessageV1 webSocketMessageV1 = new WebSocketMessageV1();
        webSocketMessageV1.setType(WebSocketMessageType.CLOSE);
        webSocketMessageV1.setService(appName);
        webSocketMessageV1.setEndpoint(WebSocketConstants.CLOSE_ENDPOINT);
        PayloadType payloadType = GRACE_CLOSE_PAYLOAD_TYPE;
        webSocketMessageV1.setPayloadType(payloadType);
        WebSocketMessageUtil.setPayload(webSocketMessageV1, payloadType,
            WebSocketResponse.success(webSocketGraceResponse));

        session.send(webSocketMessageV1).doOnSuccess(v -> {
            session.getAttributes().put("CLOSED", true);
            for (DefaultWebSocketChannel webSocketChannel : webSocketChannels) {
                // 主动关闭s端，无需发送消息通知c端
                webSocketChannel.closePassively().doOnError(e -> {
                    Loggers.ROUTE.error("Failed to notify websocket channel close, id: {}", webSocketChannel.id(), e);
                }).subscribe();
            }
        }).doOnError(e -> {
            Loggers.ROUTE.error("Failed to notify websocket shutdown, message: {}", webSocketMessageV1, e);
        }).subscribe();

    }

    public static void handleShutdown(ServiceWebSocketSession newSession, WebSocketMessageV1 message) {

        // 发送所有channel对应的消息
        // 批量处理所有最后发送给该channel的消息

        WebSocketResponse<WebSocketGraceResponse> response =
            WebSocketMessageUtil.decodeResponsePayloadToObject(message.getPayload(), WebSocketGraceResponse.class);
        WebSocketGraceResponse webSocketGraceResponse = response.getData();
        if (webSocketGraceResponse.getGrace() != null && webSocketGraceResponse.getGrace()) {

            // 切换s端链接？

            List<WebSocketGraceResponse.Channel> channels = webSocketGraceResponse.getChannels();
            for (WebSocketGraceResponse.Channel channel : channels) {
                newSession.send(channel.getLastMessage()).doOnError(e -> {
                    Loggers.ROUTE.error("Failed to reconnect channel, message: {}", channel.getLastMessage(), e);
                }).subscribeOn(Schedulers.elastic()).subscribe();
            }
        }
    }
}
