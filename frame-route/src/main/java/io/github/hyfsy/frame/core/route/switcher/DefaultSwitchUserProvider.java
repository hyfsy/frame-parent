
package io.github.hyfsy.frame.core.route.switcher;

import java.util.Collections;
import java.util.List;

import org.springframework.util.CollectionUtils;

import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

public class DefaultSwitchUserProvider implements GraceSwitcher.SwitchUserProvider {

    public static final String USER_HEADER_NAME = "X-Account";

    private final RequestContextProvider requestContextProvider;

    public DefaultSwitchUserProvider(RequestContextProvider requestContextProvider) {
        this.requestContextProvider = requestContextProvider;
    }

    @Override
    public List<String> getCurrentUsers() {
        List<String> headers = requestContextProvider.getHeader(USER_HEADER_NAME);
        if (CollectionUtils.isEmpty(headers)) {
            return Collections.emptyList();
        }
        return headers;
    }
}
