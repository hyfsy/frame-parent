

package io.github.hyfsy.frame.api;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public interface BusinessExceptionTranslator<T extends Throwable> {

    BusinessException translate(T e);

}
