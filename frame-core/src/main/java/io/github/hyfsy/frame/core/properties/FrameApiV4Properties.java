

package io.github.hyfsy.frame.core.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import io.github.hyfsy.frame.common.constant.FrameConstants;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".api.v4")
public class FrameApiV4Properties {

    /**
     * 启用ApiV4功能
     */
    private boolean enabled = true;

    /**
     * Validate校验
     */
    private final Validation validation = new Validation();

    private final I18n i18n = new I18n();

    public static final class Validation {

        /**
         * 启用校验处理功能
         */
        private boolean enabled = true;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    public static final class I18n {

        /**
         * 启用国际化功能
         */
        private boolean enabled = true;
        /**
         * 找不到给定code对应的消息是否报错
         */
        private boolean failOnMessageNotFound = false;
        /**
         * 消息源类型
         */
        private Type type = Type.DEFAULT;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isFailOnMessageNotFound() {
            return failOnMessageNotFound;
        }

        public void setFailOnMessageNotFound(boolean failOnMessageNotFound) {
            this.failOnMessageNotFound = failOnMessageNotFound;
        }

        public Type getType() {
            return type;
        }

        public void setType(Type type) {
            this.type = type;
        }

        public enum Type {
            NONE, //
            DEFAULT, //
            NACOS, //
            JDBC, //
            ;
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Validation getValidation() {
        return validation;
    }

    public I18n getI18n() {
        return i18n;
    }
}
