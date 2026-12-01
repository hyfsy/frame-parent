
package io.github.hyfsy.frame.plugin.spring;

/**
 * 插件规格自定义，允许添加上下文的配置类，全上下文生效
 */
public interface PluginSpecificationCustomizer {

    void customize(PluginSpecification specification);

}
