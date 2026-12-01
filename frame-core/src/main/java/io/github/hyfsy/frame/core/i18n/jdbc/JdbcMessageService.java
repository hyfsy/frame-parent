
package io.github.hyfsy.frame.core.i18n.jdbc;

import java.util.List;
import java.util.Locale;

public interface JdbcMessageService {

    List<MessagePO> listMessages();

    List<MessagePO> listMessages(String locale);

    List<MessagePO> listMessages(String locale, String type);

    MessagePO getMessage(Long id);

    MessagePO getMessage(String locale, String type, String code);

    int insertMessage(MessagePO messagePO);

    int updateMessage(MessagePO messagePO);

    int deleteMessage(Long id);

    default List<MessagePO> listMessages(Locale locale) {
        return listMessages(locale.toString());
    }

    default List<MessagePO> listMessages(Locale locale, String type) {
        return listMessages(locale.toString(), type);
    }

    default MessagePO getMessage(Locale locale, String type, String code) {
        return getMessage(locale.toString(), type, code);
    }
}
