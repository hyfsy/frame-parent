
package io.github.hyfsy.frame.init;

import io.github.hyfsy.frame.init.async.BaseBeanInitTask;
import io.github.hyfsy.frame.init.async.BeanInitTypeEnum;
import io.github.hyfsy.frame.init.async.InitTaskManager;
import io.github.hyfsy.frame.init.async.judge.AsyncJudge;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.support.RootBeanDefinition;

import java.util.LinkedList;

public class AsyncInitBeanFactory extends DefaultListableBeanFactory {

    private final RhinoBootTurboProperties properties;
    private final InitTaskManager initTaskManager;
    private final AsyncJudge judge;
    // main 和 async 线程执行完毕会自动销毁释放
    private final ThreadLocal<LinkedList<String>> stackLocal = ThreadLocal.withInitial(LinkedList::new);

    public static boolean checkAsyncInit = false;

    public AsyncInitBeanFactory(ConfigurableListableBeanFactory parentBeanFactory, RhinoBootTurboProperties properties,
        InitTaskManager initTaskManager, AsyncJudge judge) {
        super(parentBeanFactory);
        this.properties = properties;
        this.initTaskManager = initTaskManager;
        this.judge = judge;
    }

    @Override
    protected <T> T doGetBean(String name, Class<T> requiredType, Object[] args, boolean typeCheckOnly)
        throws BeansException {
        if (initTaskManager.isStarted()) {
            return super.doGetBean(name, requiredType, args, typeCheckOnly);
        }

        LinkedList<String> stack = stackLocal.get();
        // TODO
        // if (stack == null) {
        // return super.doGetBean(name, requiredType, args, typeCheckOnly);
        // }

        String peek = stack.peek();
        stack.push(name);
        T bean = super.doGetBean(name, requiredType, args, typeCheckOnly);
        if (peek != null) {
            // 栈不为空，表示栈顶的bean依赖当前bean，等待当前bean初始化完成
            initTaskManager.waitInitDone(name);
        }
        stack.pop();
        return bean;
    }

    @Override
    protected void invokeInitMethods(String beanName, Object bean, RootBeanDefinition mbd) throws Throwable {
        // 构建bean初始化任务，提交给taskManager执行
        BaseBeanInitTask task =
            new BaseBeanInitTask(beanName, canAsyncInit(beanName, bean, mbd), BeanInitTypeEnum.INIT_METHOD) {

                @Override
                public void doInit() throws Throwable {
                    AsyncInitBeanFactory.super.invokeInitMethods(beanName, bean, mbd);
                }
            };
        initTaskManager.init(task);
    }

    /**
     * 额外多了日志 {@link AsyncInitAnnotationBeanPostProcessor#canAsyncInit(String, Object)}
     */
    private boolean canAsyncInit(String beanName, Object bean, RootBeanDefinition mbd) {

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
        // if (checkAsyncInit) {
        // System.out.println("异步初始化bean: " + beanName);
        // }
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

        // boolean autoMode = properties.isAutoMode();
        //
        // if (autoMode && checkAsyncInit) {
        // System.out.println("异步初始化bean: " + beanName);
        // }
        //
        // return autoMode;

        boolean judge = this.judge.judge(beanName, bean);
        if (checkAsyncInit) {
            System.out.println("异步初始化bean: " + beanName);
        }

        return judge;
    }

    @Override
    public void setParentBeanFactory(BeanFactory parentBeanFactory) {

        BeanFactory defaultBeanFactory = getParentBeanFactory();
        if (defaultBeanFactory == null) {
            super.setParentBeanFactory(parentBeanFactory);
            return;
        }

        // bootstrap
        // |
        // async-bootstrap
        // | <--
        // application
        // |
        // async-application

        if (defaultBeanFactory instanceof ConfigurableListableBeanFactory) {
            ((ConfigurableListableBeanFactory)defaultBeanFactory).setParentBeanFactory(parentBeanFactory);
        } else {
            // TODO merge two factory
        }
    }
}
