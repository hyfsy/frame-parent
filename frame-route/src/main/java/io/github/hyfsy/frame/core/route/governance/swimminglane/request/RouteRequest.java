
package io.github.hyfsy.frame.core.route.governance.swimminglane.request;

import org.springframework.lang.Nullable;

import java.net.URI;
import java.util.List;
import java.util.Map;

public interface RouteRequest {

    @Nullable
    String getMethod();

    @Nullable
    URI getURI();

    Map<String, List<String>> getHeaders();

    Map<String, List<String>> getCookies();

    Map<String, List<String>> getParameters();

    List<String> getHeader(String name);

    List<String> getCookie(String name);

    List<String> getParameter(String name);

    String getHeaderFirst(String name);

    String getCookieFirst(String name);

    String getParameterFirst(String name);

}
