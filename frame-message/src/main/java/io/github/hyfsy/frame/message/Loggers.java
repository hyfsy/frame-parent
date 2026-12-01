
package io.github.hyfsy.frame.message;

import io.github.hyfsy.frame.common.logger.LoggerUtil;
import org.slf4j.Logger;

public class Loggers {

    public static final Logger MESSAGE =
        LoggerUtil.createLogger(Loggers.class.getPackage().getName(), "frame", "message");

}
