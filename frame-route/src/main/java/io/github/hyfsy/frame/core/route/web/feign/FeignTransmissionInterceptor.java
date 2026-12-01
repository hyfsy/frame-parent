

package io.github.hyfsy.frame.core.route.web.feign;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.core.route.TransmissionProviderManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.util.CollectionUtils;
import org.springframework.util.MultiValueMap;

import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

import feign.RequestInterceptor;
import feign.RequestTemplate;

/**
 * @author hyf
 * @since 1.0.0
 */
public class FeignTransmissionInterceptor implements RequestInterceptor {

    @Autowired
    private TransmissionProviderManager transmissionProviderManager;

    @Autowired
    private RequestContextProvider requestContextProvider;

    @Override
    public void apply(RequestTemplate template) {
        applyHeaders(template);
        applyCookies(template);
        applyParameters(template);
        applyDefaultHeader(template);
    }

    private void applyDefaultHeader(RequestTemplate template) {
        RouteDataBinder.rebind(template::header);
    }

    private void applyHeaders(RequestTemplate template) {
        List<String> headerNames = transmissionProviderManager.getHeaderNames();
        if (CollectionUtils.isEmpty(headerNames)) {
            return;
        }

        for (String name : headerNames) {
            List<String> values = requestContextProvider.getHeader(name);
            if (!CollectionUtils.isEmpty(values)) {
                template.header(name, values);
            }
        }
    }

    private void applyCookies(RequestTemplate template) {
        List<String> cookieNames = transmissionProviderManager.getCookieNames();
        if (CollectionUtils.isEmpty(cookieNames)) {
            return;
        }

        MultiValueMap<String, String> cookies = requestContextProvider.getCookies();

        List<String> cookieItems = new ArrayList<>();
        for (String name : cookieNames) {
            List<String> values = cookies.get(name);
            if (!CollectionUtils.isEmpty(values)) {
                for (String v : values) {
                    cookieItems.add(name + "=" + v);
                }
            }
        }

        Collection<String> originCookies = template.headers().get(HttpHeaders.COOKIE);
        if (!CollectionUtils.isEmpty(originCookies)) {
            cookieItems.add(0, originCookies.iterator().next());
        }

        if (!CollectionUtils.isEmpty(cookieItems)) {
            template.header(HttpHeaders.COOKIE, String.join("; ", cookieItems));
        }
    }

    private void applyParameters(RequestTemplate template) {
        List<String> parameterNames = transmissionProviderManager.getParameterNames();
        if (CollectionUtils.isEmpty(parameterNames)) {
            return;
        }

        MultiValueMap<String, String> parameters = requestContextProvider.getParameters();
        for (String name : parameterNames) {
            List<String> values = parameters.get(name);
            if (!CollectionUtils.isEmpty(values)) {
                template.query(name, values);
            }
        }
    }
}
