
package io.github.hyfsy.frame.core.route.test.metadata;

import java.util.Map;

/**
 * 应用自身的信息
 */
public interface MetadataManager extends LabelManager, AnnotationManager {

    String getMetadata(String name);

    Map<String, String> getMetadataMap();

    void putMetadata(String name, String value);

    void removeMetadata(String name);
}
