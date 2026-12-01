
package io.github.hyfsy.frame.plugin.config.api;

import io.github.hyfsy.frame.api.ErrorCode;

public enum PluginErrorCode implements ErrorCode {
    FAILED(2763, "插件功能执行失败！"), //
    PLUGIN_NOT_FOUND(2764, "插件不存在：{0}"), //
    PLUGIN_PACKAGE_NOT_FOUND(2765, "插件包不存在：{0}"), //
    ;

    private final int code;
    private final String msg;

    PluginErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
