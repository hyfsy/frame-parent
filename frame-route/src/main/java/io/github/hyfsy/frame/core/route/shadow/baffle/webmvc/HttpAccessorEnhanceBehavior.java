package io.github.hyfsy.frame.core.route.shadow.baffle.webmvc;

import io.github.hyfsy.frame.common.enhance.EnhanceBehavior;
import io.github.hyfsy.frame.common.enhance.Invocation;
import io.github.hyfsy.frame.core.route.shadow.baffle.BaffleConfigs;
import org.springframework.http.client.ClientHttpRequestFactory;

import io.github.hyfsy.frame.common.reflect.Reflect;

@Deprecated
public class HttpAccessorEnhanceBehavior implements EnhanceBehavior {

    private final BaffleConfigs baffleConfigs;

    public HttpAccessorEnhanceBehavior(BaffleConfigs baffleConfigs) {
        this.baffleConfigs = baffleConfigs;
    }

    @Override
    public Object invoke(Invocation invocation) throws Throwable {
        Object target = invocation.invoke();
        if (Reflect.on(target).existField("requestFactory")) {
            ClientHttpRequestFactory requestFactory = Reflect.on(target).get("requestFactory");
            Reflect.on(target).set("requestFactory", new BaffleClientHttpRequestFactory(requestFactory, baffleConfigs));
        }
        return target;
    }
}
