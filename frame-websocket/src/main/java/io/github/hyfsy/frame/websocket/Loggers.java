
package io.github.hyfsy.frame.websocket;

import io.github.hyfsy.frame.common.logger.LoggerUtil;
import org.slf4j.Logger;

public class Loggers {

    public static final Logger WEBSOCKET =
        LoggerUtil.createLogger(Loggers.class.getPackage().getName(), "frame", "websocket");

}
