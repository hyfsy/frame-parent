
package io.github.hyfsy.frame.websocket.gateway;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.lang.Nullable;
import org.springframework.web.reactive.socket.CloseStatus;
import org.springframework.web.reactive.socket.WebSocketSession;

import io.github.hyfsy.frame.websocket.Loggers;
import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.SwitchableWebSocketSession;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

public class DefaultGatewayWebSocketSession implements GatewayWebSocketSession, SwitchableWebSocketSession {

    private final ServiceWebSocketSession session;
    private final String serviceId;
    private volatile ServiceWebSocketSession upstreamSession;
    private List<WebSocketMessageV1> buffers = new CopyOnWriteArrayList<>();

    private final AtomicBoolean switching = new AtomicBoolean(false);
    private long lastAccessedTime = System.currentTimeMillis();
    private volatile boolean initialized = true;
    private SwitchFunction switchFunction;
    private Runnable onExpired = () -> {
        Loggers.WEBSOCKET.error("Send message to expired gwSession, ignored");
    };
    private volatile boolean firstSwitch = true;

    public DefaultGatewayWebSocketSession(ServiceWebSocketSession session, String serviceId) {
        this.session = session;
        this.serviceId = serviceId;
    }

    public void setOnExpired(Runnable onExpired) {
        this.onExpired = onExpired;
    }

    public void setSwitchFunction(SwitchFunction switchFunction) {
        this.switchFunction = switchFunction;
    }

    private final List<ServiceWebSocketSession> expiredOldUpstreamSessions = new CopyOnWriteArrayList<>();
    private final Object upstreamSessionLock = new Object();

    public Object getUpstreamSessionLock() {
        return upstreamSessionLock;
    }

    @Override
    public void switchUpstreamSession(boolean closeOld) {
        if (switchFunction == null) {
            // return Mono.error(() -> new IllegalStateException("Switch function not enabled"));
            // throw new IllegalStateException("Switch function not enabled");
            Loggers.WEBSOCKET.warn("Switch function not enabled");
            return;
            // return false;
        }

        synchronized (upstreamSessionLock) {
            if (expired) {
                // sink.error(new IllegalStateException("GwSession is expired"));
                // return;
                // return Mono.error(() -> new IllegalStateException("GwSession is expired"));
                // throw new IllegalStateException("GwSession is expired");
                Loggers.WEBSOCKET.warn("GwSession is expired");
                return;
                // return false;
            }
            if (switching.compareAndSet(false, true)) {
                ServiceWebSocketSession oldUpstreamSession = this.upstreamSession;
                this.upstreamSession = null;
                Mono<ServiceWebSocketSession> initializer = switchFunction.webSocketSessionInitializer();
                initializer.doOnNext(newUpstreamSession -> {
                    // WebSocketSession oldUpstreamSession = this.upstreamSession;
                    this.upstreamSession = newUpstreamSession;
                    Loggers.WEBSOCKET.info("Switch new upstream session success");
                    if (oldUpstreamSession != null) {
                        if (closeOld) {
                            closeInner(oldUpstreamSession, CloseStatus.NORMAL).subscribeOn(Schedulers.elastic())
                                .subscribe();
                            Loggers.WEBSOCKET.info("Close old upstream session success");
                        } else {
                            expiredOldUpstreamSessions.add(oldUpstreamSession);
                        }
                    }
                    this.initialized = true;
                    if (firstSwitch) {
                        switchFunction.onInitializeSuccess(newUpstreamSession);
                        firstSwitch = false;
                    } else {
                        switchFunction.onSwitchSuccess(newUpstreamSession);
                    }
                    // sink.success();
                }).doOnError(e -> {
                    this.initialized = false;
                    // WebSocketSession oldUpstreamSession = this.upstreamSession;
                    this.upstreamSession = null;
                    if (oldUpstreamSession != null) {
                        if (closeOld) {
                            closeInner(oldUpstreamSession, CloseStatus.NORMAL).subscribeOn(Schedulers.elastic())
                                .subscribe();
                            Loggers.WEBSOCKET.info("Close old upstream session success");
                        } else {
                            expiredOldUpstreamSessions.add(oldUpstreamSession);
                        }
                    }
                    if (firstSwitch) {
                        switchFunction.onInitializeError(e);
                    } else {
                        switchFunction.onSwitchError(e);
                    }
                    // sink.error(e);
                }).doOnTerminate(() -> {
                    flush();
                }).doFinally(s -> switching.set(false)).subscribeOn(Schedulers.elastic())
                    // .block(); // 同步执行不能在非阻塞线程
                    .subscribe();
            }
        }
        // });

        // return this.upstreamSession != null;
    }

