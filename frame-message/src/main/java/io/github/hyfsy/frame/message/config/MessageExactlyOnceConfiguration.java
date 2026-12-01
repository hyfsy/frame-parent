
package io.github.hyfsy.frame.message.config;

import javax.sql.DataSource;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.message.exactlyonce.DefaultDbMessageExactlyOnceService;
import io.github.hyfsy.frame.message.exactlyonce.MessageExactlyOnceProperties;
import io.github.hyfsy.frame.message.exactlyonce.MessageExactlyOnceService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".message.exactly-once.enabled", matchIfMissing = true)
@EnableConfigurationProperties(MessageExactlyOnceProperties.class)
public class MessageExactlyOnceConfiguration {

    @ConditionalOnClass(JdbcTemplate.class)
    public static class DbMessageExactlyOnceConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public MessageExactlyOnceService messageExactlyOnceService(JdbcTemplate jt, DataSource dataSource) {
            // DbType dbType = JdbcUtils.getDbTypeByDataSource(dataSource);
            // switch (dbType) {
            //     case mysql:
            //     case oracle:
            //     case sqlserver:
            //     case gaussdb:
            //         return new DefaultDbMessageExactlyOnceService(jt);
            //     default:
            //         throw new UnsupportedOperationException("Not support database type: " + dbType);
            // }
            // 简单sql几乎兼容所有数据库，有特殊场景再放开switch
            return new DefaultDbMessageExactlyOnceService(jt);
        }
    }
}
