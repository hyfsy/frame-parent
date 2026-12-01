
package io.github.hyfsy.frame.websocket.api;

import java.lang.reflect.Type;

public interface Codec {

    String encodeToText(Object payload);

    byte[] encodeToBinary(Object payload);

    <T> T decodeBinary(byte[] payload, Type type);

    <T> T decodeText(String payload, Type type);

}
