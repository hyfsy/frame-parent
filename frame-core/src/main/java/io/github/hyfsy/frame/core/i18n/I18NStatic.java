

package io.github.hyfsy.frame.core.i18n;

import java.util.Locale;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.spi.I18NSpi;

/**
 * 内部使用
 *
 * @since 1.0.0
 * @author hyf
 */
class I18NStatic implements ApplicationContextAware {

    private static volatile I18NSpi i18NSpi;

    public static String getMessage(ErrorCode errorCode, Object... args) {
        return getI18N().getMessage(errorCode, args);
    }

    public static String getMessage(ErrorCode errorCode, Locale locale, Object... args) {
        return getI18N().getMessage(errorCode, locale, args);
    }

    public static String getMessage(String code, Object... args) {
        return getI18N().getMessage(code, args);
    }

    public static String getMessage(String code, Locale locale, Object... args) {
        return getI18N().getMessage(code, locale, args);
    }

    public static String getMessage(String code, String defaultMessage, Locale locale, Object... args) {
        return getI18N().getMessage(code, defaultMessage, locale, args);
    }

    private static I18NSpi getI18N() {
        if (i18NSpi == null) {
            throw new IllegalStateException("I18N not been initialized");
        }
        return i18NSpi;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        i18NSpi = applicationContext.getBean(I18NSpi.class);
    }
}
