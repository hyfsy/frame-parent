
package io.github.hyfsy.frame.plugin.api;

import java.util.Map;

public interface Plugin {

    /**
     * id，唯一
     */
    default String name() {
        return getClass().getName();
    }

    default boolean active() {
        return true; // 插入即启用
    }

    /**
     * 插件扩展配置信息
     * 
     * @return 插件扩展配置信息
     */
    default Map<String, Object> attributes() {
        return null;
    }

}
