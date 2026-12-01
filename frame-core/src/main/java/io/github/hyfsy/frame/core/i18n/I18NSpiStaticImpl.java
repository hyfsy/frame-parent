
package io.github.hyfsy.frame.core.i18n;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.spi.I18NSpi;
import io.github.hyfsy.frame.api.i18n.MessageNotFoundException;

import java.util.Locale;

public class I18NSpiStaticImpl implements I18NSpi {

    @Override
    public String getMessage(ErrorCode errorCode, Object... args) throws MessageNotFoundException {
        return I18NStatic.getMessage(errorCode, args);
    }

    @Override
    public String getMessage(ErrorCode errorCode, Locale locale, Object... args) throws MessageNotFoundException {
        return I18NStatic.getMessage(errorCode, locale, args);
    }

    @Override
    public String getMessage(String code, Object... args) throws MessageNotFoundException {
        return I18NStatic.getMessage(code, args);
    }

    @Override
    public String getMessage(String code, Locale locale, Object... args) throws MessageNotFoundException {
        return I18NStatic.getMessage(code, locale, args);
    }

    @Override
    public String getMessage(String code, String defaultMessage, Locale locale, Object... args) throws MessageNotFoundException {
        return I18NStatic.getMessage(code, defaultMessage, locale, args);
    }
}
