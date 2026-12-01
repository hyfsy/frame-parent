

package io.github.hyfsy.frame.core.i18n;

import java.util.Locale;

import io.github.hyfsy.frame.core.properties.FrameApiV4Properties;
import io.github.hyfsy.frame.api.ErrorCodeTransformer;
import io.github.hyfsy.frame.api.SimpleErrorCode;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.lang.Nullable;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.spi.I18NSpi;
import io.github.hyfsy.frame.api.i18n.MessageNotFoundException;

/**
 * 外部使用
 *
 * @since 1.0.0
 * @author hyf
 */
public class I18NSpiImpl implements I18NSpi {

    @Nullable
    private final MessageSource messageSource;
    @Nullable
    private final ErrorCodeTransformer errorCodeTransformer;
    private final FrameApiV4Properties frameApiV4Properties;

    public I18NSpiImpl(MessageSource messageSource, ErrorCodeTransformer errorCodeTransformer, FrameApiV4Properties frameApiV4Properties) {
        this.messageSource = messageSource;
        this.errorCodeTransformer = errorCodeTransformer;
        this.frameApiV4Properties = frameApiV4Properties;
    }

    @Override
    public String getMessage(ErrorCode errorCode, Object... args) throws MessageNotFoundException {
        return getMessage(errorCode, null, args);
    }

    @Override
    public String getMessage(ErrorCode errorCode, Locale locale, Object... args) throws MessageNotFoundException {
        ErrorCodeTransformer errorCodeTransformer = getErrorCodeTransformer();
        String code = errorCodeTransformer.getCode(errorCode);
        String defaultMessage = errorCodeTransformer.getDefaultMessage(errorCode);
        // 人为动态组装的，一般直接用msg返回，无需国际化处理（feign接口调用异常转换等情况）
        if (errorCode instanceof SimpleErrorCode) {
            return errorCode.getMsg();
        }
        return getMessage(code, defaultMessage, locale, args);
    }

    @Override
    public String getMessage(String code, Object... args) throws MessageNotFoundException {
        return getMessage(code, null, args);
    }

    @Override
    public String getMessage(String code, Locale locale, Object... args) throws MessageNotFoundException {
        return getMessage(code, null, null, args);
    }

    @Override
    public String getMessage(String code, String defaultMessage, Locale locale, Object... args) throws MessageNotFoundException {

        if (locale == null) {
            locale = LocaleContextHolder.getLocale();
        }

        if (messageSource == null) {
            return getFallbackMessage(code, defaultMessage, locale, args);
        }

        try {
            return messageSource.getMessage(code, args, defaultMessage, locale);
        } catch (NoSuchMessageException e) {
            return getFallbackMessage(code, defaultMessage, locale, args);
        }
    }

    private ErrorCodeTransformer getErrorCodeTransformer() {
        if (errorCodeTransformer == null) {
            return ErrorCodeTransformer.MSG;
        }
        return errorCodeTransformer;
    }

    private String getFallbackMessage(String code, String defaultMessage, Locale locale, Object... args) {
        if (defaultMessage != null) {
            return defaultMessage;
        }
        if (frameApiV4Properties.getI18n().isFailOnMessageNotFound()) {
            throw new MessageNotFoundException(code, locale);
        }
        return code;
    }
}
