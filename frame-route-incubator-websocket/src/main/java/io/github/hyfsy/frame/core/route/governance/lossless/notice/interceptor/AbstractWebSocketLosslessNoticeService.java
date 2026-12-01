
package io.github.hyfsy.frame.core.route.governance.lossless.notice.interceptor;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

import io.github.hyfsy.frame.common.concurrent.NamedThreadFactory;
import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConfig;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessState;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.SwitchableWebSocketSession;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageType;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.config.WebSocketProperties;

public abstract class AbstractWebSocketLosslessNoticeService {

    @Autowired
    private WebSocketProperties   webSocketProperties;
    @Autowired
    private LosslessNoticeService losslessNoticeService;
    @Autowired
    private LosslessConfig        losslessConfig;

    public static final String GOAWAY_WEBSOCKET_SESSION_ID = "X-LOSSLESS-GOAWAY-WEBSOCKET-SESSION-ID";

    private void notifyWebSocketSessionTerminating(String sessionId, BiConsumer<String, String> headerConsumer) {
        if (losslessConfig.isEnabled() && LosslessState.isTerminating()) {
            headerConsumer.accept(GOAWAY_WEBSOCKET_SESSION_ID, sessionId);
        }
    }

    private final Map<String, Long> switchingMarkMap = new ConcurrentHashMap<>();
    private final Map<String, Long> reconnectMarkMap = new ConcurrentHashMap<>();

    ExecutorService markerExpirationExecutor = new ThreadPoolExecutor(1, 1, 0L,TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<>(), new NamedThreadFactory("ENDPOINT_EXPIRE_TASK", 1));

    {
        markerExpirationExecutor.submit(this::cleanExpiredMarkerV2);
    }

    private void cleanExpiredMarkerV2() {
        while (!Thread.currentThread().isInterrupted()) {
            // 配置动态
            try {
                Thread.sleep(losslessConfig.getNotice().getBlackEndpointExpireTime() * 1000L);
            } catch (InterruptedException e) {
                if (Loggers.ROUTE.isDebugEnabled()) {
                    Loggers.ROUTE.debug("Clean expired marker interrupted");
                }
                break;
            }
            cleanSwitchingMark();
            cleanReconnectMark();
        }
    }

    private void cleanSwitchingMark() {
        Map<String, Long> map = new HashMap<>(switchingMarkMap);
        long currentTimeMillis = System.currentTimeMillis();
        long blackEndpointExpireTimeMillis = losslessConfig.getNotice().getBlackEndpointExpireTime() * 1000L;
        for (Map.Entry<String, Long> entry : map.entrySet()) {
            Long markBlackTime = entry.getValue();
            if (currentTimeMillis - markBlackTime >= blackEndpointExpireTimeMillis) {
                switchingMarkMap.remove(entry.getKey(), entry.getValue());
            }
        }
    }

    private void cleanReconnectMark() {
        Map<String, Long> map = new HashMap<>(reconnectMarkMap);
        long currentTimeMillis = System.currentTimeMillis();
        long blackEndpointExpireTimeMillis = losslessConfig.getNotice().getBlackEndpointExpireTime() * 1000L;
        for (Map.Entry<String, Long> entry : map.entrySet()) {
            Long markBlackTime = entry.getValue();
            if (currentTimeMillis - markBlackTime >= blackEndpointExpireTimeMillis) {
                reconnectMarkMap.remove(entry.getKey(), entry.getValue());
            }
        }
    }

    public void handleWebSocketSessionTerminatingNotice(Function<String, String> headerProvider, Consumer<String> handler) {

        String goAwaySessionId = headerProvider.apply(GOAWAY_WEBSOCKET_SESSION_ID);
        if (!StringUtils.hasText(goAwaySessionId)) {
            return;
        }
        handler.accept(goAwaySessionId);
    }

