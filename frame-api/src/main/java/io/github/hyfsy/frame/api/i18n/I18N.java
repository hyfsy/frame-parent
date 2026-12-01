
package io.github.hyfsy.frame.api.i18n;

import java.util.List;
import java.util.Locale;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.spi.I18NSpi;
import io.github.hyfsy.frame.common.spi.SpiLoader;

public class I18N {

    private static I18NSpi i18NSpi = new DefaultI18NSpi();

    static {
        List<I18NSpi> i18NSpis = SpiLoader.load(I18NSpi.class);
        if (!i18NSpis.isEmpty()) {
            i18NSpi = i18NSpis.get(0);
        }
    }

    public static String getMessage(ErrorCode errorCode, Object... args) throws MessageNotFoundException {
        return getI18N().getMessage(errorCode, args);
    }

    public static String getMessage(ErrorCode errorCode, Locale locale, Object... args)
        throws MessageNotFoundException {
        return getI18N().getMessage(errorCode, locale, args);
    }

    public static String getMessage(String code, Object... args) throws MessageNotFoundException {
        return getI18N().getMessage(code, args);
    }

    public static String getMessage(String code, Locale locale, Object... args) throws MessageNotFoundException {
        return getI18N().getMessage(code, locale, args);
    }

    public static String getMessage(String code, String defaultMessage, Locale locale, Object... args) throws MessageNotFoundException {
        return getI18N().getMessage(code, defaultMessage, locale, args);
    }

    private static I18NSpi getI18N() {
        return i18NSpi;
    }

    private static class DefaultI18NSpi implements I18NSpi {

        @Override
        public String getMessage(ErrorCode errorCode, Object... args) throws MessageNotFoundException {
            return errorCode.getMsg();
        }

        @Override
        public String getMessage(ErrorCode errorCode, Locale locale, Object... args) throws MessageNotFoundException {
            return errorCode.getMsg();
        }

        @Override
        public String getMessage(String code, Object... args) throws MessageNotFoundException {
            return code;
        }

        @Override
        public String getMessage(String code, Locale locale, Object... args) throws MessageNotFoundException {
            return code;
        }

        @Override
        public String getMessage(String code, String defaultMessage, Locale locale, Object... args) throws MessageNotFoundException {
            return defaultMessage;
        }
    }
}