package io.github.hyfsy.frame.core.route.shadow.database.proxy;

import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceProxy;
import com.zaxxer.hikari.HikariDataSource;
import org.aopalliance.aop.Advice;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.aop.IntroductionInterceptor;
import org.springframework.aop.framework.Advised;
import org.springframework.aop.support.DefaultIntroductionAdvisor;
import org.springframework.beans.factory.DisposableBean;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class AopDataSourceProxyFactory implements DisposableBean {

    private final Map<DataSource, DataSourceProxy> dataSourceProxyMap = new ConcurrentHashMap<>();

    public void proxy(DataSource dataSource, Function<DataSource, DataSourceProxy> proxyDataSourceCreator) {
        if (!(dataSource instanceof Advised)) {
            return;
        }

        Advised advised = (Advised) dataSource;
        Advice advice = new DataSourceProxyIntroductionInterceptor(proxyDataSourceCreator);
        DefaultIntroductionAdvisor advisor = new DefaultIntroductionAdvisor(advice);
        advisor.addInterface(DataSourceProxy.class);
        advised.addAdvisor(advisor);
    }

    @Override
    public void destroy() throws Exception {
        dataSourceProxyMap.forEach((key, value) -> {
            if (value instanceof AutoCloseable) {
                try {
                    ((AutoCloseable) value).close();
                } catch (Exception e) {
                }
            }
        });
    }

    private class DataSourceProxyIntroductionInterceptor implements IntroductionInterceptor {

        private final ThreadLocal<Boolean> proxyInvoked = ThreadLocal.withInitial(() -> false);

        private final Function<DataSource, DataSourceProxy> proxyDataSourceCreator;

        public DataSourceProxyIntroductionInterceptor(Function<DataSource, DataSourceProxy> proxyDataSourceCreator) {
            this.proxyDataSourceCreator = proxyDataSourceCreator;
        }

        @Override
        public boolean implementsInterface(Class<?> intf) {
            return DataSourceProxy.class.isAssignableFrom(intf);
        }

        @Override
        public Object invoke(MethodInvocation invocation) throws Throwable {

            // 防止递归
            Boolean invoked = proxyInvoked.get();
            if (invoked) {
                return invocation.proceed();
            }

            proxyInvoked.set(true);

            DataSource aThis = (DataSource) invocation.getThis();
            DataSourceProxy proxy;
            if (!aThis.isWrapperFor(ShadowDataSourceProxy.class)) {
                dataSourceProxyMap.computeIfAbsent((DataSource) invocation.getThis(), d -> proxyDataSourceCreator.apply(d));
                proxy = dataSourceProxyMap.get((DataSource) invocation.getThis());
            }
            else {
                proxy = (ShadowDataSourceProxy<HikariDataSource>) aThis;
            }

            // TODO 注意有些代理的功能可能失效，这个拦截器需要放最后
            String name = invocation.getMethod().getName();
            try {
                switch (name) {
                    case "getTargetDataSource":
                        return proxy.getTargetDataSource();
                    case "unwrap":
                        return proxy.unwrap((Class<?>) invocation.getArguments()[0]);
                    case "isWrapperFor":
                        return proxy.isWrapperFor((Class<?>) invocation.getArguments()[0]);
                    case "getLogWriter":
                        return proxy.getLogWriter();
                    case "setLogWriter":
                        proxy.setLogWriter((PrintWriter) invocation.getArguments()[0]);
                        return null;
                    case "setLoginTimeout":
                        proxy.setLoginTimeout((int) invocation.getArguments()[0]);
                        return null;
                    case "getLoginTimeout":
                        return proxy.getLoginTimeout();
                    case "getParentLogger":
                        return proxy.getParentLogger();
                    case "getConnection":
                        if (invocation.getMethod().getParameterCount() == 0) {
                            return proxy.getConnection();
                        }
                        else if (invocation.getMethod().getParameterCount() == 2) {
                            return proxy.getConnection(invocation.getArguments()[0].toString(), invocation.getArguments()[1].toString());
                        }
                        break;
                    default:
                        // origin invoke
                        break;
                }
                proxyInvoked.set(false);
                return invocation.proceed();
            } finally {
                proxyInvoked.set(false);
            }
        }
    }
}
