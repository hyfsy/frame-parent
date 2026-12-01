package io.github.hyfsy.frame.core.route.spring;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(SpringAsyncPatchConfiguration.class)
public class SpringConfiguration {
}
