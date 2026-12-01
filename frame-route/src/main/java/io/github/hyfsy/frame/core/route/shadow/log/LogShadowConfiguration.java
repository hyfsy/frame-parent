package io.github.hyfsy.frame.core.route.shadow.log;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(name = "org.slf4j.Logger")
public class LogShadowConfiguration {
    // MARKER
}
