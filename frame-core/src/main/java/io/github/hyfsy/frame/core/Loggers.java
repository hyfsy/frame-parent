
package io.github.hyfsy.frame.core;

import io.github.hyfsy.frame.common.logger.LoggerUtil;
import org.slf4j.Logger;

public class Loggers {

    public static final Logger API = LoggerUtil.createLogger(Loggers.class.getPackage().getName(), "frame", "api");

    public static final Logger CORE = LoggerUtil.createLogger(Loggers.class.getPackage().getName(), "frame", "core");

}
