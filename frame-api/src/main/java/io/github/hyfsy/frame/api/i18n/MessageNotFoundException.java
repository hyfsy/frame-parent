
package io.github.hyfsy.frame.api.i18n;

import io.github.hyfsy.frame.common.exception.FrameRuntimeException;

import java.util.Locale;

public class MessageNotFoundException extends FrameRuntimeException {

    private final String code;
    private final Locale locale;

    /**
     * Create a new exception.
     * 
     * @param code code that could not be resolved for given locale
     * @param locale locale that was used to search for the code within
     */
    public MessageNotFoundException(String code, Locale locale) {
        super("No message found under code '" + code + "' for locale '" + locale + "'.");
        this.code = code;
        this.locale = locale;
    }

    public String getCode() {
        return code;
    }

    public Locale getLocale() {
        return locale;
    }
}
