
package io.github.hyfsy.frame.core.route.shadow.database.config;

import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import io.github.hyfsy.frame.core.route.shadow.database.mongodb.MongodbDataSourceShadowConfiguration;
import io.github.hyfsy.frame.core.route.shadow.database.proxy.DataSourceProxyManager;
import io.github.hyfsy.frame.core.route.shadow.database.proxy.DataSourceProxyPostProcessor;
import io.github.hyfsy.frame.core.route.shadow.database.proxy.druid.DruidDataSourceProxyFactory;
import io.github.hyfsy.frame.core.route.shadow.database.proxy.hikari.HikariDataSourceProxyFactory;
import io.github.hyfsy.frame.core.route.shadow.database.proxy.mybatisplus.MyBatisPlusDataSourceProxyFactory;
import io.github.hyfsy.frame.core.route.shadow.database.proxy.shardingsphere.ShardingShpereDataSourceProxyFactory;
import io.github.hyfsy.frame.core.route.shadow.database.proxy.spring.SpringDataSourceProxyFactory;
import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfigsProxy;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Role;

@Configuration
@Import(MongodbDataSourceShadowConfiguration.class)
public class DataSourceShadowConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ShadowDataSourceConfigsProxy shadowDataSourceConfigProxy(@SpringApplicationName String appName,
                                                                    GovernanceConfigRepository governanceConfigRepository) {
        return new ShadowDataSourceConfigsProxy(appName, governanceConfigRepository);
    }

    @Configuration
    @ConditionalOnClass(name = "com.alibaba.druid.pool.DruidDataSource")
    public static class DruidDataSourceShadowConfiguration {
        @Bean
        @ConditionalOnMissingBean
        public DruidDataSourceProxyFactory druidDataSourceProxyFactory() {
            return new DruidDataSourceProxyFactory();
        }
    }

    @Configuration
    @ConditionalOnClass(name = "com.zaxxer.hikari.HikariDataSource")
    public static class HikariDataSourceShadowConfiguration {
        @Bean
        @ConditionalOnMissingBean
        public HikariDataSourceProxyFactory hikariDataSourceProxyFactory() {
            return new HikariDataSourceProxyFactory();
        }
    }

    @Configuration
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    public static class DataSourceProxyConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public DataSourceProxyPostProcessor dataSourceProxyPostProcessor() {
            return new DataSourceProxyPostProcessor();
        }

        @Bean
        @ConditionalOnMissingBean
        public DataSourceProxyManager dataSourceProxyManager() {
            return new DataSourceProxyManager();
        }

        @Configuration
        @ConditionalOnClass(name = "com.baomidou.dynamic.datasource.ds.AbstractRoutingDataSource")
        public static class MyBatisPlusDataSourceProxyConfiguration {
            @Bean
            @ConditionalOnMissingBean
            public MyBatisPlusDataSourceProxyFactory myBatisPlusDataSourceProxyFactory() {
                return new MyBatisPlusDataSourceProxyFactory();
            }
        }

        @Configuration
        @ConditionalOnClass(name = "org.apache.shardingsphere.driver.jdbc.core.datasource.ShardingSphereDataSource")
        public static class ShardingShpereDataSourceProxyConfiguration {
            @Bean
            @ConditionalOnMissingBean
            public ShardingShpereDataSourceProxyFactory shardingShpereDataSourceProxyFactory() {
                return new ShardingShpereDataSourceProxyFactory();
            }
        }

        @Configuration
        @ConditionalOnClass(name = "org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource")
        public static class SpringDataSourceProxyConfiguration {
            @Bean
            @ConditionalOnMissingBean
            public SpringDataSourceProxyFactory springDataSourceProxyFactory() {
                return new SpringDataSourceProxyFactory();
            }
        }
    }
}
