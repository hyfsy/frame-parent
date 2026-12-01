
package io.github.hyfsy.frame.message.listener;

import org.apache.rocketmq.common.filter.ExpressionType;

@Deprecated
enum SelectorType {

    /**
     * @see ExpressionType#TAG
     */
    TAG,

    /**
     * @see ExpressionType#SQL92
     */
    SQL92
}
