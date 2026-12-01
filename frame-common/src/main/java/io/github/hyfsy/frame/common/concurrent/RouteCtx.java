
package io.github.hyfsy.frame.common.concurrent;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Deprecated
public class RouteCtx {

    private static final ThreadLocal<RouteCtx> THREAD_LOCAL;

    static {
        THREAD_LOCAL = TtlOp.enabled() ? TtlOp.withInitial(() -> null) : ThreadLocal.withInitial(() -> null);
    }

    RouteCtx() {}

    /**
     * 链路传递数据
     */
    private Map<String, String> attributes;
    /**
     * 链路本地数据
     */
    private Map<String, String> localAttributes;
    /**
     * 链路本地数据-附加项，支持任意类型
     */
    private Map<String, Object> attachments;

    public static RouteCtx get() {
        return THREAD_LOCAL.get();
    }

    public static void set(RouteCtx ctx) {
        THREAD_LOCAL.set(ctx);
    }

    public static void remove() {
        THREAD_LOCAL.remove();
    }

    public String getUserData(String key) {
        return attributes == null ? null : attributes.get(key);
    }

    public String putUserData(String key, String value) {
        if (this.attributes == null) {
            this.attributes = new LinkedHashMap<>(32);
        }
        return attributes.put(key, value);
    }

    public String removeUserData(String key) {
        return this.attributes != null ? this.attributes.remove(key) : null;
    }

    public Map<String, String> getUserDataMap() {
        return attributes;
    }

    public String getAttribute(String key) {
        return localAttributes == null ? null : localAttributes.get(key);
    }

    public String putAttribute(String key, String value) {
        if (this.localAttributes == null) {
            this.localAttributes = new LinkedHashMap<>(32);
        }
        return localAttributes.put(key, value);
    }

    public String removeAttribute(String key) {
        return this.localAttributes != null ? this.localAttributes.remove(key) : null;
    }

    public Map<String, String> getAttributes() {
        return localAttributes;
    }

    public Object getAttachment(String key) {
        return attachments == null ? null : attachments.get(key);
    }

    public Object putAttachment(String key, Object value) {
        if (this.attachments == null) {
            this.attachments = new LinkedHashMap<>(32);
        }
        return attachments.put(key, value);
    }

    public Object removeAttachment(String key) {
        return this.attachments != null ? this.attachments.remove(key) : null;
    }

    public Map<String, Object> getAttachments() {
        return attachments;
    }

    public static RouteCtx fromMap(Map<String, Object> map) {
        if (map == null) {
            return null;
        }
        RouteCtx ctx = new RouteCtx();
        ctx.importUserData0((String) map.get(USERDATA));
        ctx.importAttribute0((String) map.get(ATTRIBUTES));
        ctx.attachments = (Map<String, Object>) map.get(ATTRIBUTES);
        return ctx;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> ctx = new HashMap<>();
        ctx.put(USERDATA, exportUserData());
        ctx.put(ATTRIBUTES, exportAttributes());
        ctx.put(ATTACHMENTS, attachments);
        return ctx;
    }

    private String exportUserData() {
        return export(attributes, ENTRY_SEPARATOR, KV_SEPARATOR);
    }

    private String exportAttributes() {
        return export(localAttributes, ENTRY_SEPARATOR, KV_SEPARATOR);
    }

    private String export(Map<String, String> map, String entrySeparator, String kvSeparator) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        StringBuilder appender = new StringBuilder(256);
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (appender.length() > 0) {
                appender.append(entrySeparator);
            }
            appender.append(entry.getKey()).append(kvSeparator).append(entry.getValue());
        }
        return appender.toString();
    }

    private static final String ENTRY_SEPARATOR = "###";
    private static final String KV_SEPARATOR = "@@@";
    public static final String USERDATA = "RouteCtxUserData";
    public static final String ATTRIBUTES = "RouteCtxAttributes";
    public static final String ATTACHMENTS = "RouteCtxAttachments";

    private void importUserData0(String userData) {
        Map<String, String> map = parseImportContent(userData, ENTRY_SEPARATOR, KV_SEPARATOR);
        if (map != null && !map.isEmpty()) {
            this.attributes = map;
        }
    }

    private void importAttribute0(String attribute) {
        Map<String, String> map = parseImportContent(attribute, ENTRY_SEPARATOR, KV_SEPARATOR);
        if (map != null && !map.isEmpty()) {
            this.localAttributes = map;
        }
    }

    private Map<String, String> parseImportContent(String content, String entrySeparator, String kvSeparator) {
        if (content == null || content.isEmpty()) {
            return null;
        }

        String[] entries = content.split(entrySeparator);
        Map<String, String> map = new ConcurrentHashMap<>(Math.max(entries.length, 32));
        for (String entry : entries) {
            String[] kvPair = entry.split(kvSeparator);
            map.put(kvPair[0], kvPair[1]);
        }
        return map;
    }
}
