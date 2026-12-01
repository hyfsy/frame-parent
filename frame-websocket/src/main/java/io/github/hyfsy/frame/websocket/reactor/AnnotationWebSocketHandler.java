
package io.github.hyfsy.frame.websocket.reactor;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.reactive.socket.CloseStatus;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;

import io.github.hyfsy.frame.api.ApiException;
import io.github.hyfsy.frame.api.BusinessException;
import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.SimpleErrorCode;
import io.github.hyfsy.frame.websocket.Loggers;
import io.github.hyfsy.frame.websocket.api.*;
import io.github.hyfsy.frame.websocket.api.reactor.*;
import io.github.hyfsy.frame.websocket.api.reactor.annotation.WebSocketEvent;
import io.github.hyfsy.frame.websocket.reactor.event.Event;
import io.github.hyfsy.frame.websocket.reactor.event.SessionEventHandler;
import io.github.hyfsy.frame.websocket.reactor.interceptor.ServiceWebSocketMessageInterceptors;
import io.github.hyfsy.frame.websocket.reactor.session.ClientWebSocketSession;
import io.github.hyfsy.frame.websocket.reactor.session.LocalSessions;
import io.github.hyfsy.frame.websocket.util.WebSocketMessageUtil;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class AnnotationWebSocketHandler implements WebSocketHandler {

    private final Map<String, HandlerMethod> mappings;
    private final List<String> defaultSupportedSubProtocols;
    private final WebSocketMessageCodec<WebSocketMessage> codec;
    private final List<WebSocketWebFilter> webSocketWebFilters;
    private final ServiceWebSocketMessageInterceptors serviceWebSocketMessageInterceptors;
    private final WebSocketWebFilter.WebSocketMessageHandler webSocketMessageHandler;

    public AnnotationWebSocketHandler(Map<String, HandlerMethod> mappings, List<String> defaultSupportedSubProtocols,
        WebSocketMessageCodec<WebSocketMessage> codec, List<WebSocketWebFilter> webSocketWebFilters,
        ServiceWebSocketMessageInterceptors serviceWebSocketMessageInterceptors) {
        this.mappings = mappings;
        this.defaultSupportedSubProtocols = defaultSupportedSubProtocols;
        this.codec = codec;
        this.webSocketWebFilters = webSocketWebFilters;
        this.serviceWebSocketMessageInterceptors = serviceWebSocketMessageInterceptors;
        this.webSocketMessageHandler = getWebSocketMessageHandler();
    }

    @Override
    public Mono<Void> handle(WebSocketSession session) {

        if (Loggers.WEBSOCKET.isDebugEnabled()) {
            Loggers.WEBSOCKET.debug("WebSocketSession initialized, sessionId: {}", session.getId());
        }

        ClientWebSocketSession clientWebSocketSession =
            new ClientWebSocketSession(session, codec, serviceWebSocketMessageInterceptors);
        LocalSessions.registerClientWebSocketSession(session, clientWebSocketSession);
        doOnConnected(clientWebSocketSession);
        return session.receive().flatMap(m -> {
            // TODO spring ping pong
            // TODO codec error
            WebSocketMessageV1 message = decode(clientWebSocketSession, m);
            WebSocketWebRequest request = new WebSocketWebRequest(clientWebSocketSession, message);
            // return doHandle(session, message);
            return webSocketMessageHandler.handle(request);
        }).doOnError(e -> {
            doOnError(clientWebSocketSession, e);
        }).doOnComplete(() -> {
            doOnComplete(clientWebSocketSession);
        }).then();
    }

    private WebSocketWebFilter.WebSocketMessageHandler getWebSocketMessageHandler() {
        WebSocketWebFilter.WebSocketMessageHandler webSocketMessageHandler =
            new WebSocketWebFilter.WebSocketMessageHandler() {
                @Override
                public Mono<Void> handle(WebSocketWebRequest request) {
                    return doHandle(request);
                }
            };

        webSocketMessageHandler =
            new WebSocketWebFilter.FilteringWebSocketHandler(webSocketMessageHandler, webSocketWebFilters);

        return webSocketMessageHandler;
    }

    // TODO session空闲过期？当无channel的时候才会过期，主动close
    public Mono<Void> doHandle(WebSocketWebRequest request) {
        ServiceWebSocketSession session = request.getSession();
        WebSocketMessageV1 message = request.getMessage();

        WebSocketPacket packet = parseWebSocketPacket(message);
        if (Loggers.WEBSOCKET.isDebugEnabled()) {
            Loggers.WEBSOCKET.debug("Received message: " + packet);
        }

        String endpoint = packet.getEndpoint();
        HandlerMethod handlerMethod = mappings.get(endpoint);
        if (handlerMethod == null) {
            Loggers.WEBSOCKET.warn("Websocket endpoint method not found, endpoint: {}", endpoint);
            return writeWebSocketResponse(session, packet,
                WebSocketResponse.failed(HttpStatusErrorCode.resolve(HttpStatus.NOT_FOUND)));
        }

        // 主动通知关闭情况
        WebSocketMessageType type = packet.getType();
        switch (type) {
            case PING:
            case PONG:
                return Mono.empty();
            case REQ:
            case RESP:
                break;
            case CLOSE:
                return Mono.empty();
            case CHANNEL_CLOSE:
                DefaultWebSocketChannel channel = getWebSocketChannelNotCreate(session, packet);
                if (channel == null) {
                    // return Mono.error(() -> new IllegalStateException("WebSocketChannel not exists"));
                    return Mono.empty();
                }
                return channel.closePassively();
        }

        DefaultWebSocketChannel channel = getWebSocketChannel(session, packet);

        return fireOpenEventIfNecessary(session, channel, handlerMethod)
            .then(ArgumentResolver.resolve(session, channel, packet, handlerMethod)) //
            .flatMap(args -> {
                Object bean = handlerMethod.createWithResolvedBean().getBean();
                Method method = handlerMethod.getMethod();
                Object result = ReflectionUtils.invokeMethod(method, bean, args);
                if (result != null) {
                    return Mono.just(result);
                }
                return Mono.empty();
            }).flatMap(result -> {
                Object returnMessage = ReturnValueResolver.resolve(channel, packet, result, handlerMethod);
                if (returnMessage instanceof Mono) {
                    Mono<?> mono = (Mono<?>)returnMessage;
                    return mono.flatMap(r -> {
                        WebSocketMessageV1 webSocketMessageV1 = (WebSocketMessageV1)r;
                        return writeReturnMessage(session, packet, webSocketMessageV1);
                    });
                } else if (returnMessage instanceof Flux) {
                    Flux<?> flux = (Flux<?>)returnMessage;
                    return flux.flatMap(r -> {
                        WebSocketMessageV1 webSocketMessageV1 = (WebSocketMessageV1)r;
                        return writeReturnMessage(session, packet, webSocketMessageV1);
                    }).then();
                } else if (returnMessage instanceof WebSocketMessageV1) {
                    WebSocketMessageV1 webSocketMessageV1 = (WebSocketMessageV1)returnMessage;
                    return writeReturnMessage(session, packet, webSocketMessageV1);
                }
                return Mono.empty();
            }).onErrorResume(throwable -> {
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
                    response = WebSocketResponse.failed(HttpStatusErrorCode.resolve(HttpStatus.INTERNAL_SERVER_ERROR));
                }
                return writeWebSocketResponse(session, packet, response);
            });
    }

    public void doOnConnected(ServiceWebSocketSession session) {
        afterConnectionEstablished(session);
    }

    public void doOnError(ServiceWebSocketSession session, Throwable t) {
        Loggers.WEBSOCKET.error("Handle websocket message failed", t);
        handleTransportError(session, t);
        afterConnectionClosed(session, new CloseStatus(CloseStatus.SERVER_ERROR.getCode(), t.getMessage()));
    }

    public void doOnComplete(ServiceWebSocketSession session) {
        afterConnectionClosed(session, CloseStatus.NORMAL);
        LocalSessions.deregisterServerWebSocketSession(session);
    }

    // @Override
    public void afterConnectionEstablished(ServiceWebSocketSession session) {
        // 连接建立无法立即发送事件，因为是endpoint级别
        // SessionEventHandler sessionEventHandler = SessionEventHandler.get(session);
        // sessionEventHandler.markEvent(Event.OPEN, null);
        // eventHolder.fireEvent(Event.OPENED);
    }

    // @Override
    public void handleTransportError(ServiceWebSocketSession session, Throwable exception) {
        SessionEventHandler sessionEventHandler = SessionEventHandler.get(session);
        sessionEventHandler.fireEvent(Event.ERROR, exception);
    }

    // @Override
    public void afterConnectionClosed(ServiceWebSocketSession session, CloseStatus closeStatus) {
        SessionEventHandler sessionEventHandler = SessionEventHandler.get(session);
        sessionEventHandler.fireEventAndClear(Event.CLOSE, closeStatus);
        clearWebSocketChannel(session);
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

    private Mono<Void> fireOpenEventIfNecessary(ServiceWebSocketSession session, WebSocketChannel channel,
        HandlerMethod handlerMethod) {
        SessionEventHandler sessionEventHandler = SessionEventHandler.get(session);
        if (!sessionEventHandler.registered(channel)) {
            sessionEventHandler.registerAndFire(channel, () -> initEventHandler(handlerMethod));
            // sessionEventHandler.fireEvent(Event.OPEN, null, endpoint);
        }
        return Mono.empty();
    }

    private WebSocketMessageV1 decode(ServiceWebSocketSession session, WebSocketMessage message) {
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

    private Mono<Void> writeReturnMessage(ServiceWebSocketSession session, WebSocketPacket packet,
        WebSocketMessageV1 message) {
        WebSocketMessageV1 webSocketMessageV1 = message;
        WebSocketMessageUtil.fillWebSocketMessage(webSocketMessageV1, packet.getMessageId(), packet.getService(),
            packet.getEndpoint(), packet.getPayloadType());
        webSocketMessageV1.setType(WebSocketMessageType.RESP); // 有返回值的情况强制为resp
        return session.send(webSocketMessageV1);
    }

    private Mono<Void> writeWebSocketResponse(ServiceWebSocketSession session, WebSocketPacket packet,
        WebSocketResponse<?> response) {

        WebSocketMessageV1 webSocketMessageV1 = new WebSocketMessageV1();
        webSocketMessageV1.setMessageId(packet.getMessageId());
        webSocketMessageV1.setType(WebSocketMessageType.RESP);
        webSocketMessageV1.setService(packet.getService());
        webSocketMessageV1.setEndpoint(packet.getEndpoint());
        webSocketMessageV1.setPayloadType(packet.getPayloadType());
        WebSocketMessageUtil.setPayload(webSocketMessageV1, packet.getPayloadType(), response);
        return session.send(webSocketMessageV1);
    }
}
