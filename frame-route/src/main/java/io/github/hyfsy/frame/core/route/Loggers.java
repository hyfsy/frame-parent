
package io.github.hyfsy.frame.core.route;

import org.slf4j.Logger;

import io.github.hyfsy.frame.common.logger.LoggerUtil;

public class Loggers {

    public static final Logger ROUTE = LoggerUtil.createLogger(Loggers.class.getPackage().getName(), "frame", "route");

    public static final Logger SHADOW = LoggerUtil.createLogger(Loggers.class.getPackage().getName() + "." + "shadow", "frame", "shadow");

    public static final Logger MOCK = LoggerUtil.createLogger(Loggers.class.getPackage().getName() + "." + "mock", "frame", "mock");

}
