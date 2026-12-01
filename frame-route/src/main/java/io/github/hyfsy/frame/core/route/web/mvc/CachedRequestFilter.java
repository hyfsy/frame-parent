

package io.github.hyfsy.frame.core.route.web.mvc;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import io.github.hyfsy.frame.core.route.spring.RequestReferenceFixedOrderedFilter;
import org.springframework.core.Ordered;

/**
 * @author hyf
 * @since 1.0.0
 */
public class CachedRequestFilter extends RequestReferenceFixedOrderedFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws ServletException, IOException {
        HttpServletRequest newRequest = wrapRequest(request, new CachedHttpServletRequest(request));
        chain.doFilter(newRequest, response);
    }

    @Override
    public int getOrder() {
        // same as SessionRepositoryFilter
        // before OrderedRequestContextFilter
        return Ordered.HIGHEST_PRECEDENCE + 50;
    }
}
