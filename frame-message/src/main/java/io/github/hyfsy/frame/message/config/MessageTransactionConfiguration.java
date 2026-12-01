
package io.github.hyfsy.frame.message.config;

import java.util.List;

import javax.sql.DataSource;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.message.MQClient;
import io.github.hyfsy.frame.message.MQClientWrapper;
import io.github.hyfsy.frame.message.transaction.MessageTransactionProcessorRegistry;
import io.github.hyfsy.frame.message.transaction.MessageTransactionProperties;
import io.github.hyfsy.frame.message.transaction.phasecommit.MessageTransactionEnvironmentCheckerConfiguration;
import io.github.hyfsy.frame.message.transaction.phasecommit.MessageTransactionTemplate;
import io.github.hyfsy.frame.message.transaction.phasecommit.MessageTransactionalInterceptor;
import io.github.hyfsy.frame.message.transaction.phasecommit.TransactionMessageInterceptor;
import io.github.hyfsy.frame.message.transaction.phasecommit.checker.MessageTransactionEnvironmentChecker;
import io.github.hyfsy.frame.message.transaction.table.TransactionTableMQClientWrapper;
import io.github.hyfsy.frame.message.transaction.table.persistence.DefaultDbMessagePersistentService;
import io.github.hyfsy.frame.message.transaction.table.persistence.MessagePersistentService;
import org.aopalliance.intercept.MethodInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnSingleCandidate;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".message.transaction.enabled", matchIfMissing = true)
@EnableConfigurationProperties(MessageTransactionProperties.class)
public class MessageTransactionConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MessageTransactionProcessorRegistry messageTransactionProcessorRegistry() {
        return new DefaultMessageTransactionProcessorRegistry();
    }

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    @ConditionalOnMissingBean
    public MessageTransactionalAdvisor messageTransactionAdvisor(@Autowired(
        required = false) @Qualifier("messageTransactionalInterceptor") MethodInterceptor messageTransactionalInterceptor) {
        MessageTransactionalAdvisor advisor = new MessageTransactionalAdvisor(messageTransactionalInterceptor);
        // TODO
        // before tx
        // after valid/async
        advisor.setOrder(500);
        return advisor;
    }

    @Configuration
    @ConditionalOnClass({JdbcTemplate.class, TransactionTemplate.class, ObjectMapper.class})
    @ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".message.transaction.type", havingValue = "TABLE",
        matchIfMissing = true)
    public static class TransactionMessageTableConfiguration {

        @SpringApplicationName
        private String appName;

        @Bean
        @ConditionalOnMissingBean
        public MQClientWrapper transactionTableMQClientWrapper(MessagePersistentService messagePersistentService,
                                                               TransactionTemplate tjt, ObjectMapper mapper, MessageTransactionProperties properties) {
            return new TransactionTableMQClientWrapper(messagePersistentService, tjt, mapper, properties.getTable(),
                appName);
        }

        @Bean
        @ConditionalOnMissingBean
        public MessagePersistentService messagePersistentService(JdbcTemplate jt, DataSource dataSource) {
            // DbType dbType = JdbcUtils.getDbTypeByDataSource(dataSource);
            // switch (dbType) {
            //     case mysql:
            //     case oracle:
            //     case sqlserver:
            //     case gaussdb:
            //         return new DefaultDbMessagePersistentService(jt, appName);
            //     default:
            //         throw new UnsupportedOperationException("Not support database type: " + dbType);
            // }
            // 简单sql几乎兼容所有数据库，有特殊场景再放开switch
            return new DefaultDbMessagePersistentService(jt, appName);
        }
    }

    @Configuration
    @ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".message.transaction.type", havingValue = "PHASE_COMMIT")
    @ConditionalOnSingleCandidate(MQClient.class)
    @Import(MessageTransactionEnvironmentCheckerConfiguration.class)
    public static class MessageTransactionPhaseCommitConfiguration {

        @Bean
        @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
        @ConditionalOnMissingBean
        public MessageTransactionalInterceptor messageTransactionalInterceptor(
            MessageTransactionProcessorRegistry messageTransactionProcessorRegistry,
            /* 防止过早初始化导致BeanPostProcessor失效 */ @Lazy MQClient mqClient,
            @Autowired(required = false) List<MessageTransactionEnvironmentChecker> checkers) {
            MessageTransactionalInterceptor interceptor =
                new MessageTransactionalInterceptor(messageTransactionProcessorRegistry, mqClient);
            if (checkers != null) {
                interceptor.setMessageTransactionEnvironmentCheckers(checkers);
            }
            return interceptor;
        }

        @Bean
        @ConditionalOnMissingBean
        public TransactionMessageInterceptor
            transactionMessageInterceptor(MessageTransactionProcessorRegistry messageTransactionProcessorRegistry) {
            return new TransactionMessageInterceptor(messageTransactionProcessorRegistry);
        }

        // TODO
        @Deprecated
        @Bean
        @ConditionalOnMissingBean
        public MessageTransactionTemplate messageTransactionTemplate(
            MessageTransactionProcessorRegistry messageTransactionProcessorRegistry, MQClient mqClient,
            @Autowired(required = false) List<MessageTransactionEnvironmentChecker> checkers) {
            MessageTransactionTemplate template =
                new MessageTransactionTemplate(mqClient, messageTransactionProcessorRegistry);
            template.setMessageTransactionEnvironmentCheckers(checkers);
            return template;
        }
    }
}
