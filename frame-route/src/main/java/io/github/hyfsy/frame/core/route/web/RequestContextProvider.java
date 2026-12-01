
package io.github.hyfsy.frame.core.route.web;

import java.net.URI;
import java.util.List;

import org.springframework.lang.Nullable;
import org.springframework.util.MultiValueMap;

/**
 * 获取当前请求的上下文信息
 */
public interface RequestContextProvider {

    // 改为 Map<String, List<String>>
    MultiValueMap<String, String> getHeaders();

    List<String> getHeader(String name);

    // 改为 Map<String, List<String>>
    MultiValueMap<String, String> getCookies();

    List<String> getCookie(String name);

    // 改为 Map<String, List<String>>
    MultiValueMap<String, String> getParameters();

    List<String> getParameter(String name);

    @Nullable
    URI getURI();

    @Nullable
    String getMethod();

    // TODO facade
    default String getHeaderFirst(String name) {
        List<String> header = getHeader(name);
        if (header == null || header.isEmpty()) {
            return null;
        }
        return header.get(0);
    }

    default String getCookieFirst(String name) {
        List<String> cookie = getCookie(name);
        if (cookie == null || cookie.isEmpty()) {
            return null;
        }
        return cookie.get(0);
    }

    default String getParameterFirst(String name) {
        List<String> parameter = getParameter(name);
        if (parameter == null || parameter.isEmpty()) {
            return null;
        }
        return parameter.get(0);
    }
}
