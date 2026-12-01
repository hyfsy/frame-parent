
package io.github.hyfsy.frame.api.spi;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.i18n.MessageNotFoundException;

import java.util.Locale;

public interface I18NSpi {

    String getMessage(ErrorCode errorCode, Object... args) throws MessageNotFoundException;

    String getMessage(ErrorCode errorCode, Locale locale, Object... args) throws MessageNotFoundException;

    String getMessage(String code, Object... args) throws MessageNotFoundException;

    String getMessage(String code, Locale locale, Object... args) throws MessageNotFoundException;

    String getMessage(String code, String defaultMessage, Locale locale, Object... args) throws MessageNotFoundException;

}
