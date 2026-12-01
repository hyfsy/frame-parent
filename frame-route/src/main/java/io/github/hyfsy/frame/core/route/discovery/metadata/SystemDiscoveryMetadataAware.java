

package io.github.hyfsy.frame.core.route.discovery.metadata;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class SystemDiscoveryMetadataAware implements DiscoveryMetadataAware {

    public static final String PREFIX_METADATA_SYSTEM_PROPERTIES = "metadata.";
    public static final String PREFIX_METADATA_SYSTEM_ENV = "METADATA_";

    @Override
    public void setMetadataMap(Map<String, String> metadata) {
        Map<String, String> systemPropertiesMetadata = parseSystemPropertiesMetadata();
        Map<String, String> systemEnvMetadata = parseSystemEnvMetadata();

        Map<String, String> mergedMetadata = new HashMap<>();
        mergedMetadata.putAll(systemEnvMetadata);
        mergedMetadata.putAll(systemPropertiesMetadata); // prior

        mergedMetadata.forEach(metadata::putIfAbsent);
    }

    private Map<String, String> parseSystemPropertiesMetadata() {
        Map<String, String> map = new HashMap<>();
        Properties properties = System.getProperties();
        properties.forEach((k, v) -> {
            String key = String.valueOf(k);
            if (key.toLowerCase(Locale.ROOT).startsWith(PREFIX_METADATA_SYSTEM_PROPERTIES)) {
                String metaKey = key.substring((PREFIX_METADATA_SYSTEM_PROPERTIES).length());
                map.put(metaKey, String.valueOf(v));
            }
        });
        return map;
    }

    private Map<String, String> parseSystemEnvMetadata() {
        Map<String, String> map = new HashMap<>();
        Map<String, String> env = System.getenv();
        env.forEach((k, v) -> {
            if (k.startsWith(PREFIX_METADATA_SYSTEM_ENV)) {
                String metaKey =
                    k.substring((PREFIX_METADATA_SYSTEM_ENV).length()).replace("_", ".").toLowerCase(Locale.ROOT);
                map.put(metaKey, v);
            }
        });
        return map;
    }
}
