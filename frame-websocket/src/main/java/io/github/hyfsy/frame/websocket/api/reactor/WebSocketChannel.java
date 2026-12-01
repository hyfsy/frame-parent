
package io.github.hyfsy.frame.websocket.api.reactor;

import java.util.Map;

import reactor.core.publisher.Mono;

public interface WebSocketChannel {

    String id();

    // String getService();
    //
    // String getEndpoint();

    Map<String, Object> getAttributes();

    Mono<Void> writeBinary(byte[] bytes);

    Mono<Void> writeText(String text);

    Mono<Void> writeBinary(byte[] bytes, Map<String, String> headers);

    Mono<Void> writeText(String text, Map<String, String> headers);

    Mono<Void> close();
}
