
package io.github.hyfsy.frame.core.registry.nacos.multi;

import java.util.List;
import java.util.Map;

public class NacosBatchHelper {

    private static final ThreadLocal<List<Object>> threadLocalLegacy = new ThreadLocal<>();

    private static final ThreadLocal<Map<String, Object>> threadLocalMap = new ThreadLocal<>();

    public static <T> void set(List<T> groupResultHolder) {
        threadLocalLegacy.set((List<Object>)groupResultHolder);
    }

    public static <T> void set(Map<String, T> groupResultHolder) {
        threadLocalMap.set((Map<String, Object>)groupResultHolder);
    }

    private static <T> T putIfAvailableLegacy(T object) {
        List<Object> groupResultHolder = threadLocalLegacy.get();
        if (groupResultHolder != null) {
            groupResultHolder.add(object);
        }
        return object;
    }

    static <T> T putIfAvailable(String groupKey, T object) {
        Map<String, Object> groupResultHolder = threadLocalMap.get();
        if (groupResultHolder != null) {
            groupResultHolder.put(groupKey, object);
        }
        putIfAvailableLegacy(object);
        return object;
    }

    static void remove() {
        threadLocalLegacy.remove();
        threadLocalMap.remove();
    }
}
