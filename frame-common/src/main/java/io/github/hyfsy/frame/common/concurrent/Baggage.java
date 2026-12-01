
package io.github.hyfsy.frame.common.concurrent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Baggage {

    private static final ThreadLocal<Baggage> THREAD_LOCAL;

    static {
        THREAD_LOCAL = TtlOp.enabled() ? TtlOp.withInitial(() -> null) : ThreadLocal.withInitial(() -> null);
    }

    private Baggage() {}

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

    public static String getUserData(String key) {
        if (key == null) {
            return null;
        }
        Baggage baggage = Baggage.get();
        return baggage != null ? baggage.getUserData0(key) : null;
    }

    public static String putUserData(String key, String value) {
        if (key == null || value == null) {
            return null;
        }
        return createBaggageIfNotExists(true).putUserData0(key, value);
    }

    public static String removeUserData(String key) {
        if (key == null) {
            return null;
        }
        Baggage baggage = Baggage.get();
        return baggage != null ? baggage.removeUserData0(key) : null;
    }

    public static Object getAttachment(String key) {
        if (key == null) {
            return null;
        }
        Baggage baggage = Baggage.get();
        return baggage != null ? baggage.getAttachment0(key) : null;
    }

    public static Object putAttachment(String key, Object value) {
        if (key == null || value == null) {
            return null;
        }
        return createBaggageIfNotExists(true).putAttachment0(key, value);
    }

    public static Object removeAttachment(String key) {
        if (key == null) {
            return null;
        }
        Baggage baggage = Baggage.get();
        return baggage != null ? baggage.removeAttachment0(key) : null;
    }

    // public static Map<String, String> getUserDataMap() {
    // Baggage baggage = Baggage.get();
    // return baggage != null ? baggage.getUserDataMap0() : null;
    // }
    //
    // public static String getAttribute(String key) {
    // Baggage baggage = Baggage.get();
    // return baggage != null ? baggage.getAttribute0(key) : null;
    // }
    //
    // public static String putAttribute(String key, String value) {
    // return createBaggageIfNotExists(true).putAttribute0(key, value);
    // }
    //
    // public static String removeAttribute(String key) {
    // Baggage baggage = Baggage.get();
    // return baggage != null ? baggage.removeAttribute0(key) : null;
    // }
    //
    // public static Map<String, String> getAttributeMap() {
    // Baggage baggage = Baggage.get();
    // return baggage != null ? baggage.getAttributes0() : null;
    // }

    // public static <T> T getAttachment(String key, Class<T> clazz) {
    // Baggage baggage = Baggage.get();
    // return baggage != null ? clazz.cast(baggage.getAttachment0(key)) : null;
    // }

    // public static Map<String, Object> getAttachmentMap() {
    // Baggage baggage = Baggage.get();
    // return baggage != null ? baggage.getAttachments0() : null;
    // }

    public static Baggage get() {
        return THREAD_LOCAL.get();
    }

    public static void set(Baggage baggage) {
        THREAD_LOCAL.set(baggage);
    }

    public static void remove() {
        THREAD_LOCAL.remove();
    }

    static Baggage createBaggageIfNotExists(boolean setToThreadLocal) {
        Baggage baggage = Baggage.get();
        if (baggage == null) {
            Baggage newBaggage = new Baggage();
            if (setToThreadLocal) {
                Baggage.set(newBaggage);
            }
            return newBaggage;
        } else {
            return baggage;
        }
    }

    String getUserData0(String key) {
        return attributes == null ? null : attributes.get(key);
    }

    String putUserData0(String key, String value) {
        if (this.attributes == null) {
            this.attributes = new ConcurrentHashMap<>(32);
        }
        return attributes.put(key, value);
    }

    String removeUserData0(String key) {
        return this.attributes != null ? this.attributes.remove(key) : null;
    }

    Map<String, String> getUserDataMap0() {
        return attributes;
    }

    String getAttribute0(String key) {
        return localAttributes == null ? null : localAttributes.get(key);
    }

    String putAttribute0(String key, String value) {
        if (this.localAttributes == null) {
            this.localAttributes = new ConcurrentHashMap<>(32);
        }
        return localAttributes.put(key, value);
    }

    String removeAttribute0(String key) {
        return this.localAttributes != null ? this.localAttributes.remove(key) : null;
    }

    Map<String, String> getAttributes0() {
        return localAttributes;
    }

    Object getAttachment0(String key) {
        return attachments == null ? null : attachments.get(key);
    }

    Object putAttachment0(String key, Object value) {
        if (this.attachments == null) {
            this.attachments = new ConcurrentHashMap<>(32);
        }
        return attachments.put(key, value);
    }

    Object removeAttachment0(String key) {
        return this.attachments != null ? this.attachments.remove(key) : null;
    }

    Map<String, Object> getAttachments0() {
        return attachments;
    }

    // public String getUserData(String key) {
    // return attributes == null ? null : attributes.get(key);
    // }
    //
    // public String putUserData(String key, String value) {
    // if (this.attributes == null) {
    // this.attributes = new LinkedHashMap<>(32);
    // }
    // return attributes.put(key, value);
    // }
    //
    // public String removeUserData(String key) {
    // return this.attributes != null ? this.attributes.remove(key) : null;
    // }
    //
    // public Map<String, String> getUserDataMap() {
    // return attributes;
    // }
    //
    // public String getAttribute(String key) {
    // return localAttributes == null ? null : localAttributes.get(key);
    // }
    //
    // public String putAttribute(String key, String value) {
    // if (this.localAttributes == null) {
    // this.localAttributes = new LinkedHashMap<>(32);
    // }
    // return localAttributes.put(key, value);
    // }
    //
    // public String removeAttribute(String key) {
    // return this.localAttributes != null ? this.localAttributes.remove(key) : null;
    // }
    //
    // public Map<String, String> getAttributes() {
    // return localAttributes;
    // }
    //
    // public Object getAttachment(String key) {
    // return attachments == null ? null : attachments.get(key);
    // }
    //
    // public Object putAttachment(String key, Object value) {
    // if (this.attachments == null) {
    // this.attachments = new LinkedHashMap<>(32);
    // }
    // return attachments.put(key, value);
    // }
    //
    // public Object removeAttachment(String key) {
    // return this.attachments != null ? this.attachments.remove(key) : null;
    // }
    //
    // public Map<String, Object> getAttachments() {
    // return attachments;
    // }

    public static String exportUserData() {
        Baggage baggage = get();
        return baggage == null ? null : baggage.exportUserData0();
    }

    private String exportUserData0() {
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
    private static final String USERDATA = "BaggageUserData";
    private static final String ATTRIBUTES = "BaggageAttributes";

    public static void importUserData(String userData) {
        if (userData == null) {
            return;
        }
        Baggage baggage = createBaggageIfNotExists(true);
        baggage.importUserData0(userData);
    }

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
