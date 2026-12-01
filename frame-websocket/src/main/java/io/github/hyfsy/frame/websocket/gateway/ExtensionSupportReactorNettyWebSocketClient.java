
package io.github.hyfsy.frame.websocket.gateway;

import org.springframework.util.Assert;
import org.springframework.web.reactive.socket.client.ReactorNettyWebSocketClient;
import reactor.netty.http.client.HttpClient;

public class ExtensionSupportReactorNettyWebSocketClient extends ReactorNettyWebSocketClient {

    private final HttpClient httpClient;

    /**
     * Default constructor.
     */
    public ExtensionSupportReactorNettyWebSocketClient() {
        this(HttpClient.create());
    }

    /**
     * Constructor that accepts an existing {@link HttpClient} builder.
     * 
     * @since 5.1
     */
    public ExtensionSupportReactorNettyWebSocketClient(HttpClient httpClient) {
        Assert.notNull(httpClient, "HttpClient is required");
        this.httpClient = httpClient;
    }

    @Override
    public HttpClient getHttpClient() {
        // Sec-Websocket-Extensions: permessage-deflate; client_max_window_bits，支持压缩
        return httpClient.compress(true);
    }
}
