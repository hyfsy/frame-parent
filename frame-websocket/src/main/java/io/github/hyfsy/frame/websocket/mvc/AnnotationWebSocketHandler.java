
package io.github.hyfsy.frame.websocket.mvc;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.socket.*;

import io.github.hyfsy.frame.api.ApiException;
import io.github.hyfsy.frame.api.BusinessException;
import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.SimpleErrorCode;
import io.github.hyfsy.frame.websocket.Loggers;
import io.github.hyfsy.frame.websocket.api.*;
import io.github.hyfsy.frame.websocket.api.mvc.*;
import io.github.hyfsy.frame.websocket.api.mvc.annotation.WebSocketEvent;
import io.github.hyfsy.frame.websocket.mvc.event.Event;
import io.github.hyfsy.frame.websocket.mvc.event.SessionEventHandler;
import io.github.hyfsy.frame.websocket.mvc.interceptor.ServiceWebSocketMessageInterceptors;
import io.github.hyfsy.frame.websocket.mvc.session.ClientWebSocketSession;
import io.github.hyfsy.frame.websocket.mvc.session.LocalSessions;
import io.github.hyfsy.frame.websocket.util.WebSocketMessageUtil;

public class AnnotationWebSocketHandler implements WebSocketHandler, SubProtocolCapable {

    private final Map<String, HandlerMethod> mappings;
    private final List<String> defaultSupportedSubProtocols;
    private final WebSocketMessageCodec<WebSocketMessage<?>> codec;
    private final List<WebSocketFilter> webSocketFilters;
    private final ServiceWebSocketMessageInterceptors serviceWebSocketMessageInterceptors;
    private final WebSocketFilter.WebSocketMessageHandler webSocketMessageHandler;

    public AnnotationWebSocketHandler(Map<String, HandlerMethod> mappings, List<String> defaultSupportedSubProtocols,
        WebSocketMessageCodec<WebSocketMessage<?>> codec, List<WebSocketFilter> webSocketFilters,
        ServiceWebSocketMessageInterceptors serviceWebSocketMessageInterceptors) {
        this.mappings = mappings;
        this.defaultSupportedSubProtocols = defaultSupportedSubProtocols;
        this.codec = codec;
        this.webSocketFilters = webSocketFilters;
        this.serviceWebSocketMessageInterceptors = serviceWebSocketMessageInterceptors;
        this.webSocketMessageHandler = getWebSocketMessageHandler();
    }

