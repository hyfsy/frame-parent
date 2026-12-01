
package io.github.hyfsy.frame.plugin.demo.api;

import io.github.hyfsy.frame.plugin.api.Plugin;

/**
 * 接口内可编写扩展需要的能力，此处表示仅获取基本的描述信息
 */
public interface TestPlugin extends Plugin {

    String getDescription();

}
