
package io.github.hyfsy.frame.message.rabbitmq.extension;

import io.github.hyfsy.frame.common.concurrent.NamedThreadFactory;
import io.github.hyfsy.frame.message.exactlyonce.MessageExactlyOnceProperties;
import io.github.hyfsy.frame.message.exactlyonce.MessageExactlyOnceService;
import io.github.hyfsy.frame.message.Loggers;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.transaction.annotation.Transactional;

import com.rabbitmq.client.Channel;

import java.util.Date;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ExactlyOnceMessageListenerEnhancer implements MessageListenerEnhancer, InitializingBean, DisposableBean {

    private final MessageExactlyOnceService    messageExactlyOnceService;
    private final MessageExactlyOnceProperties properties;
    private       boolean                      tableNotExists;
    private ScheduledExecutorService cleanExecutorService;

    public ExactlyOnceMessageListenerEnhancer(MessageExactlyOnceService messageExactlyOnceService,
        MessageExactlyOnceProperties properties) {
        this.messageExactlyOnceService = messageExactlyOnceService;
        this.properties = properties;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        this.tableNotExists = !checkTableExists();
        if (properties.isCurrentClean()) {
            this.cleanExecutorService =
                Executors.newSingleThreadScheduledExecutor(new NamedThreadFactory("exactly-once-table-clean-", 1));
            this.cleanExecutorService.scheduleWithFixedDelay(() -> {
                Loggers.MESSAGE.info("clean exactly-once message");
                messageExactlyOnceService
                    .clean(new Date(System.currentTimeMillis() - properties.getCleanBefore().getSeconds() * 1000L));
            }, 0, properties.getCleanInterval().toMillis(), TimeUnit.MILLISECONDS);
        }
    }

    @Override
    public void destroy() throws Exception {
        if (properties.isCurrentClean()) {
            this.cleanExecutorService.shutdown();
        }
    }

    // TODO 所有消息消费都有，粒度太大
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Object invoke(Channel channel, Message message, MethodInvocation invocation) throws Throwable {

        if (tableNotExists) {
            return invocation.proceed();
        }

        if (!exactlyOnceEnabled(channel, message, invocation)) {
            return invocation.proceed();
        }

        // 添加消费表记录
        boolean consumed = messageExactlyOnceService.consume(message.getMessageProperties().getMessageId());
        if (!consumed) {
            return null; // void
        }
        return invocation.proceed();
    }

    private boolean checkTableExists() {
        try {
            messageExactlyOnceService.query("0");
            return true;
        } catch (Exception e) {
            // 不同数据库不一样，暂时注释
            // // BadSqlGrammarException -> SQLSyntaxErrorException
            // if (e.getCause().getMessage().matches("Table '(.*?)' doesn't exist")) {
            // Loggers.MESSAGE.warn("ExactlyOnce table doesn't exist, ignore related function");
            // return false;
            // }
            // throw e;
            Loggers.MESSAGE.warn("ExactlyOnce table doesn't exist, ignore related function");
            return false;
        }
    }

    protected boolean exactlyOnceEnabled(Channel channel, Message message, MethodInvocation invocation) {
        // invocation 非实际的 listener 方法
        // Transactional annotation = invocation.getMethod().getAnnotation(Transactional.class);
        // return annotation != null;
        return true;
    }
}
