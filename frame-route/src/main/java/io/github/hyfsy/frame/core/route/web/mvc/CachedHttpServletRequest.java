

package io.github.hyfsy.frame.core.route.web.mvc;

import java.util.*;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;

/**
 * 请求结束后，如果存在异步处理，获取request对象数据会失败，因为ByteBuffer已被回收，这边添加缓存功能，不缓存请求体数据
 *
 * @author hyf
 * @since 1.0.0
 */
public class CachedHttpServletRequest extends HttpServletRequestWrapper {

    private final String contentType;
    private final Map<String, String[]> parameterMap;
    private final String protocol;
    private final String scheme;
    private final String serverName;
    private final int serverPort;
    private final String remoteAddr;
    private final String remoteHost;
    private final boolean isSecure;
    private final int remotePort;
    private final String localAddr;
    private final String localName;
    private final int localPort;
    private final Cookie[] cookies;
    private final Map<String, List<String>> headerMap;
    private final String method;
    private final String queryString;
    private final String requestURI;
    private final StringBuffer requestURL;

    /**
     * Constructs a request object wrapping the given request.
     *
     * @param request the {@link HttpServletRequest} to be wrapped.
     * @throws IllegalArgumentException if the request is null
     */
    public CachedHttpServletRequest(HttpServletRequest request) {
        super(request);
        this.contentType = request.getContentType();
        this.parameterMap = Collections.unmodifiableMap(new HashMap<>(request.getParameterMap()));
        this.protocol = request.getProtocol();
        this.scheme = request.getScheme();
        this.serverName = request.getServerName();
        this.serverPort = request.getServerPort();
        this.remoteAddr = request.getRemoteAddr();
        this.remoteHost = request.getRemoteHost();
        this.isSecure = request.isSecure();
        this.remotePort = request.getRemotePort();
        this.localAddr = request.getLocalAddr();
        this.localName = request.getLocalName();
        this.localPort = request.getLocalPort();
        this.cookies = request.getCookies();
        Map<String, List<String>> headerMap = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            Enumeration<String> headers = request.getHeaders(name);
            headerMap.put(name, Collections.list(headers));
        }
        this.headerMap = Collections.unmodifiableMap(headerMap);
        this.method = request.getMethod();
        this.queryString = request.getQueryString();
        this.requestURI = request.getRequestURI();
        this.requestURL = request.getRequestURL();
    }

    @Override
    public String getContentType() {
        return this.contentType;
    }

    @Override
    public String getParameter(String name) {
        String[] parameters = this.parameterMap.get(name);
        if (parameters == null || parameters.length == 0) {
            return null;
        }
        return parameters[0];
    }

    @Override
    public Enumeration<String> getParameterNames() {
        Set<String> parameterNames = this.parameterMap.keySet();
        if (parameterNames.size() == 0) {
            return Collections.emptyEnumeration();
        }
        return Collections.enumeration(parameterNames);
    }

    @Override
    public String[] getParameterValues(String name) {
        return this.parameterMap.get(name);
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        return this.parameterMap;
    }

    @Override
    public String getProtocol() {
        return this.protocol;
    }

    @Override
    public String getScheme() {
        return this.scheme;
    }

    @Override
    public String getServerName() {
        return this.serverName;
    }

    @Override
    public int getServerPort() {
        return this.serverPort;
    }

    @Override
    public String getRemoteAddr() {
        return this.remoteAddr;
    }

    @Override
    public String getRemoteHost() {
        return this.remoteHost;
    }

    @Override
    public boolean isSecure() {
        return this.isSecure;
    }

    @Override
    public int getRemotePort() {
        return this.remotePort;
    }

    @Override
    public String getLocalAddr() {
        return this.localAddr;
    }

    @Override
    public String getLocalName() {
        return this.localName;
    }

    @Override
    public int getLocalPort() {
        return this.localPort;
    }

    // =============== http ==================

    @Override
    public Cookie[] getCookies() {
        return this.cookies;
    }

    @Override
    public String getHeader(String name) {
        if (headerMap == null) {
            return null;
        }
        for (Map.Entry<String, List<String>> entry : headerMap.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(name)) { // ignore case
                List<String> headerValues = entry.getValue();
                if (headerValues != null && !headerValues.isEmpty()) {
                    return headerValues.get(0);
                }
            }
        }
        return null;
    }

    @Override
    public Enumeration<String> getHeaders(String name) {
        for (Map.Entry<String, List<String>> entry : headerMap.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(name)) { // ignore case
                List<String> headerValues = entry.getValue();
                if (headerValues != null && !headerValues.isEmpty()) {
                    return Collections.enumeration(headerValues);
                }
            }
        }
        return Collections.emptyEnumeration();
    }

    @Override
    public Enumeration<String> getHeaderNames() {
        Set<String> headerNames = this.headerMap.keySet();
        if (headerNames.size() == 0) {
            return Collections.emptyEnumeration();
        }
        return Collections.enumeration(headerNames);
    }

    @Override
    public String getMethod() {
        return this.method;
    }

    @Override
    public String getQueryString() {
        return this.queryString;
    }

    @Override
    public String getRequestURI() {
        return this.requestURI;
    }

    @Override
    public StringBuffer getRequestURL() {
        return this.requestURL;
    }
}
