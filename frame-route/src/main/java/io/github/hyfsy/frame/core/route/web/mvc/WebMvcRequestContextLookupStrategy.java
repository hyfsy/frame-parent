
package io.github.hyfsy.frame.core.route.web.mvc;

import java.net.URI;
import java.util.*;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

import io.github.hyfsy.frame.core.route.spring.SpringConstants;
import io.github.hyfsy.frame.core.route.web.RequestContextLookupStrategy;
import io.github.hyfsy.frame.core.route.web.UrlUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;

/**
 * TODO cache
 */
public class WebMvcRequestContextLookupStrategy implements RequestContextLookupStrategy<HttpServletRequest> {

    @Override
    public MultiValueMap<String, String> getHeaders(HttpServletRequest request) {

        MultiValueMap<String, String> headerMap = new LinkedMultiValueMap<>();

        Enumeration<String> headerNames = request.getHeaderNames();

        for (String name : Collections.list(headerNames)) {
            headerMap.addAll(name, Collections.list(request.getHeaders(name)));
        }

        return headerMap;
    }

    @Override
    public List<String> getHeader(HttpServletRequest request, String name) {
        return Collections.list(request.getHeaders(name));
    }

    @Override
    public MultiValueMap<String, String> getCookies(HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();
        if (ObjectUtils.isEmpty(cookies)) {
            return SpringConstants.EMPTY_MULTI_VALUE_MAP;
        }

        MultiValueMap<String, String> cookieMap = new LinkedMultiValueMap<>();
        for (Cookie cookie : cookies) {
            cookieMap.add(cookie.getName(), cookie.getValue());
        }
        return cookieMap;
    }

    @Override
    public List<String> getCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (ObjectUtils.isEmpty(cookies)) {
            return Collections.emptyList();
        }
        List<String> cookieValues = new ArrayList<>();
        for (Cookie cookie : cookies) {
            if (cookie.getName().equals(name)) {
                cookieValues.add(cookie.getValue());
            }
        }
        return cookieValues;
    }

    @Override
    public MultiValueMap<String, String> getParameters(HttpServletRequest request) {

        MultiValueMap<String, String> parameterMap = new LinkedMultiValueMap<>();

        Enumeration<String> parameterNames = request.getParameterNames();

        for (String name : Collections.list(parameterNames)) {
            String[] parameterValues = request.getParameterValues(name);
            if (ObjectUtils.isEmpty(parameterValues)) {
                continue;
            }
            parameterMap.addAll(name, Arrays.asList(parameterValues));
        }

        return parameterMap;
    }

    @Override
    public List<String> getParameter(HttpServletRequest request, String name) {
        String[] parameterValues = request.getParameterValues(name);
        if (ObjectUtils.isEmpty(parameterValues)) {
            return Collections.emptyList();
        }
        return Arrays.asList(parameterValues);
    }

    @Override
    public URI getURI(HttpServletRequest request) {
        return UrlUtils.getURI(request.getRequestURL().toString());
    }

    @Override
    public String getMethod(HttpServletRequest request) {
        return request.getMethod();
    }
}
