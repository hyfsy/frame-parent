
package io.github.hyfsy.frame.init;

import io.github.hyfsy.frame.init.async.BaseBeanInitTask;
import io.github.hyfsy.frame.init.async.BeanInitTypeEnum;
import io.github.hyfsy.frame.init.async.InitTaskManager;
import io.github.hyfsy.frame.init.async.judge.AsyncJudge;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.context.annotation.CommonAnnotationBeanPostProcessor;

public class AsyncInitAnnotationBeanPostProcessor extends CommonAnnotationBeanPostProcessor {

    private final RhinoBootTurboProperties properties;
    private final InitTaskManager initTaskManager;
    private final AsyncJudge judge;

    public AsyncInitAnnotationBeanPostProcessor(RhinoBootTurboProperties properties, InitTaskManager initTaskManager,
        AsyncJudge judge) {
        this.properties = properties;
        this.initTaskManager = initTaskManager;
        this.judge = judge;
    }

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        BaseBeanInitTask task =
            new BaseBeanInitTask(beanName, canAsyncInit(beanName, bean), BeanInitTypeEnum.POST_CONSTRUCT_METHOD) {

                @Override
                public void doInit() throws Throwable {
                    AsyncInitAnnotationBeanPostProcessor.super.postProcessBeforeInitialization(bean, beanName);
                }
            };
        initTaskManager.init(task);
        return bean;
    }

    /**
     * {@link AsyncInitBeanFactory#canAsyncInit(String, Object, RootBeanDefinition)}
     */
    private boolean canAsyncInit(String beanName, Object bean) {

        // 有一些bean可能不能安全地进行异步初始化，但自动挡无法自动识别。举个例子：beanA依赖beanB，但是beanA是通过手动set的方式
        // 引用了beanB（而不是通过@Autowired、构造器注入等正常方式），在异步初始化beanA时不会等待beanB完成，导致运行异常
        // 针对以上各种情况，可以进行手动配置。

        // List<String> exclude = properties.getExclude();
        // if (exclude.contains(beanName)) {
        // return false;
        // }
        //
        // List<String> include = properties.getInclude();
        // if (include.contains(beanName)) {
        // return true;
        // }
        //
        // // default judge
        //
        // boolean innerBean = bean.getClass().getName().startsWith("org.springframework");
        // if (innerBean) {
        // return false;
        // }
        //
        // // 生命周期回调Bean
        // List<Class<?>> classes = Arrays.asList(ApplicationContextInitializer.class, //
        // BeanFactoryPostProcessor.class, //
        // BeanPostProcessor.class //
        // );
        // for (Class<?> clazz : classes) {
        // if (clazz.isAssignableFrom(bean.getClass())) {
        // return false;
        // }
        // }
        //
        // return properties.isAutoMode();

        return this.judge.judge(beanName, bean);
    }

    public InitTaskManager getInitTaskManager() {
        return initTaskManager;
    }

    public RhinoBootTurboProperties getProperties() {
        return properties;
    }
}
