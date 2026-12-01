

package io.github.hyfsy.frame.core.route.web.mvc;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import io.github.hyfsy.frame.core.route.RouteContext;
import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.core.route.spring.RequestReferenceFixedOrderedFilter;

/**
 * @since 1.0.0
 * @see org.springframework.boot.web.servlet.filter.OrderedRequestContextFilter
 * @author hyf
 */
public class RouteContextFilter extends RequestReferenceFixedOrderedFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws ServletException, IOException {
        HttpServletRequest newRequest = getWrappedRequest(request);
        RouteContext.get().setRequest(newRequest);
        RouteDataBinder.bind(newRequest::getHeader);
        try {
            chain.doFilter(newRequest, response);
        } finally {
            RouteDataBinder.unbind();
        }
    }

    @Override
    public int getOrder() {
        // after filter request wrapper
        return REQUEST_WRAPPER_FILTER_MAX_ORDER + 1;
    }
}