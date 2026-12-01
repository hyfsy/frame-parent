
package io.github.hyfsy.frame.core.route.discovery.metadata;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.github.hyfsy.frame.core.route.ServiceMetadata;

public class DefaultServiceMetadata implements ServiceMetadata {

    private final Map<String, String> customMetadataMap = new ConcurrentHashMap<>();

    @Override
    public String getMetadata(String key) {
        return customMetadataMap.get(key);
    }

    @Override
    public String getMetadata(String key, String defaultValue) {
        String metadata = getMetadata(key);
        if (metadata == null) {
            return defaultValue;
        }
        return metadata;
    }

    @Override
    public Map<String, String> getMetadataMap() {
        return customMetadataMap;
    }

    @Override
    public void putMetadata(String key, String value) {
        customMetadataMap.put(key, value);
    }

    @Override
    public void removeMetadata(String key) {
        customMetadataMap.remove(key);
    }
}
