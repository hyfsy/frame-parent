
package io.github.hyfsy.frame.core.web;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.util.CollectionUtils;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;

public class RequestParamBodyUtils {

    private static final Charset FORM_CHARSET = StandardCharsets.UTF_8;

    private static final byte[] NULL_BODY = new byte[0];
    private static final byte[] EMPTY_BODY = new byte[] {'{', '}'};

    private static final Map<Type, Map<String, Boolean>> COLLECTION_TYPE_MATCH_CACHE = new ConcurrentHashMap<>();

    public static HttpMethod getSupportMethod() {
        return HttpMethod.POST;
    }

    public static HttpHeaders getHttpHeaders(HttpHeaders delegate) {
        return new OnlyApplicationJsonContentTypeHttpHeaders(delegate);
    }

    public static byte[] getBodyFromParametersList(Map<String, List<String>> parameters, Type paramType,
        boolean required, boolean escape) throws IOException {
        ParameterExtractor parameterExtractor = new ListParameterExtractor(parameters);
        return getBodyFromParametersInner(parameterExtractor, paramType, required, escape);
    }

    public static byte[] getBodyFromParametersArray(Map<String, String[]> parameters, Type paramType, boolean required,
        boolean escape) throws IOException {
        ParameterExtractor parameterExtractor = new ArrayParameterExtractor(parameters);
        return getBodyFromParametersInner(parameterExtractor, paramType, required, escape);
    }

    private static byte[] getBodyFromParametersInner(ParameterExtractor parameterExtractor, Type paramType,
        boolean required, boolean escape) throws IOException {

        ByteArrayOutputStream bos = new ByteArrayOutputStream(1024);
        Writer writer = new OutputStreamWriter(bos, FORM_CHARSET);
        writer.append('{');

        parameterExtractor
            .extract((name, values, last) -> writeParameter(writer, paramType, name, values, last, escape));

        writer.append('}');
        writer.flush();

        byte[] body = bos.toByteArray();

        if (body == EMPTY_BODY && required) {
            return NULL_BODY;
        }

        return body;
    }

    private static void writeParameter(Writer writer, Type paramType, String name, List<String> values, boolean remain,
        boolean escape) throws IOException {
        if (CollectionUtils.isEmpty(values)) {
            return;
        }
        if (values.size() == 1) {
            // 单参数对象类型为集合的情况
            if (isCollectionType(paramType, name)) {
                writeArray(writer, name, values, escape);
            } else {
                writeObject(writer, name, values.get(0), escape);
            }
        } else {
            writeArray(writer, name, values, escape);
        }
        if (remain) {
            writer.append(',');
        }
    }

    private static void writeObject(Writer writer, String key, String value, boolean escape) throws IOException {
        writeWithQuote(writer, decode(key));
        writer.append(':');
        writeWithQuote(writer, escapeJson(decode(value), escape));
    }

    private static void writeArray(Writer writer, String key, List<String> values, boolean escape) throws IOException {
        writeWithQuote(writer, decode(key));
        writer.append(':');
        writer.append('[');
        // 过滤掉传参 a= 的空字符串情况
        values = values.stream().filter(StringUtils::hasText).collect(Collectors.toList());
        for (Iterator<String> valueIterator = values.iterator(); valueIterator.hasNext();) {
            String value = valueIterator.next();
            if (value != null) {
                writeWithQuote(writer, escapeJson(decode(value), escape));
                if (valueIterator.hasNext()) {
                    writer.write(',');
                }
            }
        }
        writer.append(']');
    }

    private static String decode(String s) {
        try {
            return URLDecoder.decode(s, FORM_CHARSET.name());
        } catch (Exception ignored) {
            return s;
        }
    }

