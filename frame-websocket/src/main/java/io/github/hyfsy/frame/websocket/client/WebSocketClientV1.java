//
// package io.github.hyfsy.frame.websocket.client;
//
// import java.net.InetSocketAddress;
// import java.net.URI;
// import java.util.*;
// import java.util.concurrent.ConcurrentHashMap;
//
// import io.github.hyfsy.frame.websocket.Loggers;
// import io.github.hyfsy.frame.websocket.api.*;
// import io.github.hyfsy.frame.websocket.api.discovery.WebSocketServiceDiscoveryClient;
// import io.github.hyfsy.frame.websocket.api.gateway.GatewayWebSocketHeadersFilter;
// import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;
// import io.github.hyfsy.frame.websocket.config.WebSocketProperties;
// import io.github.hyfsy.frame.websocket.gateway.*;
// import io.github.hyfsy.frame.websocket.reactor.interceptor.ServiceWebSocketMessageInterceptors;
// import io.github.hyfsy.frame.websocket.reactor.session.LocalSessions;
// import io.github.hyfsy.frame.websocket.reactor.session.ServerWebSocketSession;
// import io.github.hyfsy.frame.websocket.util.WebSocketMessageUtil;
// import io.netty.handler.codec.http.websocketx.WebSocketHandshakeException;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.cloud.gateway.config.LoadBalancerProperties;
// import org.springframework.core.io.buffer.DataBuffer;
// import org.springframework.http.HttpHeaders;
// import org.springframework.http.HttpStatus;
// import org.springframework.util.CollectionUtils;
// import org.springframework.web.reactive.socket.HandshakeInfo;
// import org.springframework.web.reactive.socket.WebSocketHandler;
// import org.springframework.web.reactive.socket.WebSocketMessage;
// import org.springframework.web.reactive.socket.WebSocketSession;
// import org.springframework.web.reactive.socket.client.WebSocketClient;
//
// import org.springframework.web.util.UriComponentsBuilder;
// import reactor.core.publisher.Mono;
// import reactor.core.scheduler.Schedulers;
//
// public class WebSocketClientV1 {
//
//     private static final WebSocketLogger logger = WebSocketLogger.getInstance();
//
//     private static final String REMOTE_HOST = "REMOTE_HOST";
//     private static final String SERVICE = "SERVICE";
//     private static final String DEFAULT_PAYLOAD_TYPE = "DEFAULT_PAYLOAD_TYPE";
//     private static final PayloadType defaultPayloadType = PayloadType.TEXT;
//
//     private static final String GATEWAY_WEBSOCKET_UPSTREAM_SESSIONS = "GATEWAY_WEBSOCKET_UPSTREAM_SESSIONS";
//
//     public final String clientId = UUID.randomUUID().toString();
//
//     @Autowired
//     private WebSocketProperties webSocketProperties;
//     @Autowired
//     private LoadBalancerProperties loadBalancerProperties;
//     @Autowired
//     private ServiceWebSocketMessageInterceptors serviceWebSocketMessageInterceptors;
//     @Autowired
//     private WebSocketMessageCodec<WebSocketMessage> codec;
//     @Autowired
//     private WebSocketClient webSocketClient;
//     @Autowired(required = false)
//     private List<GatewayWebSocketHeadersFilter> headersFilters = new ArrayList<>();
//     @Autowired
//     private WebSocketServiceDiscoveryClient webSocketServiceDiscoveryClient;
//
//     private Map<String, GatewayWebSocketSession> sessions = new ConcurrentHashMap<>();
//
//
//     private URI getUrl(URI uri, HttpHeaders headers, String serviceId, String serviceEndpoint) {
//
//         // TODO 会话粘连 or 一致性哈希
//         // TODO 服务变动移除已建立的连接，如泳道场景
//
//         URI url = webSocketServiceDiscoveryClient.findWebSocketService(uri, headers, serviceId, serviceEndpoint);
//
//         if (url == null) {
//             return null;
//         }
//
//         // if (!serviceEndpoint.startsWith("/")) {
//         // serviceEndpoint = "/" + serviceEndpoint;
//         // }
//
//         URI finalUrl = UriComponentsBuilder.fromUri(url)
//                 // .replacePath(webSocketProperties.getGateway().getUpstreamApiPrefix() + serviceEndpoint) // v1
//                 .replacePath(webSocketProperties.getGateway().getUpstreamApiPath()) // v2
//                 .build(false).toUri();
//
//         return finalUrl;
//     }
//
//     public Mono<?> execute(URI url, HttpHeaders headers) {
//
//         HttpHeaders filtered = new HttpHeaders();
//         headers.entrySet().stream()
//                 // filtered.remove("Sec-WebSocket-Extensions");
//                 .filter(entry -> !entry.getKey().toLowerCase().startsWith("sec-websocket"))
//                 .forEach(header -> filtered.addAll(header.getKey(), header.getValue()));
//         for (GatewayWebSocketHeadersFilter headersFilter : headersFilters) {
//             headersFilter.filter(filtered, null);
//         }
//         List<String> subProtocols = headers.get("Sec-WebSocket-Protocol");
//         if (!CollectionUtils.isEmpty(subProtocols)) {
//             filtered.put("Sec-WebSocket-Protocol", subProtocols);
//         }
//
//         String service = message.getService();
//         PayloadType defaultPayloadType = message.getPayloadType();
//
//         URI url = getUrl(handshakeInfo.getUri(), filtered, service, null);
//
//         if (url == null) {
//             return Mono.error(() -> new HttpStatusWebSocketException(HttpStatus.SERVICE_UNAVAILABLE,
//                     "Unable to find instance for service: " + service));
//         }
//
//         return Mono.create(sink -> {
//
//             String upStreamSessionKey = getUpStreamSessionKey(service);
//
//             webSocketClient.execute(url, headers, new WebSocketHandler() {
//
//                 @Override
//                 public List<String> getSubProtocols() {
//                     return webSocketProperties.getSupportedSubProtocols();
//                 }
//
//                 private void initSession(ServiceWebSocketSession session, WebSocketMessageV1 message){
//
//                     Object o = session.getAttributes().get(SERVICE);
//                     if (o == null) {
//                         session.getAttributes().put(REMOTE_HOST, url.getHost() + ":" + url.getPort());
//                         session.getAttributes().put(SERVICE, message.getService());
//                         session.getAttributes().put(DEFAULT_PAYLOAD_TYPE, defaultPayloadType);
//                     }
//
//                 }
//
//                 @Override
//                 public Mono<Void> handle(WebSocketSession upstreamSession) {
//
//                     ServerWebSocketSession serverWebSocketSession = new ServerWebSocketSession(upstreamSession, codec, serviceWebSocketMessageInterceptors);
//                     LocalSessions.registerServerWebSocketSession(upstreamSession, serverWebSocketSession);
//
//                     serverWebSocketSession.getAttributes().put(REMOTE_HOST, url.getHost() + ":" + url.getPort());
//                     serverWebSocketSession.getAttributes().put(SERVICE, service);
//                     serverWebSocketSession.getAttributes().put(DEFAULT_PAYLOAD_TYPE, defaultPayloadType);
//
//                     Loggers.WEBSOCKET.info("Upstream connect success, host: {}:{}", url.getHost(), url.getPort());
//
//                     // TODO 上游session过期机制？
//                     // addSessionToExpirationCheckTask(serverWebSocketSession);
//
//                     sink.success(serverWebSocketSession);
//
//                     return upstreamSession.receive().flatMap(m -> {
//                                 WebSocketMessage.Type type = m.getType();
//                                 switch (type) {
//                                     case PING:
//                                         // TODO
//                                         // System.out.println("PING");
//                                         // send(session, session.pongMessage(f -> f.wrap(getPongPayload())));
//                                         // board
//                                         return Mono.empty();
//                                     case PONG:
//                                         // TODO
//                                         // System.out.println("PONG");
//                                         // board
//                                         return Mono.empty();
//                                     case BINARY:
//                                     case TEXT:
//                                         return decode(m, Stage.UPSTREAM_RECEIVE);
//                                     default:
//                                         throw new IllegalStateException(type.name());
//                                 }
//                             }).map(message -> serviceWebSocketMessageInterceptors
//                                     .interceptMessage(getGatewayWsSession(session, message), message, Stage.UPSTREAM_RECEIVE))
//                             .flatMap(message -> {
//
//                                 // 接受新消息继续发送旧的session
//                                 // 创建一个新的session
//                                 // 创建成功，将原session移除（不close，由服务端自行close？手动关闭原session，服务端没处理完的情况）
//                                 // 创建失败，标记移除标记，新消息返回503，从session中移除当前gwsession
//
//                                 WebSocketMessageType type = message.getType();
//                                 switch (type) {
//                                     case PING:
//                                     case PONG:
//                                         // System.out.println(type);
//                                         return Mono.empty();
//                                     // s端只是发送信号，不会进行实际处理，统一由c端负责
//                                     case CHANNEL_CLOSE:
//                                         // 消息直接发给c端
//                                         // TODO 后端直接重启的情况，不会发送通知c端channel被关闭
//                                         break;
//                                     // WebSocketMessageV1 channelCloseMessage = createChannelCloseMessage(message);
//                                     // GatewayWebSocketSession gatewayWsSession = getGatewayWsSession(session, message);
//                                     // gatewayWsSession.send(channelCloseMessage).doOnError(e -> {
//                                     // logger.error(Stage.UPSTREAM_SEND,
//                                     // "Channel close failed, messageId: {}, serviceId: {}, endpoint: {}",
//                                     // channelCloseMessage.getMessageId(), channelCloseMessage.getService(),
//                                     // channelCloseMessage.getEndpoint());
//                                     // }).subscribeOn(Schedulers.elastic()).subscribe();
//                                     // return Mono.empty();
//                                     case CLOSE:
//                                         // 避免重复处理
//                                         if (message.getHeaders().get("CLOSE_PROCESSED") != null) {
//                                             return Mono.empty();
//                                         }
//                                 }
//
//                                 GatewayWebSocketSession gatewayWsSession = getGatewayWsSession(session, message);
//                                 gatewayWsSession.touch();
//
//                                 return Mono.just(message);
//                             }).doOnNext(m -> {
//                                 send(session, m);
//                             }).doOnError(e -> {
//                                 logger.error(Stage.UPSTREAM_RECEIVE, "Upstream message receive error, ip: {}",
//                                         getRemoteIp(serverWebSocketSession), e);
//                             }).doOnTerminate(() -> {
//                                 // removeSessionFromExpirationCheckTask(serverWebSocketSession);
//                                 // closeGatewayWsSession(session, service);
//
//                                 Map<String, GatewayWebSocketSession> gatewayWsSessions = getGatewayWsSessions();
//                                 DefaultGatewayWebSocketSession gatewayWebSocketSession =
//                                         (DefaultGatewayWebSocketSession)gatewayWsSessions.get(upStreamSessionKey);
//                                 boolean notSwitched = gatewayWebSocketSession.getUpstreamSession() == serverWebSocketSession;
//                                 if (notSwitched) {
//                                     // 从大到小，顺序加锁
//                                     synchronized (gatewayWsSessions) {
//                                         synchronized (gatewayWebSocketSession.getUpstreamSessionLock()) {
//                                             notSwitched = gatewayWebSocketSession.getUpstreamSession() == serverWebSocketSession;
//                                             if (notSwitched) {
//                                                 removeGatewayWsSession(session, service); // 上游自动断开了删除
//                                             }
//                                         }
//                                     }
//                                 }
//
//                                 logger.info(Stage.UPSTREAM_RECEIVE, "Upstream connection terminated, ip: {}",
//                                         getRemoteIp(serverWebSocketSession));
//
//                                 // 下游关闭会触发上游关闭，而下游关闭了无需再发送消息，仅上游关闭才需要发送
//                                 if (session.getAttributes().get("CLOSED") == null
//                                         && serverWebSocketSession.getAttributes().get("GRACE_CLOSE") == null) {
//                                     WebSocketMessageV1 closeMessage = createCloseMessage(serverWebSocketSession);
//                                     send(session, closeMessage);
//                                 }
//                                 LocalSessions.deregisterServerWebSocketSession(upstreamSession);
//                             }).then();
//                 }
//             }).doOnError(e -> {
//                 // 重连情况出错，也要发送close给前端
//                 DefaultGatewayWebSocketSession gatewayWsSession =
//                         (DefaultGatewayWebSocketSession)getGatewayWsSession(session, message);
//                 ServiceWebSocketSession upstreamSession = gatewayWsSession.getUpstreamSession();
//                 if (upstreamSession != null) {
//                     if (upstreamSession.getAttributes().get("GRACE_CLOSE") != null) {
//                         WebSocketMessageV1 closeMessage = createCloseMessage(upstreamSession);
//                         send(closeMessage);
//                     }
//                 }
//                 sink.error(e);
//             }).doOnTerminate(() -> {
//                 // logger.info(Stage.UPSTREAM_SEND, "Upstream websocket connection terminated, ip: {}",
//                 // getRemoteIp(session));
//                 // sink.success();
//             }).subscribeOn(Schedulers.elastic()).subscribe();
//         });
//         // return Mono.empty();
//     }
//
//     private Mono<WebSocketMessageV1> decode(WebSocketMessage m, Stage stage) {
//         DataBuffer buffer = m.getPayload();
//         int readIdx = buffer.readPosition();
//         WebSocketMessageV1 message = null;
//         try {
//             message = codec.decode(m);
//         } catch (WebSocketMessageCodecException e) {
//             WebSocketLogger.getInstance().error(stage, "decode message error", e);
//             WebSocketMessageV1 webSocketMessageV1 = createGatewayWsMessageV1(DataTypeMapper.getMessageType(m.getType()),
//                     WebSocketResponse.failed(HttpStatusErrorCode.resolve(HttpStatus.BAD_REQUEST)));
//             webSocketMessageV1.setService("codec_error");
//             webSocketMessageV1.setEndpoint("/codec_error");
//             send(webSocketMessageV1);
//             return Mono.empty();
//         } finally {
//             buffer.readPosition(readIdx);
//         }
//
//         if (message.getService() == null || message.getEndpoint() == null) {
//             WebSocketMessageV1 webSocketMessageV1 = createGatewayWsMessageV1(DataTypeMapper.getMessageType(m.getType()),
//                     message, WebSocketResponse.failed(HttpStatusErrorCode.resolve(HttpStatus.BAD_REQUEST)));
//             send(webSocketMessageV1);
//             return Mono.empty();
//         }
//
//         return Mono.just(message);
//     }
//
//     private void send(WebSocketMessageV1 message) {
//         // TODO
//     }
//
//     private String getUpStreamSessionKey(String serviceId) {
//         // String serviceId = message.getService();
//         // String endpoint = message.getEndpoint();
//         // return serviceId + "#" + endpoint;
//         return serviceId;
//     }
//
//     private void removeGatewayWsSession(String serviceId) {
//         String upStreamSessionKey = getUpStreamSessionKey(serviceId);
//         Map<String, GatewayWebSocketSession> gatewayWsSessions = getGatewayWsSessions();
//         synchronized (gatewayWsSessions) {
//             GatewayWebSocketSession gatewayWebSocketSession = gatewayWsSessions.remove(upStreamSessionKey);
//             if (gatewayWebSocketSession != null) {
//                 gatewayWebSocketSession.invalidate();
//             }
//         }
//     }
//
//     private Map<String, GatewayWebSocketSession> getGatewayWsSessions() {
//         return sessions;
//     }
//
//     private GatewayWebSocketSession getGatewayWsSession(ServiceWebSocketSession session, WebSocketMessageV1 message) {
//         Map<String, GatewayWebSocketSession> upStreamSessions = getGatewayWsSessions();
//         String upStreamSessionKey = getUpStreamSessionKey(message.getService());
//         GatewayWebSocketSession upstreamWebSocketSession = upStreamSessions.get(upStreamSessionKey);
//         if (upstreamWebSocketSession == null) {
//             synchronized (upStreamSessions) {
//                 upstreamWebSocketSession = upStreamSessions.get(upStreamSessionKey);
//                 if (upstreamWebSocketSession == null) {
//                     upstreamWebSocketSession = createGatewayWsSession(session, message);
//                     upStreamSessions.put(upStreamSessionKey, upstreamWebSocketSession);
//                 }
//             }
//         }
//         return upstreamWebSocketSession;
//     }
//
//     private GatewayWebSocketSession createGatewayWsSession(ServiceWebSocketSession session, WebSocketMessageV1 messageV1) {
//
//         WebSocketMessageV1 message = copy(messageV1);
//
//         PayloadType defaultPayloadType = message.getPayloadType();
//         DefaultGatewayWebSocketSession upstreamWebSocketSession = new DefaultGatewayWebSocketSession(null, message.getService());
//         Runnable onExpired = () -> {
//             // TODO gwSession has been expired
//             WebSocketLogger.getInstance().warn(Stage.UPSTREAM_SEND, "Unable to find instance for service: {}",
//                     message.getService());
//             WebSocketResponse<?> response;
//             if (loadBalancerProperties.isUse404()) {
//                 response = WebSocketResponse.failed(HttpStatusErrorCode.resolve(HttpStatus.NOT_FOUND));
//             } else {
//                 response = WebSocketResponse.failed(HttpStatusErrorCode.resolve(HttpStatus.SERVICE_UNAVAILABLE));
//             }
//             send(createGatewayWsMessageV1(defaultPayloadType, message, response));
//             removeGatewayWsSession(message.getService());
//         };
//
//         upstreamWebSocketSession.setOnExpired(onExpired);
//         upstreamWebSocketSession.setSwitchFunction(new SwitchFunction() {
//             @Override
//             public Mono<ServiceWebSocketSession> webSocketSessionInitializer() {
//                 return initGatewayWsSession(message);
//             }
//
//             @Override
//             public void onInitializeError(Throwable t) {
//                 if (t instanceof WebSocketHandshakeException) {
//                     logger.error(Stage.UPSTREAM_SEND, "Upstream handshake error, service: {}, ip: {}",
//                             message.getService(), getRemoteIp(session), t);
//                     // if (t.getMessage().startsWith("Invalid handshake response getStatus: ")) {
//                     // String msg = t.getMessage();
//                     // String responseStatusString = msg.substring(msg.indexOf(": ") + 2);
//                     // int code = Integer.parseInt(responseStatusString.split(" ")[0]);
//                     // HttpStatus resolvedHttpStatus = HttpStatus.resolve(code);
//                     // if (resolvedHttpStatus == null)
//                     // resolvedHttpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
//                     // SimpleErrorCode errorCode =
//                     // new SimpleErrorCode(code, t.getMessage(), resolvedHttpStatus.getReasonPhrase());
//                     // send(session, createGatewayWsMessageV1(message.getPayloadType(), message,
//                     // WebSocketResponse.failed(errorCode)));
//                     // }
//                     return;
//                 }
//                 Loggers.WEBSOCKET.error("Upstream session initialize failed for service: {}", message.getService(), t);
//             }
//
//             @Override
//             public void onSwitchError(Throwable t) {
//                 SwitchFunction.super.onSwitchError(t);
//                 onExpired.run(); // 切换出错，需要提示给c端
//             }
//         });
//         if (Loggers.WEBSOCKET.isDebugEnabled()) {
//             Loggers.WEBSOCKET.debug("Start switch session from client initialization, sessionId: {}", session.getId());
//         }
//         upstreamWebSocketSession.switchUpstreamSession(false);
//         return upstreamWebSocketSession;
//     }
//
//     private String getRemoteIp(ServiceWebSocketSession session) {
//         HandshakeInfo handshakeInfo = session.getRawSession().getHandshakeInfo();
//         InetSocketAddress remoteAddress = handshakeInfo.getRemoteAddress();
//         if (remoteAddress == null) {
//             String remoteHost = (String)session.getAttributes().get(REMOTE_HOST);
//             if (remoteHost == null) {
//                 return "UNKNOWN";
//             }
//             return remoteHost;
//         }
//         return remoteAddress.getHostString();
//     }
//
//     private WebSocketMessageV1 copy(WebSocketMessageV1 messageV1) {
//         WebSocketMessageV1 message = new WebSocketMessageV1();
//         message.setMessageId(messageV1.getMessageId());
//         message.setType(messageV1.getType());
//         message.setService(messageV1.getService());
//         message.setEndpoint(messageV1.getEndpoint());
//         message.setHeaders(new HashMap<>(messageV1.getHeaders()));
//         message.setPayloadType(messageV1.getPayloadType());
//         message.setPayload(messageV1.getPayload());
//         return message;
//     }
//
//     private Mono<ServiceWebSocketSession> initGatewayWsSession(WebSocketMessageV1 message) {
//         // TODO
//         return Mono.empty();
//     }
//
//     public static WebSocketMessageV1 createGatewayWsMessageV1(PayloadType type, WebSocketResponse<?> response) {
//         return createGatewayWsMessageV1(type, null, response);
//     }
//
//     public static WebSocketMessageV1 createGatewayWsMessageV1(PayloadType type, WebSocketMessageV1 message,
//                                                               WebSocketResponse<?> response) {
//         WebSocketMessageV1 webSocketMessageV1 = new WebSocketMessageV1();
//         webSocketMessageV1.setType(WebSocketMessageType.RESP);
//         if (message != null) {
//             webSocketMessageV1.setMessageId(message.getMessageId());
//             webSocketMessageV1.setService(message.getService());
//             webSocketMessageV1.setEndpoint(message.getEndpoint());
//         }
//         WebSocketMessageUtil.setPayload(webSocketMessageV1, type, response);
//         return webSocketMessageV1;
//     }
//
//     enum DataTypeMapper {
//
//         TEXT(PayloadType.TEXT, WebSocketMessage.Type.TEXT), //
//         BINARY(PayloadType.BINARY, WebSocketMessage.Type.BINARY), //
//         ;
//
//         private final PayloadType payloadType;
//         private final WebSocketMessage.Type type;
//
//         DataTypeMapper(PayloadType payloadType, WebSocketMessage.Type type) {
//             this.payloadType = payloadType;
//             this.type = type;
//         }
//
//         public static WebSocketMessage.Type getMessageType(PayloadType payloadType) {
//             for (DataTypeMapper value : values()) {
//                 if (value.payloadType == payloadType) {
//                     return value.type;
//                 }
//             }
//             throw new UnsupportedOperationException(payloadType.name());
//         }
//
//         public static PayloadType getMessageType(WebSocketMessage.Type type) {
//             for (DataTypeMapper value : values()) {
//                 if (value.type == type) {
//                     return value.payloadType;
//                 }
//             }
//             throw new UnsupportedOperationException(type.name());
//         }
//
//     }
//
//     public static class Connection {
//
//         public void registerChannel(String endpoint, ChannelHandler channelHandler) {
//
//         }
//     }
//
//     public static class Channel {
//
//     }
//
//     public static class ChannelHandler {
//
//     }
// }
