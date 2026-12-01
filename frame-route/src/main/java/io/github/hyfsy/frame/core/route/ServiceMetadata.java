
package io.github.hyfsy.frame.core.route;

import java.util.Map;

/**
 * TODO 可动态推送值等
 * TODO 动态tag
 */
public interface ServiceMetadata {

    String getMetadata(String key);

    String getMetadata(String key, String defaultValue);

    Map<String, String> getMetadataMap();

    void putMetadata(String key, String value);

    void removeMetadata(String key);

}