    private WebSocketFilter.WebSocketMessageHandler getWebSocketMessageHandler() {
        WebSocketFilter.WebSocketMessageHandler webSocketMessageHandler =
            new WebSocketFilter.WebSocketMessageHandler() {
                @Override
                public void handle(WebSocketRequest request) throws Exception {

                    ServiceWebSocketSession session = request.getSession();

                    WebSocketPacket packet = parseWebSocketPacket(request.getMessage());
                    if (Loggers.WEBSOCKET.isDebugEnabled()) {
                        Loggers.WEBSOCKET.debug("Received message: " + packet);
                    }

                    String endpoint = packet.getEndpoint();
                    HandlerMethod handlerMethod = mappings.get(endpoint);
                    if (handlerMethod == null) {
                        Loggers.WEBSOCKET.warn("Websocket endpoint method not found, endpoint: {}", endpoint);
                        writeWebSocketResponse(session, packet,
                            WebSocketResponse.failed(HttpStatusErrorCode.resolve(HttpStatus.NOT_FOUND)));
                        return;
                    }

                    // 主动通知关闭情况
                    WebSocketMessageType type = packet.getType();
                    switch (type) {
                        case PING:
                        case PONG:
                            return;
                        case REQ:
                        case RESP:
                            break;
                        case CLOSE:
                            return;
                        case CHANNEL_CLOSE:
                            DefaultWebSocketChannel channel =
                                getWebSocketChannelNotCreate(session, packet);
                            if (channel == null) {
                                // return Mono.error(() -> new IllegalStateException("WebSocketChannel not exists"));
                                return;
                            }
                            channel.closePassively();
                            return;
                    }

                    DefaultWebSocketChannel channel = getWebSocketChannel(session, packet);

                    // 优雅关闭时的channel重连
                    channel.getAttributes().put("LAST_MESSAGE", request.getMessage());

                    Throwable throwable = null;
                    try {
                        fireOpenEventIfNecessary(session, channel, handlerMethod);
                        Object[] args =
                            ArgumentResolver.resolve(session, channel, packet, handlerMethod);
                        Object bean = handlerMethod.createWithResolvedBean().getBean();
                        Method method = handlerMethod.getMethod();
                        Object result = ReflectionUtils.invokeMethod(method, bean, args);
                        if (result != null) {
                            WebSocketMessageV1 webSocketMessageV1 =
                                ReturnValueResolver.resolve(channel, packet, result, handlerMethod);
                            if (webSocketMessageV1 != null) {
                                WebSocketMessageUtil.fillWebSocketMessage(webSocketMessageV1, packet.getMessageId(),
                                    packet.getService(), packet.getEndpoint(), packet.getPayloadType());
                                webSocketMessageV1.setType(WebSocketMessageType.RESP); // 有返回值的情况强制为resp
                                session.send(webSocketMessageV1);
                            }
                        }
                    } catch (Throwable t) {
                        throwable = t;
                    }

                    if (throwable != null) {
                        Loggers.WEBSOCKET.error("Handle websocket method failed", throwable);
                        SessionEventHandler sessionEventHandler = SessionEventHandler.get(session);
                        sessionEventHandler.fireEvent(Event.ERROR, throwable, channel);
                        // sessionEventHandler.fireEventAndRemove(Event.CLOSE, CloseStatus.NORMAL, channel);
                        WebSocketResponse<?> response = null;
                        if (throwable instanceof HttpStatusWebSocketException) {
                            HttpStatus httpStatus = ((HttpStatusWebSocketException)throwable).getHttpStatus();
                            ErrorCode errorCode = HttpStatusErrorCode.resolve(httpStatus);
                            response = WebSocketResponse.failed(errorCode);
                        } else if (throwable instanceof BusinessException) {
                            BusinessException t = (BusinessException)throwable;
                            response = WebSocketResponse.failed(t.getErrorCode(), t.getArgs());
                        } else if (throwable instanceof ApiException) {
                            ApiException t = (ApiException)throwable;
                            response = WebSocketResponse
                                .failed(new SimpleErrorCode(t.getErrorCode(), t.getErrorInfo(), t.getErrorMessage()));
                            response.setApiId(t.getApiId());
                        }
                        if (response == null) {
                            response =
                                WebSocketResponse.failed(HttpStatusErrorCode.resolve(HttpStatus.INTERNAL_SERVER_ERROR));
                        }
                        writeWebSocketResponse(session, packet, response);
                    }
                }
            };

        webSocketMessageHandler =
            new WebSocketFilter.FilteringWebSocketHandler(webSocketMessageHandler, webSocketFilters);

        return webSocketMessageHandler;
    }

