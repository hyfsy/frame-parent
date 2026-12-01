
package io.github.hyfsy.frame.message.transaction.phasecommit;

import io.github.hyfsy.frame.message.transaction.phasecommit.checker.InSeataTransactionChecker;
import io.github.hyfsy.frame.message.transaction.phasecommit.checker.InSpringTransactionChecker;
import io.github.hyfsy.frame.message.transaction.phasecommit.checker.MessageTransactionLoopNestedChecker;
import io.seata.core.model.TransactionManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class MessageTransactionEnvironmentCheckerConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MessageTransactionLoopNestedChecker messageTransactionLoopNestedChecker() {
        return new MessageTransactionLoopNestedChecker();
    }

    @Configuration
    @ConditionalOnClass(TransactionManager.class)
    public static class SeataTransactionCheckerConfiguration {
        @Bean
        @ConditionalOnMissingBean
        public InSeataTransactionChecker inSeataTransactionChecker() {
            return new InSeataTransactionChecker();
        }
    }

    @Configuration
    @ConditionalOnClass(PlatformTransactionManager.class)
    public static class SpringTransactionCheckerConfiguration {
        @Bean
        @ConditionalOnMissingBean
        public InSpringTransactionChecker inSpringTransactionChecker() {
            return new InSpringTransactionChecker();
        }
    }
}