    private static String escapeJson(String input, boolean escape) {
        if (!escape) {
            return input;
        }
        if (input == null) {
            return null;
        }

        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '"':
                    escaped.append("\\\"");
                    break;
                case '\\':
                    escaped.append("\\\\");
                    break;
                case '\b':
                    escaped.append("\\b");
                    break;
                case '\f':
                    escaped.append("\\f");
                    break;
                case '\n':
                    escaped.append("\\n");
                    break;
                case '\r':
                    escaped.append("\\r");
                    break;
                case '\t':
                    escaped.append("\\t");
                    break;
                default:
                    // 对于 ASCII 控制字符（0x00 到 0x1F），也进行转义
                    if (c <= 0x1F) {
                        escaped.append(String.format("\\u%04x", (int)c));
                    } else {
                        escaped.append(c);
                    }
                    break;
            }
        }
        return escaped.toString();
    }

    private static void writeWithQuote(Writer writer, String s) throws IOException {
        if (s.startsWith("{") && s.endsWith("}") || s.startsWith("[") && s.endsWith("]")) {
            writer.append(s);
        } else {
            writer.append('\"');
            writer.append(s);
            writer.append('\"');
        }
    }

    private static boolean isCollectionType(Type paramType, String name) {

        COLLECTION_TYPE_MATCH_CACHE.computeIfAbsent(paramType, (k) -> {
            Class<?> actualParamType;
            if (k instanceof Class<?>) {
                actualParamType = ((Class<?>)k);
            } else if (k instanceof ParameterizedType) {
                Type tempType = k;
                do {
                    tempType = ((ParameterizedType)tempType).getRawType();
                } while (!(tempType instanceof Class<?>));
                actualParamType = ((Class<?>)tempType);
            } else {
                throw new UnsupportedOperationException("unknown type: " + k.getClass().getName());
            }
            Field[] declaredFields = actualParamType.getDeclaredFields();
            Map<String, Boolean> map = new HashMap<>();
            for (Field declaredField : declaredFields) {
                boolean isCollectionType = Collection.class.isAssignableFrom(declaredField.getType());
                if (isCollectionType) { // 减小缓存，仅缓存true
                    map.put(declaredField.getName(), true);
                }
            }
            return map;
        });
        return COLLECTION_TYPE_MATCH_CACHE.get(paramType).get(name) != null;
    }

    private static class OnlyApplicationJsonContentTypeHttpHeaders extends HttpHeaders {

        public OnlyApplicationJsonContentTypeHttpHeaders(MultiValueMap<String, String> headers) {
            super(headers);
        }

        @Override
        public MediaType getContentType() {
            return MediaType.APPLICATION_JSON;
        }

        @Override
        public void setContentType(MediaType mediaType) {}
    }

    private interface ParameterExtractor {
        void extract(ParameterConsumer consumer) throws IOException;
    }

    private interface ParameterConsumer {
        void accept(String name, List<String> values, boolean last) throws IOException;
    }

    private static class ListParameterExtractor implements ParameterExtractor {

        private final Map<String, List<String>> parameters;

        public ListParameterExtractor(Map<String, List<String>> parameters) {
            this.parameters = parameters;
        }

        @Override
        public void extract(ParameterConsumer consumer) throws IOException {
            for (Iterator<Map.Entry<String, List<String>>> entryIterator = parameters.entrySet().iterator();
                entryIterator.hasNext();) {
                Map.Entry<String, List<String>> entry = entryIterator.next();
                String name = entry.getKey();
                List<String> values = entry.getValue();
                consumer.accept(name, values, entryIterator.hasNext());
            }
        }
    }

    private static class ArrayParameterExtractor implements ParameterExtractor {

        private final Map<String, String[]> parameters;

        public ArrayParameterExtractor(Map<String, String[]> parameters) {
            this.parameters = parameters;
        }

        @Override
        public void extract(ParameterConsumer consumer) throws IOException {
            for (Iterator<Map.Entry<String, String[]>> entryIterator = parameters.entrySet().iterator();
                entryIterator.hasNext();) {
                Map.Entry<String, String[]> entry = entryIterator.next();
                String name = entry.getKey();
                List<String> values = Arrays.asList(entry.getValue());
                consumer.accept(name, values, entryIterator.hasNext());
            }
        }
    }
}
