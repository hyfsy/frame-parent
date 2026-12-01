
package io.github.hyfsy.frame.core.route.governance.removal;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class RemovalGovernanceConfiguration {

    @Order(-1000) // 较高优先级
    @Bean
    @ConditionalOnMissingBean
    public RemovalServerPredicate removalServerPredicate() {
        return new RemovalServerPredicate();
    }
}
