package io.github.hyfsy.frame.core.route.shadow.baffle.webflux;

import io.github.hyfsy.frame.common.enhance.EnhanceBehavior;
import io.github.hyfsy.frame.common.enhance.Invocation;
import io.github.hyfsy.frame.core.route.shadow.baffle.BaffleConfigs;
import org.springframework.web.reactive.function.client.WebClient;

public class WebClientEnhanceBehavior implements EnhanceBehavior {

    private final BaffleConfigs baffleConfigs;

    public WebClientEnhanceBehavior(BaffleConfigs baffleConfigs) {
        this.baffleConfigs = baffleConfigs;
    }

    @Override
    public Object invoke(Invocation invocation) throws Throwable {
        Object target = invocation.invoke();
        target = new BaffleWebClient((WebClient) target, baffleConfigs);
        return target;
    }
}
