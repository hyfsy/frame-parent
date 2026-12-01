
package io.github.hyfsy.frame.websocket.api.reactor;

import java.util.Collections;
import java.util.List;
import java.util.ListIterator;

import org.springframework.lang.Nullable;
import org.springframework.util.Assert;

import reactor.core.publisher.Mono;

/**
 * interceptor没有方向性问题，所以出了filter，保证内部逻辑为 request->server 的流程顺序
 * <p>
 * 重点在于知悉流程什么时候结束，发消息不能代表结束
 */
public interface WebSocketWebFilter {

    Mono<Void> filter(WebSocketWebRequest request, WebSocketFilterChain chain);

    public interface WebSocketFilterChain {
        Mono<Void> filter(WebSocketWebRequest request);
    }

    public class FilteringWebSocketHandler extends WebSocketMessageHandlerDecorator {

        private final DefaultWebSocketFilterChain chain;

        public FilteringWebSocketHandler(WebSocketMessageHandler handler, List<WebSocketWebFilter> filters) {
            super(handler);
            this.chain = new DefaultWebSocketFilterChain(handler, filters);
        }

        @Override
        public Mono<Void> handle(WebSocketWebRequest request) {
            return chain.filter(request);
        }
    }

    public class DefaultWebSocketFilterChain implements WebSocketFilterChain {

        private final List<WebSocketWebFilter> allFilters;

        private final WebSocketMessageHandler handler;

        @Nullable
        private final WebSocketWebFilter currentFilter;

        @Nullable
        private final DefaultWebSocketFilterChain next;

        public DefaultWebSocketFilterChain(WebSocketMessageHandler handler, List<WebSocketWebFilter> filters) {
            Assert.notNull(handler, "WebHandler is required");
            this.allFilters = Collections.unmodifiableList(filters);
            this.handler = handler;
            DefaultWebSocketFilterChain chain = initChain(filters, handler);
            this.currentFilter = chain.currentFilter;
            this.next = chain.next;
        }

        private DefaultWebSocketFilterChain(List<WebSocketWebFilter> allFilters, WebSocketMessageHandler handler,
            @Nullable WebSocketWebFilter currentFilter, @Nullable DefaultWebSocketFilterChain next) {

            this.allFilters = allFilters;
            this.currentFilter = currentFilter;
            this.handler = handler;
            this.next = next;
        }

        private static DefaultWebSocketFilterChain initChain(List<WebSocketWebFilter> filters,
            WebSocketMessageHandler handler) {
            DefaultWebSocketFilterChain chain = new DefaultWebSocketFilterChain(filters, handler, null, null);
            ListIterator<? extends WebSocketWebFilter> iterator = filters.listIterator(filters.size());
            while (iterator.hasPrevious()) {
                chain = new DefaultWebSocketFilterChain(filters, handler, iterator.previous(), chain);
            }
            return chain;
        }

        public List<WebSocketWebFilter> getAllFilters() {
            return allFilters;
        }

        @Override
        public Mono<Void> filter(WebSocketWebRequest request) {
            return Mono.defer(() -> this.currentFilter != null && this.next != null
                ? this.currentFilter.filter(request, this.next) : this.handler.handle(request));
        }
    }

    public interface WebSocketMessageHandler {
        Mono<Void> handle(WebSocketWebRequest request);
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
        public Mono<Void> handle(WebSocketWebRequest request) {
            return this.delegate.handle(request);
        }
    }
}
