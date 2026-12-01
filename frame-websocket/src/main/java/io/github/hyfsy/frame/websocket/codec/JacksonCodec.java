
package io.github.hyfsy.frame.websocket.codec;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

import io.github.hyfsy.frame.websocket.api.Codec;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JacksonCodec implements Codec {

    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        // mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public String encodeToText(Object payload) {
        if (payload == null) {
            return null;
        }
        if (payload instanceof byte[]) {
            return new String((byte[])payload);
        } else if (payload instanceof String) {
            return ((String)payload);
        } else {
            try {
                return mapper.writeValueAsString(payload);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public byte[] encodeToBinary(Object payload) {
        if (payload == null) {
            return null;
        }
        if (payload instanceof byte[]) {
            return (byte[])payload;
        } else if (payload instanceof String) {
            return ((String)payload).getBytes(StandardCharsets.UTF_8);
        } else {
            try {
                return mapper.writeValueAsBytes(payload);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public <T> T decodeBinary(byte[] payload, Type type) {
        if (payload == null || type == null) {
            return null;
        }
        String json = new String(payload);
        try {
            return mapper.readValue(json, new TypeRef(type));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public <T> T decodeText(String payload, Type type) {
        if (payload == null || type == null) {
            return null;
        }
        String json = payload;
        try {
            return mapper.readValue(json, new TypeRef(type));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static class TypeRef extends TypeReference<Object> {

        private final Type type;

        public TypeRef(Type type) {
            this.type = type;
        }

        @Override
        public Type getType() {
            return type;
        }
    }
}
