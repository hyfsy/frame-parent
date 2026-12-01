
package io.github.hyfsy.frame.websocket.api.mvc;

import java.util.Collections;
import java.util.List;
import java.util.ListIterator;

import org.springframework.lang.Nullable;
import org.springframework.util.Assert;

/**
 * interceptor没有方向性问题，所以出了filter，保证内部逻辑为 request->server 的流程顺序
 * <p>
 * 重点在于知悉流程什么时候结束，发消息不能代表结束
 */
public interface WebSocketFilter {

    void filter(WebSocketRequest request, WebSocketFilterChain chain) throws Exception;

    public interface WebSocketFilterChain {
        void doFilter(WebSocketRequest request) throws Exception;
    }

    public class FilteringWebSocketHandler extends WebSocketMessageHandlerDecorator {

        private final DefaultWebSocketFilterChain chain;

        public FilteringWebSocketHandler(WebSocketMessageHandler handler, List<WebSocketFilter> filters) {
            super(handler);
            this.chain = new DefaultWebSocketFilterChain(handler, filters);
        }

        @Override
        public void handle(WebSocketRequest request) throws Exception {
            chain.doFilter(request);
        }
    }

    public class DefaultWebSocketFilterChain implements WebSocketFilterChain {

        private final List<WebSocketFilter> allFilters;

        private final WebSocketMessageHandler handler;

        @Nullable
        private final WebSocketFilter currentFilter;

        @Nullable
        private final DefaultWebSocketFilterChain next;

        public DefaultWebSocketFilterChain(WebSocketMessageHandler handler, List<WebSocketFilter> filters) {
            Assert.notNull(handler, "WebHandler is required");
            this.allFilters = Collections.unmodifiableList(filters);
            this.handler = handler;
            DefaultWebSocketFilterChain chain = initChain(filters, handler);
            this.currentFilter = chain.currentFilter;
            this.next = chain.next;
        }

        private DefaultWebSocketFilterChain(List<WebSocketFilter> allFilters, WebSocketMessageHandler handler,
                                            @Nullable WebSocketFilter currentFilter, @Nullable DefaultWebSocketFilterChain next) {

            this.allFilters = allFilters;
            this.currentFilter = currentFilter;
            this.handler = handler;
            this.next = next;
        }

        private static DefaultWebSocketFilterChain initChain(List<WebSocketFilter> filters,
            WebSocketMessageHandler handler) {
            DefaultWebSocketFilterChain chain = new DefaultWebSocketFilterChain(filters, handler, null, null);
            ListIterator<? extends WebSocketFilter> iterator = filters.listIterator(filters.size());
            while (iterator.hasPrevious()) {
                chain = new DefaultWebSocketFilterChain(filters, handler, iterator.previous(), chain);
            }
            return chain;
        }

        public List<WebSocketFilter> getAllFilters() {
            return allFilters;
        }

        @Override
        public void doFilter(WebSocketRequest request) throws Exception {
            if (this.currentFilter != null && this.next != null) {
                this.currentFilter.filter(request, this.next);
            } else {
                this.handler.handle(request);
            }
        }
    }

    public interface WebSocketMessageHandler {
        void handle(WebSocketRequest request) throws Exception;
    }

    public class WebSocketMessageHandlerDecorator implements WebSocketMessageHandler {

        private final WebSocketMessageHandler delegate;

        public WebSocketMessageHandlerDecorator(WebSocketMessageHandler delegate) {
            Assert.notNull(delegate, "'delegate' must not be null");
            this.delegate = delegate;
        }

        public WebSocketMessageHandler getDelegate() {
            return this.delegate;
        }

        @Override
        public void handle(WebSocketRequest request) throws Exception {
            this.delegate.handle(request);
        }
    }
}
