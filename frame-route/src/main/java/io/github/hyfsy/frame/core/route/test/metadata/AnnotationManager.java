
package io.github.hyfsy.frame.core.route.test.metadata;

import java.util.Map;

/**
 * 非标识的元数据。 客户端程序（例如工具和库）能够获取这些元数据信息。
 */
public interface AnnotationManager {

    String getAnnotation(String name);

    Map<String, String> getAnnotationMap();

    void putAnnotation(String name, String value);

    void removeAnnotation(String name);

}
