
package io.github.hyfsy.frame.message.transaction;

import java.lang.annotation.*;

/**
 * 启用消息事务环境
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MessageTransactional {

}
