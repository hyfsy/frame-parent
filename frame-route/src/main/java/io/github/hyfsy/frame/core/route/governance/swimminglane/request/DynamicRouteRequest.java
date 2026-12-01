
package io.github.hyfsy.frame.core.route.governance.swimminglane.request;

import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

import java.net.URI;
import java.util.List;
import java.util.Map;

public class DynamicRouteRequest extends AbstractRouteRequest {

    private final RequestContextProvider delegate;

    public DynamicRouteRequest(RequestContextProvider delegate) {
        this.delegate = delegate;
    }

    @Override
    public String getMethod() {
        RouteRequest request = getDelegateRouteRequest();
        if (request == null) {
            return delegate.getMethod();
        }
        return request.getMethod();
    }

    @Override
    public URI getURI() {
        RouteRequest request = getDelegateRouteRequest();
        if (request == null) {
            return delegate.getURI();
        }
        return request.getURI();
    }

    @Override
    protected Map<String, List<String>> doGetHeaders() {
        RouteRequest request = getDelegateRouteRequest();
        if (request == null) {
            return delegate.getHeaders();
        }
        return request.getHeaders();
    }

    @Override
    protected Map<String, List<String>> doGetCookies() {
        RouteRequest request = getDelegateRouteRequest();
        if (request == null) {
            return delegate.getCookies();
        }
        return request.getCookies();
    }

    @Override
    protected Map<String, List<String>> doGetParameters() {
        RouteRequest request = getDelegateRouteRequest();
        if (request == null) {
            return delegate.getParameters();
        }
        return request.getParameters();
    }

    public RouteRequest getDelegateRouteRequest() {
        return RouteRequestContext.getRequest();
    }
}
