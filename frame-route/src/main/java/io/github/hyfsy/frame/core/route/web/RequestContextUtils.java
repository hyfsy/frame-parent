

package io.github.hyfsy.frame.core.route.web;

import javax.servlet.http.HttpServletRequest;

import io.github.hyfsy.frame.core.route.RouteContext;
import org.springframework.web.server.ServerWebExchange;

/**
 * @author hyf
 * @since 1.0.0
 */
public class RequestContextUtils {

    public static HttpServletRequest getHttpServletRequest() {
        return RouteContext.get().getRequest();
        // RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        // if (requestAttributes == null) {
        // return null;
        // }
        // if (!(requestAttributes instanceof ServletRequestAttributes)) {
        // return null;
        // }
        // return ((ServletRequestAttributes)requestAttributes).getRequest();
    }

    public static ServerWebExchange getServerWebExchange() {
        return RouteContext.get().getRequest();
    }
}
