
package io.github.hyfsy.frame.core.route.spring;

import java.util.Map;

import org.springframework.util.LinkedMultiValueMap;

/**
 * 提供单值初始化逻辑
 */
public class SingleLinkedMultiValueMapAdapter<K, V> extends LinkedMultiValueMap<K, V> {

    public SingleLinkedMultiValueMapAdapter(Map<K, V> otherMap) {
        for (Entry<K, V> entry : otherMap.entrySet()) {
            add(entry.getKey(), entry.getValue());
        }
    }
}
