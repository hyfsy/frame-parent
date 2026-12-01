
package io.github.hyfsy.frame.core.route.spring;

import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;

import org.springframework.core.Ordered;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 保持外部对request的引用不变，仅继承该类的对象支持此功能
 * <p>
 * 低版本spring不支持{@link org.springframework.boot.web.servlet.filter.OrderedFilter}
 */
public abstract class RequestReferenceFixedOrderedFilter extends OncePerRequestFilter implements Ordered {

    /**
     * Filters that wrap the servlet request should be ordered less than or equal to this.
     */
    public static final int REQUEST_WRAPPER_FILTER_MAX_ORDER = 0;

    protected HttpServletRequest getWrappedRequest(HttpServletRequest request) {
        if (request instanceof HttpServletRequestWrapper) {
            // return updateRequestWrapper(request, new WrappedRequest(request));
            // 已经被包装了，直接返回
            return request;
        }
        return new WrappedRequest(request);
    }

    // 需注意顺序是否会导致什么影响
    protected HttpServletRequest wrapRequest(HttpServletRequest request, HttpServletRequestWrapper delegate) {
        // 修改包装内部request，避免当前request在之前被引用缓存过
        if (request instanceof HttpServletRequestWrapper) {
            HttpServletRequestWrapper wrapper = (HttpServletRequestWrapper)request;
            ServletRequest nextDelegate = wrapper.getRequest();
            delegate.setRequest(nextDelegate);
            wrapper.setRequest(delegate);
            return wrapper;
        } else {
            HttpServletRequest wrappedRequest = getWrappedRequest(request);
            return wrapRequest(wrappedRequest, delegate);
        }
    }

    private static class WrappedRequest extends HttpServletRequestWrapper {

        public WrappedRequest(HttpServletRequest request) {
            super(request);
        }
    }
}
