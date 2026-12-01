

package io.github.hyfsy.frame.core.i18n;

import java.util.Locale;

import org.springframework.context.HierarchicalMessageSource;
import org.springframework.context.MessageSource;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.NoSuchMessageException;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
class ResourceBundleSimpleFormatMessageSource implements HierarchicalMessageSource {

    private MessageSource parentMessageSource;

    @Override
    public String getMessage(String code, Object[] args, String defaultMessage, Locale locale) {
        if (!StringUtils.hasText(code)) {
            return defaultMessage;
        }

        String message = resourceBundleSimpleFormat(code, args, locale);
        if (StringUtils.hasText(message)) {
            return message;
        }

        return defaultMessage;
    }

    @Override
    public String getMessage(String code, Object[] args, Locale locale) throws NoSuchMessageException {
        String message = resourceBundleSimpleFormat(code, args, locale);
        if (StringUtils.hasText(message)) {
            return message;
        }
        throw new NoSuchMessageException(code, locale);
    }

    @Override
    public String getMessage(MessageSourceResolvable resolvable, Locale locale) throws NoSuchMessageException {
        String[] codes = resolvable.getCodes();
        if (ObjectUtils.isEmpty(codes)) {
            return resolvable.getDefaultMessage();
        }

        for (String code : codes) {
            String message = resourceBundleSimpleFormat(code, resolvable.getArguments(), locale);
            if (StringUtils.hasText(message)) {
                return message;
            }
        }

        String defaultMessage = resolvable.getDefaultMessage();
        if (StringUtils.hasText(defaultMessage)) {
            return defaultMessage;
        }

        throw new NoSuchMessageException(!ObjectUtils.isEmpty(codes) ? codes[codes.length - 1] : "", locale);
    }

    private String resourceBundleSimpleFormat(String code, Object[] args, Locale locale) {
        if (ObjectUtils.isEmpty(args)) {
            return code; // always return message
        }

        StringBuilder sb = new StringBuilder();
        int start = -1;
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            if (c == '{') {
                start = i;
            } else if (c == '}') {
                int idx = Integer.parseInt(code.substring(start + 1, i));
                if (idx >= 0 && idx < args.length) { // illegal, ignore or ex?
                    String replacement = String.valueOf(args[idx]);
                    sb.append(replacement);
                }
                start = -1; // reset
            } else if (start != -1) {
                // avoid append
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    @Override
    public void setParentMessageSource(MessageSource parent) {
        this.parentMessageSource = parent;
    }

    @Override
    public MessageSource getParentMessageSource() {
        return parentMessageSource;
    }
}
