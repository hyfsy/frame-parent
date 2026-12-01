
package io.github.hyfsy.frame.websocket.api;

import java.util.Map;

public interface WebSocketHeadersAware {
    Map<String, String> headers();
}
