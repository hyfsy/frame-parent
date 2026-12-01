
package io.github.hyfsy.frame.core.route.test.metadata;

import java.util.Map;

/**
 * 可查询和监听，随后可以随时添加和修改
 */
public interface LabelManager {

    String getLabel(String name);

    Map<String, String> getLabelMap();

    void putLabel(String name, String value);

    void removeLabel(String name);

}
