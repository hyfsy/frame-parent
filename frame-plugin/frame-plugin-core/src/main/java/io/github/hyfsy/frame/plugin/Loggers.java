
package io.github.hyfsy.frame.plugin;

import io.github.hyfsy.frame.common.logger.LoggerUtil;
import org.slf4j.Logger;

public class Loggers {

    public static final Logger PLUGIN =
        LoggerUtil.createLogger(Loggers.class.getPackage().getName(), "frame", "plugin");

}
