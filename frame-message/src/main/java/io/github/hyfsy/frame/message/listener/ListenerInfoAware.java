package io.github.hyfsy.frame.message.listener;

import java.lang.reflect.Type;

/**
 * 内部使用
 */
public interface ListenerInfoAware {
    Type getMessageType();
    Object getConversionHint();
}
