
package io.github.hyfsy.frame.message.exactlyonce;

import java.util.Date;

public interface MessageExactlyOnceService {

    /**
     * 查询指定消息是否已经被消费
     * 
     * @param messageId 消息唯一ID
     * @return 如果消息被消费过，返回true，否则返回false
     */
    ExactlyOnceMessage query(String messageId);

    /**
     * 消费消息标记
     * 
     * @param messageId 消息唯一ID
     * @return 如果消息被消费过，返回true，否则返回false
     */
    boolean consume(String messageId);

    /**
     * 删除过期时间前的消费消息标记
     * 
     * @param expireDate 过期时间
     */
    void clean(Date expireDate);

}
