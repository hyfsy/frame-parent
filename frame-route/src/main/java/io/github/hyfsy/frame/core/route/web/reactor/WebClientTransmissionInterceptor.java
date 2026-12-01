

package io.github.hyfsy.frame.core.route.web.reactor;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.core.route.TransmissionProviderManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;

import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

import reactor.core.publisher.Mono;

/**
 * @author hyf
 * @since 1.0.0
 */
public class WebClientTransmissionInterceptor implements ExchangeFilterFunction {

    @Autowired
    private TransmissionProviderManager transmissionProviderManager;

    @Autowired
    private RequestContextProvider requestContextProvider;

    @Override
    public Mono<ClientResponse> filter(ClientRequest clientRequest, ExchangeFunction exchangeFunction) {

        ClientRequest.Builder requestBuilder = ClientRequest.from(clientRequest);

        applyHeaders(requestBuilder);
        applyCookies(requestBuilder);
        applyParameters(requestBuilder, clientRequest.url());
        applyDefaultHeader(requestBuilder);

        ClientRequest newRequest = requestBuilder.build();

        return exchangeFunction.exchange(newRequest);
    }

    private void applyDefaultHeader(ClientRequest.Builder builder) {
        RouteDataBinder.rebind(builder::header);
    }

    private void applyHeaders(ClientRequest.Builder builder) {
        List<String> headerNames = transmissionProviderManager.getHeaderNames();
        if (CollectionUtils.isEmpty(headerNames)) {
            return;
        }

        for (String name : headerNames) {
            List<String> values = requestContextProvider.getHeader(name);
            if (!CollectionUtils.isEmpty(values)) {
                builder.headers(h -> h.addAll(name, values));
            }
        }
    }

    private void applyCookies(ClientRequest.Builder builder) {
        List<String> cookieNames = transmissionProviderManager.getCookieNames();
        if (CollectionUtils.isEmpty(cookieNames)) {
            return;
        }

        MultiValueMap<String, String> cookies = requestContextProvider.getCookies();
        for (String name : cookieNames) {
            List<String> values = cookies.get(name);
            if (!CollectionUtils.isEmpty(values)) {
                builder.cookie(name, values.toArray(new String[0]));
            }
        }
    }

    private void applyParameters(ClientRequest.Builder builder, URI uri) {
        List<String> parameterNames = transmissionProviderManager.getParameterNames();
        if (CollectionUtils.isEmpty(parameterNames)) {
            return;
        }

        MultiValueMap<String, String> parameters = requestContextProvider.getParameters();

        List<String> parameterItems = new ArrayList<>();
        for (String name : parameterNames) {
            List<String> values = parameters.get(name);
            if (!CollectionUtils.isEmpty(values)) {
                for (String v : values) {
                    parameterItems.add(name + "=" + v);
                }
            }
        }

        if (!CollectionUtils.isEmpty(parameterItems)) {
            String originUri = uri.toString();
            String separator = originUri.lastIndexOf("?") == -1 ? "?" : "&";
            builder.url(URI.create(originUri + separator + String.join("&", parameterItems)));
        }
    }
}
