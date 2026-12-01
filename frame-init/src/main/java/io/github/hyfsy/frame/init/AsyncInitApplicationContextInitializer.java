
package io.github.hyfsy.frame.init;

import io.github.hyfsy.frame.init.async.InitTaskManager;
import io.github.hyfsy.frame.init.async.judge.AsyncJudge;
import io.github.hyfsy.frame.init.async.judge.AsyncPredicate;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.core.io.support.SpringFactoriesLoader;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.List;

/**
 * 1、启动统计 2、wait-time 累加
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AsyncInitApplicationContextInitializer
    implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private final RhinoBootTurboProperties properties = new RhinoBootTurboProperties();

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        ConfigurableEnvironment environment = context.getEnvironment();
        Binder.get(environment).bind(RhinoBootTurboProperties.PREFIX, Bindable.ofInstance(properties));

        if (isDisabled(environment)) {
            return;
        }

        if (context instanceof GenericApplicationContext) {
            attach((GenericApplicationContext)context);
        }
    }

    private boolean isDisabled(Environment environment) {
        if (!properties.isEnabled()) {
            return true;
        }
        boolean envEnabled =
            environment.acceptsProfiles(Profiles.of(properties.getActiveProfiles().toArray(new String[0])));
        return !envEnabled;
    }

    private void attach(GenericApplicationContext context) {

        InitTaskManager initTaskManager = new InitTaskManager(properties, context);

        AsyncJudge judge = createAsyncJudge(context);

        // 替换BeanFactory
        AsyncInitBeanFactory beanFactory =
            new AsyncInitBeanFactory(context.getBeanFactory(), properties, initTaskManager, judge);
        replaceBeanFactory(context, beanFactory);

        // 注入用于处理@PostConstruct注解初始化的BeanPostProcessor
        AsyncInitAnnotationBeanPostProcessor annotationBeanPostProcessor =
            new AsyncInitAnnotationBeanPostProcessor(properties, initTaskManager, judge);
        annotationBeanPostProcessor.setBeanFactory(beanFactory);
        beanFactory.registerSingleton(AsyncInitBeanFactoryPostProcessor.NAME,
            new AsyncInitBeanFactoryPostProcessor(annotationBeanPostProcessor));

        context.addApplicationListener(initTaskManager);

        beanFactory.registerSingleton(RhinoBootTurboProperties.class.getName(), properties);
    }

    private void replaceBeanFactory(GenericApplicationContext context, AsyncInitBeanFactory beanFactory) {
        Field field = ReflectionUtils.findField(context.getClass(), "beanFactory");
        if (field != null) {
            field.setAccessible(true);
            ReflectionUtils.setField(field, context, beanFactory);
        }
    }

    private AsyncJudge createAsyncJudge(GenericApplicationContext context) {
        AsyncJudge asyncJudge = AsyncJudge.create() //
            // default
            .with((n, b) -> properties.getExclude().contains(n), false) //
            .with((n, b) -> properties.getInclude().contains(n), true) //
            .with((n, b) -> b.getClass().getName().startsWith("org.springframework"), false) //
            .with((n, b) -> ApplicationContextInitializer.class.isAssignableFrom(b.getClass()), false) //
            .with((n, b) -> BeanFactoryPostProcessor.class.isAssignableFrom(b.getClass()), false) //
            .with((n, b) -> BeanPostProcessor.class.isAssignableFrom(b.getClass()), false) //
            .defaultValue(properties.isAutoMode());

        List<AsyncPredicate> asyncPredicates =
            SpringFactoriesLoader.loadFactories(AsyncPredicate.class, context.getClassLoader());

        for (AsyncPredicate asyncPredicate : asyncPredicates) {
            asyncJudge.with(asyncPredicate, asyncPredicate.matchValue());
        }

        return asyncJudge;
    }
}