    // TODO session空闲过期？当无channel的时候才会过期，主动close
    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        // TODO spring ping pong
        // TODO codec error
        ServiceWebSocketSession clientWebSocketSession = LocalSessions.getClientWebSocketSession(session);
        WebSocketMessageV1 m = decode(clientWebSocketSession, message);
        WebSocketRequest request = new WebSocketRequest(clientWebSocketSession, m);
        webSocketMessageHandler.handle(request);
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {

        if (Loggers.WEBSOCKET.isDebugEnabled()) {
            Loggers.WEBSOCKET.debug("WebSocketSession initialized, sessionId: {}", session.getId());
        }

        // 连接建立无法立即发送事件，因为是endpoint级别
        // SessionEventHandler sessionEventHandler = SessionEventHandler.get(session);
        // sessionEventHandler.markEvent(Event.OPEN, null);
        // eventHolder.fireEvent(Event.OPENED);
        LocalSessions.registerClientWebSocketSession(session,
            new ClientWebSocketSession(session, codec, serviceWebSocketMessageInterceptors));
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        ServiceWebSocketSession clientWebSocketSession = LocalSessions.getClientWebSocketSession(session);
        SessionEventHandler sessionEventHandler = SessionEventHandler.get(clientWebSocketSession);
        sessionEventHandler.fireEvent(Event.ERROR, exception);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        ServiceWebSocketSession clientWebSocketSession = LocalSessions.getClientWebSocketSession(session);
        SessionEventHandler sessionEventHandler = SessionEventHandler.get(clientWebSocketSession);
        sessionEventHandler.fireEventAndClear(Event.CLOSE, closeStatus);
        clearWebSocketChannel(clientWebSocketSession);
        LocalSessions.deregisterClientWebSocketSession(session);
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    @Override
    public List<String> getSubProtocols() {
        // TODO 不同protocol用不同handler
        // WebSocketSubProtocol webSocketSubProtocol = handlerMethod.getMethodAnnotation(WebSocketSubProtocol.class);
        // if (webSocketSubProtocol != null) {
        // String[] subProtocols = webSocketSubProtocol.value();
        // if (subProtocols.length != 0) {
        // return Arrays.asList(subProtocols);
        // }
        // }
        return defaultSupportedSubProtocols;
    }

    private void fireOpenEventIfNecessary(ServiceWebSocketSession session, WebSocketChannel channel,
                                          HandlerMethod handlerMethod) {
        SessionEventHandler sessionEventHandler = SessionEventHandler.get(session);
        if (sessionEventHandler.registered(channel)) {
            return;
        }
        sessionEventHandler.registerAndFire(channel, () -> initEventHandler(handlerMethod));
        // sessionEventHandler.fireEvent(Event.OPEN, null, endpoint);
    }

    private WebSocketMessageV1 decode(ServiceWebSocketSession session, WebSocketMessage<?> message) {
        WebSocketMessageV1 messageV1 = codec.decode(message);
        return serviceWebSocketMessageInterceptors.interceptMessage(session, messageV1, Stage.CLIENT_RECEIVE);
    }

    private WebSocketPacket parseWebSocketPacket(WebSocketMessageV1 message) {
        return new WebSocketPacket(message.getMessageId(), message.getType(), message.getService(),
            message.getEndpoint(), message.getHeaders(), message.getPayloadType(), message.getPayload());
    }

    private static final String CHANNEL_KEY_PREFIX = "CHANNEL_";

    public static void removeWebSocketChannel(ServiceWebSocketSession session, String endpoint,
        WebSocketChannel channel) {
        String channelKey = CHANNEL_KEY_PREFIX + endpoint;
        session.getAttributes().remove(channelKey, channel);
    }

    public static void clearWebSocketChannel(ServiceWebSocketSession session) {
        for (Map.Entry<String, Object> entry : session.getAttributes().entrySet()) {
            if (entry.getKey().startsWith(CHANNEL_KEY_PREFIX)) {
                session.getAttributes().remove(entry.getKey());
            }
        }
    }

    public static List<DefaultWebSocketChannel> getAllWebSocketChannels(ServiceWebSocketSession session) {
        List<DefaultWebSocketChannel> channels = new ArrayList<>();
        for (Map.Entry<String, Object> entry : session.getAttributes().entrySet()) {
            if (entry.getKey().startsWith(CHANNEL_KEY_PREFIX)) {
                channels.add((DefaultWebSocketChannel)session.getAttributes().get(entry.getKey()));
            }
        }
        return channels;
    }

    private DefaultWebSocketChannel getWebSocketChannelNotCreate(ServiceWebSocketSession session,
        WebSocketPacket packet) {
        String channelKey = CHANNEL_KEY_PREFIX + packet.getEndpoint();
        return (DefaultWebSocketChannel)session.getAttributes().get(channelKey);
    }

    // endpoint level
    private DefaultWebSocketChannel getWebSocketChannel(ServiceWebSocketSession session, WebSocketPacket packet) {
        String channelKey = CHANNEL_KEY_PREFIX + packet.getEndpoint();
        DefaultWebSocketChannel channel = (DefaultWebSocketChannel)session.getAttributes().get(channelKey);
        if (channel == null) {
            synchronized (session) {
                channel = (DefaultWebSocketChannel)session.getAttributes().get(channelKey);
                if (channel == null) {
                    channel = new DefaultWebSocketChannel(session, packet.getMessageId(), packet.getService(),
                        packet.getEndpoint(), packet.getPayloadType());
                    session.getAttributes().put(channelKey, channel);
                }
            }
        }
        if (channel.isClosed()) {
            removeWebSocketChannel(session, packet.getEndpoint(), channel);
            return getWebSocketChannel(session, packet);
        }
        return channel;
    }

    private WebSocketEventHandler initEventHandler(HandlerMethod handlerMethod) {
        WebSocketEvent webSocketEvent = handlerMethod.getMethodAnnotation(WebSocketEvent.class);
        if (webSocketEvent == null) {
            return null;
        }

        Class<? extends WebSocketEventHandler> handlerClass = webSocketEvent.handler();
        return BeanUtils.instantiateClass(handlerClass);
    }

    private void writeWebSocketResponse(ServiceWebSocketSession session, WebSocketPacket packet,
        WebSocketResponse<?> response) throws IOException {

        WebSocketMessageV1 webSocketMessageV1 = new WebSocketMessageV1();
        webSocketMessageV1.setMessageId(packet.getMessageId());
        webSocketMessageV1.setType(WebSocketMessageType.RESP);
        webSocketMessageV1.setService(packet.getService());
        webSocketMessageV1.setEndpoint(packet.getEndpoint());
        webSocketMessageV1.setPayloadType(packet.getPayloadType());
        WebSocketMessageUtil.setPayload(webSocketMessageV1, packet.getPayloadType(), response);
        session.send(webSocketMessageV1);
    }
}
