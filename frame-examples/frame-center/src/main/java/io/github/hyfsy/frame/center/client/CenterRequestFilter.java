
package io.github.hyfsy.frame.center.client;

import io.github.hyfsy.frame.center.common.CenterUtil;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author hyf
 * @since 1.0.0
 */
public class CenterRequestFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        if (!CenterUtil.needProcess()) {
            return;
        }
        chain.doFilter(request, response);
    }
}
