
package io.github.hyfsy.frame.plugin;

import java.util.Date;

public class Status {

    /**
     * 发生时间
     */
    private final Date date = new Date();
    /**
     * 级别
     */
    private String level;
    /**
     * 类型
     */
    private String type;
    /**
     * 消息
     */
    private String message;
    /**
     * 插件信息，可能为空
     */
    private PluginInfo pluginInfo;
    /**
     * 导致该状态产生的对象
     */
    private Object origin;
    /**
     * 异常信息，可能为空
     */
    private Throwable exception;

    public Date getDate() {
        return date;
    }

    public String getLevel() {
        return level;
    }

    public Status setLevel(String level) {
        this.level = level;
        return this;
    }

    public String getType() {
        return type;
    }

    public Status setType(String type) {
        this.type = type;
        return this;
    }

    public String getMessage() {
        return message;
    }

    public Status setMessage(String message) {
        this.message = message;
        return this;
    }

    public PluginInfo getPluginInfo() {
        return pluginInfo;
    }

    public Status setPluginInfo(PluginInfo pluginInfo) {
        this.pluginInfo = pluginInfo;
        return this;
    }

    public Object getOrigin() {
        return origin;
    }

    public Status setOrigin(Object origin) {
        this.origin = origin;
        return this;
    }

    public Throwable getException() {
        return exception;
    }

    public Status setException(Throwable exception) {
        this.exception = exception;
        return this;
    }

    public static class Level {
        public static final String DEBUG = "DEBUG";
        public static final String INFO = "INFO";
        public static final String WARN = "WARN";
        public static final String ERROR = "ERROR";
    }

    // TODO 需完善
    public static class Type {

        public static final String START_INSTALL = "START_INSTALL";
        public static final String INSTALLED = "INSTALLED";
        public static final String INSTALL_FAILED = "INSTALL_FAILED";

        public static final String START_UNINSTALL = "START_UNINSTALL";
        public static final String UNINSTALLED = "UNINSTALLED";
        public static final String UNINSTALL_FAILED = "UNINSTALL_FAILED";

        public static final String START_ENABLE = "START_ENABLE";
        public static final String ENABLED = "ENABLED";
        public static final String ENABLE_FAILED = "ENABLE_FAILED";

        public static final String START_DISABLE = "START_DISABLE";
        public static final String DISABLED = "DISABLED";
        public static final String DISABLE_FAILED = "DISABLE_FAILED";

        public static final String PACKAGE_CREATED = "PACKAGE_CREATED";
        public static final String PACKAGE_CREATE_FAILED = "PACKAGE_CREATE_FAILED";
        public static final String PACKAGE_DESTROYED = "PACKAGE_DESTROYED";

    }
}
