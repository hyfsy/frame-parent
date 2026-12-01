

package io.github.hyfsy.frame.api;

/**
 * 错误码接口，不同业务有不同的实现
 *
 * @since 1.0.0
 * @author hyf
 */
public interface ErrorCode {

    int getCode();

    String getMsg();

    String name();
}
