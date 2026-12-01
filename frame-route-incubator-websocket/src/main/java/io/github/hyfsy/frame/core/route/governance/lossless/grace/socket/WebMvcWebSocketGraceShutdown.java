
package io.github.hyfsy.frame.core.route.governance.lossless.grace.socket;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import javax.annotation.Resource;

import org.springframework.context.ApplicationListener;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;

import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.common.concurrent.NamedThreadFactory;
import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConfig;
import io.github.hyfsy.frame.core.route.governance.lossless.event.GraceShutdownStartedEvent;
import io.github.hyfsy.frame.websocket.api.*;
import io.github.hyfsy.frame.websocket.api.mvc.ServiceWebSocketSession;
import io.github.hyfsy.frame.websocket.api.mvc.WebSocketHandlerDecorator;
import io.github.hyfsy.frame.websocket.mvc.AnnotationWebSocketHandler;
import io.github.hyfsy.frame.websocket.mvc.DefaultWebSocketChannel;
import io.github.hyfsy.frame.websocket.mvc.session.ClientWebSocketSession;
import io.github.hyfsy.frame.websocket.mvc.session.LocalSessions;
import io.github.hyfsy.frame.websocket.util.WebSocketMessageUtil;

public class WebMvcWebSocketGraceShutdown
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
            ClientWebSocketSession clientWebSocketSession = LocalSessions.getClientWebSocketSession(session);
            websocketNotifyExecutor.submit(() -> {
                try {
                    shutdownNotify(clientWebSocketSession);
                } catch (Exception e) {
                    Loggers.ROUTE.error("Failed to notify websocket shutdown, sessionId: {}",
                        clientWebSocketSession.getId(), e);
                }
            });
        }
    }

    @Override
    public WebSocketHandler decorate(WebSocketHandler webSocketHandler) {
        return new org.springframework.web.socket.handler.WebSocketHandlerDecorator(webSocketHandler) {
            @Override
            public void afterConnectionEstablished(WebSocketSession session) throws Exception {
                super.afterConnectionEstablished(session);
                sessionMap.put(session.getId(), session);
            }

            @Override
            public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
                sessionMap.remove(session.getId());
                super.afterConnectionClosed(session, closeStatus);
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
        try {
            session.send(webSocketMessageV1);
        } catch (Exception e) {
            Loggers.ROUTE.error("Failed to notify websocket shutdown, message: {}", webSocketMessageV1, e);
            return;
        }
        session.getAttributes().put("CLOSED", true);
        for (DefaultWebSocketChannel webSocketChannel : webSocketChannels) {
            try {
                webSocketChannel.closePassively(); // 主动关闭s端，无需发送消息通知c端
            } catch (IOException e) {
                Loggers.ROUTE.error("Failed to notify websocket channel close, id: {}", webSocketChannel.id(), e);
            }
        }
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
                try {
                    newSession.send(channel.getLastMessage());
                } catch (IOException e) {
                    Loggers.ROUTE.error("Failed to reconnect channel, message: {}", channel.getLastMessage(), e);
                }
            }
        }
    }
}