    private boolean available() {
        return initialized;
    }

    private volatile boolean expired;

    private void runOnExpired() {
        if (onExpired != null) {
            onExpired.run();
        }
    }

    private void flush() {
        if (!buffers.isEmpty()) {
            synchronized (this) {
                if (!buffers.isEmpty()) {
                    List<WebSocketMessageV1> cacheBuffers = buffers;
                    buffers = new CopyOnWriteArrayList<>();
                    if (isInvalid()) {
                        runOnExpired();
                        return;
                    }
                    ServiceWebSocketSession upstreamSession = this.upstreamSession;
                    if (upstreamSession == null) {
                        runOnExpired();
                        return;
                    }
                    Mono<Void> bufferSender =
                        Flux.fromIterable(cacheBuffers)
                            .filter(Objects::nonNull).flatMap(m -> upstreamSession.send(m).doOnError(e -> {
                                WebSocketLogger.getInstance().error(Stage.UPSTREAM_SEND,
                                    "Upstream buffer message send error, message: {}", m, e);
                            })).then();
                    bufferSender.subscribe();
                }
            }
        }
    }

    @Override
    public Mono<Void> send(WebSocketMessageV1 message) {

        if (isInvalid()) {
            runOnExpired();
            return Mono.empty();
        }

        touch();

        ServiceWebSocketSession upstreamSession = this.upstreamSession;
        if (upstreamSession != null) {
            flush();
            final WebSocketMessageV1 messageV1 = message;
            return upstreamSession.send(message)
                .doOnError(e -> {
                    WebSocketLogger.getInstance().error(Stage.UPSTREAM_SEND, "Upstream message send error, content: {}",
                        messageV1, e);
                });
        } else {
            buffers.add(message);
            return Mono.empty();
        }
    }

    @Override
    public Mono<Void> close() {
        synchronized (upstreamSessionLock) {
            invalidate();
            closeAllSwitchedOldUpstreamSessions().subscribeOn(Schedulers.elastic()).subscribe();
            return closeInner(upstreamSession, CloseStatus.NORMAL);
        }
    }

    @Override
    public Mono<Void> close(CloseStatus status) {
        synchronized (upstreamSessionLock) {
            invalidate();
            closeAllSwitchedOldUpstreamSessions().subscribeOn(Schedulers.elastic()).subscribe();
            return closeInner(upstreamSession, status);
        }
    }

    private Mono<Void> closeInner(ServiceWebSocketSession session, CloseStatus status) {
        if (session != null) {
            return session.close(status).doOnError(e -> {
                WebSocketLogger.getInstance().error(Stage.UPSTREAM_SEND, "Upstream session close error, status: {}",
                    status, e);
            });
        }
        return Mono.empty();
    }

    private Mono<?> closeAllSwitchedOldUpstreamSessions() {
        return Flux.fromIterable(expiredOldUpstreamSessions).flatMap(s -> {
            return closeInner(s, CloseStatus.NORMAL);
        }).then().doOnTerminate(() -> {
            expiredOldUpstreamSessions.clear();
        });
    }

    @Override
    public String getId() {
        // TODO 切换时为null的情况
        ServiceWebSocketSession upstreamSession = this.upstreamSession;
        if (upstreamSession == null) {
            return "UPSTREAM_SESSION_IS_NULL";
        }
        System.out.println(upstreamSession.getId());
        return upstreamSession.getId();
    }

    @Override
    public WebSocketSession getRawSession() {
        ServiceWebSocketSession upstreamSession = this.upstreamSession;
        return upstreamSession == null ? null : upstreamSession.getRawSession();
    }

    @Override
    public Map<String, Object> getAttributes() {
        ServiceWebSocketSession upstreamSession = this.upstreamSession;
        return upstreamSession == null ? Collections.emptyMap() : upstreamSession.getAttributes();
    }

    @Nullable
    // @Override
    public ServiceWebSocketSession getUpstreamSession() {
        return upstreamSession;
    }

    @Override
    public String getServiceId() {
        return serviceId;
    }

    @Override
    public void touch() {
        if (expired) {
            return;
        }
        lastAccessedTime = System.currentTimeMillis();
    }

    @Override
    public long getLastAccessedTime() {
        if (expired) {
            return -1;
        }
        return lastAccessedTime;
    }

    @Override
    public void invalidate() {
        this.expired = true;
        this.lastAccessedTime = -1;
    }

    @Override
    public boolean isInvalid() {
        return expired || !initialized;
    }
}
