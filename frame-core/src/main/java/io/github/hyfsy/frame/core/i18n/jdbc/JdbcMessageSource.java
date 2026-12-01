
package io.github.hyfsy.frame.core.i18n.jdbc;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import io.github.hyfsy.frame.core.i18n.ReloadableMessageSource;
import org.springframework.context.support.StaticMessageSource;

public class JdbcMessageSource extends StaticMessageSource implements ReloadableMessageSource {

    private final Map<String, Boolean> messageCache = new ConcurrentHashMap<>();
    private final JdbcMessageService jdbcMessageService;

    public JdbcMessageSource(JdbcMessageService jdbcMessageService) {
        this.jdbcMessageService = jdbcMessageService;
    }

    @Override
    protected String resolveCodeWithoutArguments(String code, Locale locale) {
        lazyLoadMessages(code, locale);
        return super.resolveCodeWithoutArguments(code, locale);
    }

    @Override
    protected MessageFormat resolveCode(String code, Locale locale) {
        lazyLoadMessages(code, locale);
        return super.resolveCode(code, locale);
    }

    protected void lazyLoadMessages(String code, Locale locale) {
        messageCache.computeIfAbsent(locale.toString(), k -> {
            Map<String, String> messageMap = jdbcMessageService.listMessages(locale).stream()
                .collect(Collectors.toMap(MessagePO::getCode, MessagePO::getMessage));
            addMessages(messageMap, locale);
            return true;
        });
    }

    @Override
    public void reloadMessage(Locale locale) {
        messageCache.remove(locale.toString());
    }

    @Override
    public void reloadMessage(Locale locale, String type) {
        messageCache.remove(locale.toString());
    }

    @Override
    public void reloadMessage(Locale locale, String type, String code) {
        MessagePO message = jdbcMessageService.getMessage(locale, type, code);
        if (message != null) {
            addMessage(code, locale, message.getMessage());
        }
    }
}
