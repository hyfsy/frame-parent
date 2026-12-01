
package io.github.hyfsy.frame.core.route.governance.swimminglane.request;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public abstract class AbstractRouteRequest implements RouteRequest {

    private Map<String, List<String>> headers;
    private Map<String, List<String>> cookies;
    private Map<String, List<String>> parameters;

    @Override
    public Map<String, List<String>> getHeaders() {
        if (headers == null) {
            headers = doGetHeaders();
        }
        return headers;
    }

    @Override
    public Map<String, List<String>> getCookies() {
        if (cookies == null) {
            cookies = doGetCookies();
        }
        return cookies;
    }

    @Override
    public Map<String, List<String>> getParameters() {
        if (parameters == null) {
            parameters = doGetParameters();
        }
        return parameters;
    }

    @Override
    public List<String> getHeader(String name) {
        return getHeaders().getOrDefault(name, Collections.emptyList());
    }

    @Override
    public List<String> getCookie(String name) {
        return getCookies().getOrDefault(name, Collections.emptyList());
    }

    @Override
    public List<String> getParameter(String name) {
        return getParameters().getOrDefault(name, Collections.emptyList());
    }

    @Override
    public String getHeaderFirst(String name) {
        List<String> values = getHeaders().get(name);
        if (values == null || values.isEmpty()) {
            return null;
        }
        return values.get(0);
    }

    @Override
    public String getCookieFirst(String name) {
        List<String> values = getCookies().get(name);
        if (values == null || values.isEmpty()) {
            return null;
        }
        return values.get(0);
    }

    @Override
    public String getParameterFirst(String name) {
        List<String> values = getParameters().get(name);
        if (values == null || values.isEmpty()) {
            return null;
        }
        return values.get(0);
    }

    protected abstract Map<String, List<String>> doGetHeaders();

    protected abstract Map<String, List<String>> doGetCookies();

    protected abstract Map<String, List<String>> doGetParameters();
}
