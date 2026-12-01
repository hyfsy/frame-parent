
package io.github.hyfsy.frame.database.mbp.config;

import com.baomidou.mybatisplus.core.injector.*;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import io.github.hyfsy.frame.database.mbp.SqlInjectMethodProvider;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.session.Configuration;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 允许自由添加mapper方法
 */
public class FriendlySqlInjector implements ISqlInjector {

    private final ISqlInjector delegate;
    private final List<SqlInjectMethodProvider> sqlInjectMethodProviders;

    public FriendlySqlInjector(ISqlInjector delegate, List<SqlInjectMethodProvider> sqlInjectMethodProviders) {
        this.delegate = delegate != null ? delegate : new DefaultSqlInjector();
        this.sqlInjectMethodProviders = sqlInjectMethodProviders;
    }

    @Override
    public void inspectInject(MapperBuilderAssistant builderAssistant, Class<?> mapperClass) {
        delegate.inspectInject(builderAssistant, mapperClass);

        // remove cache logic and validate

        List<AbstractMethod> methodList = this.getMethodList();
        if (CollectionUtils.isNotEmpty(methodList)) {
            // 循环注入自定义方法
            methodList.forEach(m -> m.inject(builderAssistant, mapperClass));
        }
    }

    private List<AbstractMethod> getMethodList() {
        if (CollectionUtils.isEmpty(sqlInjectMethodProviders)) {
            return Collections.emptyList();
        }
        return sqlInjectMethodProviders.stream().map(SqlInjectMethodProvider::getMethodList).flatMap(Collection::stream)
            .collect(Collectors.toList());
    }

    @Override
    public void injectSqlRunner(Configuration configuration) {
        delegate.injectSqlRunner(configuration);
    }
}
