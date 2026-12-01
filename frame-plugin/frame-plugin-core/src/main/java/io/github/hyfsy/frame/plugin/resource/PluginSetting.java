
package io.github.hyfsy.frame.plugin.resource;

public interface PluginSetting {

    // @Deprecated
    // default String packageVersion() {
    // return "1.0.0";
    // }

    default ClassLoaderType classLoaderType() {
        // 为什么用C3不用C2？
        // 假设现在插件定义了多个bean，放到了Spring容器里，插件对象自身引用了一个bean，这时用C2有个问题
        // 按照插件优先原则，Spring容器里的bean的类是AppClassLoader加载的，插件对象引用字段的类是PluginClassLoader加载的
        // 这就会导致插件对象注入失败，找不到对应类型的bean
        // 而使用C3应用优先，则插件对象引用字段的类也是AppClassLoader加载的
        // 后续修改这个地方需要注意
        return ClassLoaderType.C3;
    }

    // @Deprecated
    // default boolean builtIn() {
    // return false;
    // }
    //
    // @Deprecated
    // default String pluginVersion() {
    // return "1.0.0";
    // }

    enum ClassLoaderType {
        C0, // 插件优先隔离
        C1, // 应用优先隔离
        C2, // 插件优先
        C3, // 应用优先
        ;
    }

}
