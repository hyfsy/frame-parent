package io.github.hyfsy.frame.core.route.web;

import org.springframework.lang.Nullable;
import org.springframework.util.MultiValueMap;

import java.net.URI;
import java.util.List;

public interface RequestContextLookupStrategy<REQ> {

    MultiValueMap<String, String> getHeaders(REQ request);

    List<String> getHeader(REQ request, String name);

    MultiValueMap<String, String> getCookies(REQ request);

    List<String> getCookie(REQ request, String name);

    MultiValueMap<String, String> getParameters(REQ request);

    List<String> getParameter(REQ request, String name);

    @Nullable
    URI getURI(REQ request);

    @Nullable
    String getMethod(REQ request);
}
