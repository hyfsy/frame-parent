
package io.github.hyfsy.frame.core.route.shadow.log;

import org.slf4j.ILoggerFactory;
import org.springframework.core.env.Environment;

public interface ShadowLogProcessor {

    String getShadowLogPath();

    void setShadowLogPath(String shadowLogPath);

    boolean interest(ILoggerFactory factory, Environment environment);

    void process(ILoggerFactory factory, Environment environment);

    void reset(ILoggerFactory factory, Environment environment);

}
