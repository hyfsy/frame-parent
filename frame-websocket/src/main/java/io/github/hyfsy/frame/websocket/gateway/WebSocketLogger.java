
package io.github.hyfsy.frame.websocket.gateway;

import io.github.hyfsy.frame.websocket.Loggers;
import io.github.hyfsy.frame.websocket.api.Stage;

public class WebSocketLogger {

    private static final WebSocketLogger LOG = new WebSocketLogger();

    public static WebSocketLogger getInstance() {
        return LOG;
    }

    public void info(Stage stage, String format, Object... arguments) {
        Loggers.WEBSOCKET.info("[" + stage.name() + "] " + format, arguments);
    }

    public void debug(Stage stage, String format, Object... arguments) {
        if (Loggers.WEBSOCKET.isDebugEnabled()) {
            Loggers.WEBSOCKET.debug("[" + stage.name() + "] " + format, arguments);
        }
    }

    public void warn(Stage stage, String format, Object... arguments) {
        Loggers.WEBSOCKET.warn("[" + stage.name() + "] " + format, arguments);
    }

    public void error(Stage stage, String format, Object... arguments) {
        Loggers.WEBSOCKET.error("[" + stage.name() + "] " + format, arguments);
    }

}
