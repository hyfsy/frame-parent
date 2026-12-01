
package io.github.hyfsy.frame.plugin.api;

import java.lang.annotation.*;

/**
 * 插件描述，放插件实现类上
 * @deprecated 推荐包级别添加配置文件 resources/frame-plugin.config
 */
@Deprecated
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PluginDescription {

    /**
     * 中文名称
     * 
     * @return 中文名称
     */
    String chineseName();

    /**
     * 插件版本
     *
     * @return 插件版本
     */
    String version() default "";

    /**
     * 支持的版本
     * 
     * @return 支持的版本
     */
    String supportVersion();

    /**
     * 业务分类
     * 
     * @return 业务分类
     */
    String bizType();

    /**
     * 依赖关系
     * 
     * @return 依赖关系
     */
    String[] dependencies();

    /**
     * 描述
     * 
     * @return 描述
     */
    String description();

}
