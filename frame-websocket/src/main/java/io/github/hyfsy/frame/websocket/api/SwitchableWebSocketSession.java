
package io.github.hyfsy.frame.websocket.api;

public interface SwitchableWebSocketSession {

    void switchUpstreamSession(boolean closeOld);

}
