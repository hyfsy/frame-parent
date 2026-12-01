
package io.github.hyfsy.frame.core.i18n;

import org.springframework.context.MessageSource;

import java.util.Locale;

public interface ReloadableMessageSource extends MessageSource {

    void reloadMessage(Locale locale);

    void reloadMessage(Locale locale, String type);

    /**
     * 刷新消息源的消息
     *
     * @param locale 语言
     * @param type 进一步区分的类型，扩展，用于业务需要
     * @param code 消息代码
     */
    void reloadMessage(Locale locale, String type, String code);

}
