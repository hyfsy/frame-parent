
package io.github.hyfsy.frame.websocket.codec;

import com.alibaba.fastjson.JSON;
import io.github.hyfsy.frame.websocket.api.Codec;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

public class FastJsonCodec implements Codec {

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
            return JSON.toJSONString(payload);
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
            String response = JSON.toJSONString(payload);
            return response.getBytes(StandardCharsets.UTF_8);
        }
    }

    // TODO 泛型嵌套情况，内部类型无法反序列化，还是JSONObject
    @Override
    public <T> T decodeBinary(byte[] payload, Type type) {
        if (payload == null || type == null) {
            return null;
        }
        String json = new String(payload);
        return JSON.parseObject(json, type);
    }

    // TODO 泛型嵌套情况，内部类型无法反序列化，还是JSONObject
    @Override
    public <T> T decodeText(String payload, Type type) {
        if (payload == null || type == null) {
            return null;
        }
        String json = payload;
        return JSON.parseObject(json, type);
    }
}
