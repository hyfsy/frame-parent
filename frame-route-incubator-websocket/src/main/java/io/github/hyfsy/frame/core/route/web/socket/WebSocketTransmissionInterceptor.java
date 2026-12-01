
package io.github.hyfsy.frame.core.route.web.socket;

import java.util.List;

import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.core.route.TransmissionProviderManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.MultiValueMap;

import io.github.hyfsy.frame.core.route.web.RequestContextProvider;
import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageInterceptor;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;

public class WebSocketTransmissionInterceptor implements WebSocketMessageInterceptor {

    @Autowired
    private TransmissionProviderManager transmissionProviderManager;

    @Autowired
    private RequestContextProvider requestContextProvider;

    @Override
    public WebSocketMessageV1 intercept(WebSocketMessageV1 message, Stage stage) {
        if (stage == Stage.CLIENT_SEND) {
            applyHeaders(message);
            applyDefaultHeader(message);
        }
        return message;
    }

    private void applyHeaders(WebSocketMessageV1 message) {
        List<String> headerNames = transmissionProviderManager.getHeaderNames();
        if (CollectionUtils.isEmpty(headerNames)) {
            return;
        }

        MultiValueMap<String, String> headers = requestContextProvider.getHeaders();
        for (String name : headerNames) {
            List<String> values = headers.get(name);
            if (!CollectionUtils.isEmpty(values)) {
                message.getHeaders().put(name, values.get(0));
            }
        }
    }

    private void applyDefaultHeader(WebSocketMessageV1 message) {
        RouteDataBinder.rebind((k, v) -> message.getHeaders().put(k, v));
    }

}
