
package io.github.hyfsy.frame.message.transaction.phasecommit;

import io.github.hyfsy.frame.message.transaction.MessageTransactionProcessor;
import io.github.hyfsy.frame.message.transaction.NoOpMessageTransactionProcessor;

import java.lang.annotation.*;

/**
 * 启用消息事务环境
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PhaseCommitMessageTransactional {

    /**
     * 事务消息处理器
     *
     * @return 事务消息处理器类
     */
    Class<? extends MessageTransactionProcessor<?>> processor() default NoOpMessageTransactionProcessor.class;

}
