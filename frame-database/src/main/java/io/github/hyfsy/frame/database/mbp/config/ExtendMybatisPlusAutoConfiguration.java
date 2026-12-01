
package io.github.hyfsy.frame.database.mbp.config;

import java.util.List;

import io.github.hyfsy.frame.database.mbp.compatible.copy.handler.MultiDataPermissionHandler;
import io.github.hyfsy.frame.database.mbp.compatible.copy.handler.TenantLineHandler;
import io.github.hyfsy.frame.database.mbp.compatible.copy.inner.DataPermissionInterceptor;
import io.github.hyfsy.frame.database.mbp.compatible.copy.inner.MybatisPlusInterceptor;
import io.github.hyfsy.frame.database.mbp.compatible.copy.inner.TenantLineInnerInterceptor;
import io.github.hyfsy.frame.database.mbp.compatible.copy.parser.JsqlParserGlobal;
import io.github.hyfsy.frame.database.mbp.compatible.copy.parser.cache.LRUJsqlParseCache;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.baomidou.mybatisplus.autoconfigure.ConfigurationCustomizer;
import com.baomidou.mybatisplus.core.injector.ISqlInjector;
import com.baomidou.mybatisplus.extension.injector.LogicSqlInjector;
import com.baomidou.mybatisplus.extension.plugins.OptimisticLockerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.PaginationInterceptor;
import io.github.hyfsy.frame.database.mbp.DbContextProvider;
import io.github.hyfsy.frame.database.mbp.DbContextProviderAdapter;
import io.github.hyfsy.frame.database.mbp.SqlInjectMethodProvider;

@Configuration
@ConditionalOnClass({SqlSessionFactory.class, SqlSessionFactoryBean.class, ConfigurationCustomizer.class})
@EnableConfigurationProperties(ExtendMybatisPlusProperties.class)
public class ExtendMybatisPlusAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public DbContextProvider mbpContextProvider() {
        return new DbContextProviderAdapter();
    }

    @Bean
    @ConditionalOnMissingBean
    public DefaultMetaObjectHandler defaultMetaObjectHandler(DbContextProvider dbContextProvider) {
        return new DefaultMetaObjectHandler(dbContextProvider); // 默认通用字段填充
    }

    @Bean
    @ConditionalOnMissingBean
    public TypeHandlerMybatisConfigurationCustomizer typeHandlerMybatisConfigurationCustomizer() {
        return new TypeHandlerMybatisConfigurationCustomizer(); // 数据库与实体映射类型处理
    }

    @Bean
    public LogicSqlInjector logicSqlInjector() {
        return new LogicSqlInjector(); // 逻辑删除，高版本默认包含
    }

    @Bean
    @Primary
    public FriendlySqlInjector friendlySqlInjector(@Autowired(required = false) ISqlInjector injector,
        @Autowired(required = false) List<SqlInjectMethodProvider> sqlInjectMethodProviders) { // 扩展注入
        return new FriendlySqlInjector(injector, sqlInjectMethodProviders);
    }

    @Bean
    @ConditionalOnMissingBean
    public PaginationInterceptor paginationInterceptor() {
        return new PaginationInterceptor(); // 分页
    }

    @Bean
    @ConditionalOnMissingBean
    public OptimisticLockerInterceptor optimisticLockerInterceptor() {
        return new OptimisticLockerInterceptor(); // 乐观锁
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(value = "mybatis-plus.plugins.tenant.enabled", havingValue = "true")
    public TenantLineHandler tenantLineHandler(DbContextProvider dbContextProvider,
                                               @Value("${mybatis-plus.plugins.tenant.ignore-tables:}") List<String> ignoreTables) {
        return new DefaultTenantLineHandler(dbContextProvider, ignoreTables); // 多租户
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(value = "mybatis-plus.plugins.data-permission.enabled", havingValue = "true")
    public MultiDataPermissionHandler multiDataPermissionHandler(DbContextProvider dbContextProvider,
                                                                 @Value("${mybatis-plus.plugins.data-permission.support-tables:}") List<String> supportTables) {
        return new DefaultMultiDataPermissionHandler(dbContextProvider, supportTables); // 数据权限
    }

    /**
     * 内部拦截器配置
     */
    @Bean
    @ConditionalOnMissingBean
    public MybatisPlusInterceptor mybatisPlusInterceptor(
        @Autowired(required = false) TenantLineHandler tenantLineHandler,
        @Autowired(required = false) MultiDataPermissionHandler multiDataPermissionHandler) {
        MybatisPlusInterceptor mybatisPlusInterceptor = new MybatisPlusInterceptor();
        if (tenantLineHandler != null) {
            mybatisPlusInterceptor.addInnerInterceptor(new TenantLineInnerInterceptor(tenantLineHandler));
        }
        if (multiDataPermissionHandler != null) {
            mybatisPlusInterceptor.addInnerInterceptor(new DataPermissionInterceptor(multiDataPermissionHandler));
        }

        // sql解析缓存，设了没用，高版本才有用
        JsqlParserGlobal.setJsqlParseCache(new LRUJsqlParseCache(1024));

        return mybatisPlusInterceptor;
    }
}
