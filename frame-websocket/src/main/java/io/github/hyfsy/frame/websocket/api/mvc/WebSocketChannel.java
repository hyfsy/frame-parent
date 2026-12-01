
package io.github.hyfsy.frame.websocket.api.mvc;

import java.io.IOException;
import java.util.Map;

public interface WebSocketChannel {

    String id();

    // String getService();
    //
    // String getEndpoint();

    Map<String, Object> getAttributes();

    void writeBinary(byte[] bytes) throws IOException;

    void writeText(String text) throws IOException;

    void writeBinary(byte[] bytes, Map<String, String> headers) throws IOException;

    void writeText(String text, Map<String, String> headers) throws IOException;

    void close() throws IOException;
}