    // @Override
    public WebSocketMessageV1 intercept(String sessionId, Object session, Map<String, Object> sessionAttributes, WebSocketMessageV1 message, Stage stage) {

        if (stage == Stage.CLIENT_SEND) {

            losslessNoticeService.notifyTerminating((k, v) -> message.getHeaders().put(k, v));

            if (sessionId != null) {

                notifyWebSocketSessionTerminating(sessionId, (k, v) -> message.getHeaders().put(k, v));

            }

        } else if (stage == Stage.UPSTREAM_SEND) {

            losslessNoticeService.notifyEndpoint((k, v) -> message.getHeaders().put(k, v));

        } else if (stage == Stage.UPSTREAM_RECEIVE) {

            losslessNoticeService.handleTerminatingNotice(k -> message.getHeaders().get(k));

            if (session != null) {

                handleWebSocketSessionTerminatingNotice(k -> message.getHeaders().get(k), goAwaySessionId -> {

                    // 优雅关闭
                    // 1、s端宕机，c端发送close给前端
                    // 2、s端优雅下线，c端获取当前session所有的channel，重连并开启所有channel，无channel则无需重连等操作
                    // 3、重连出错，也要发送close给前端
                    // closeGatewayWsSession(session, message.getService());
                    // s端主动通知c端关闭，无需返回任何消息给client
                    // 需要返回，同步通知给c端，让c端做close的处理
                    sessionAttributes.put("GRACE_CLOSE", true);

                    // 下游连接自动切换

                    // FIXME 已发送close消息后，c端又发送消息，且还未switch，此时这条消息还是连着原来的session，且不会做切换
                    // FIXME 灰度机器重连，不考虑，等用户自己断开

                    if (webSocketProperties.getGateway().isSupportChannelReconnect()) {

                        // TODO switch失败不处理，直接返回给前端，目前不返回close消息，返回503消息，支持通知到前端close功能，暂时不处理该问题
                        // 自动过期释放，不主动关闭，防止s端还有消息要推送
                        // switch失败的情况返回503消息，c端处理后续s端的消息时需要注意
                        // boolean success =
                        // if (session instanceof SwitchableWebSocketSession) {
                        //     System.err.println("interceptor switch session");
                        //     ((SwitchableWebSocketSession) session).switchUpstreamSession(false);
                        // }
                        // // 获取switch结果，成功则发消息，失败则不再执行，直接返回close消息
                        // // if (success) {
                        if (message.getType() == WebSocketMessageType.CLOSE) {
                            message.getHeaders().put("CLOSE_PROCESSED", "true");
                        }

                        // 上游连接切换
                        // 第一次switch后，sessionId会变为新的上游会话的ID，非原来session的ID，所以key使用goAwaySessionId
                        switchingMarkMap.compute(goAwaySessionId, (k, v) -> {
                            // 更新session
                            if (v == null) {
                                // executor.submit(switchFunction);
                                if (session instanceof SwitchableWebSocketSession) {
                                    if (Loggers.ROUTE.isDebugEnabled()) {
                                        Loggers.ROUTE.debug("Terminating notice start switch session from upstream, sessionId: {}", k);
                                    }
                                    ((SwitchableWebSocketSession) session).switchUpstreamSession(false);
                                }
                            }
                            return System.currentTimeMillis();
                        });

                        // 上游channel重连
                        reconnectMarkMap.compute(goAwaySessionId, (k, v) -> {
                            // 获取switch结果，成功则发消息，失败则不再执行，直接返回close消息
                            // if (success) {
                            if (Loggers.ROUTE.isDebugEnabled()) {
                                Loggers.ROUTE.debug("Terminating notice process channel reconnect, message: {}", message);
                            }
                            if (message.getType() == WebSocketMessageType.CLOSE) {
                                processChannelReconnect(session, message);
                            }
                            return System.currentTimeMillis();
                        });

                        // return Mono.empty();
                        // }
                    }

                });

            }

        }
        return message;
    }

    protected abstract void processChannelReconnect(Object sessionObject, WebSocketMessageV1 message);
}
