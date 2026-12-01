
package io.github.hyfsy.frame.core.route.governance.lossless.delay;

import org.aopalliance.aop.Advice;
import org.springframework.aop.ClassFilter;
import org.springframework.aop.MethodMatcher;
import org.springframework.aop.Pointcut;
import org.springframework.aop.support.AbstractPointcutAdvisor;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.cloud.client.serviceregistry.AbstractAutoServiceRegistration;

public class AutoServiceRegistrationDelayAdvisor extends AbstractPointcutAdvisor implements BeanFactoryAware {

    private AutoServiceRegistrationDelayInterceptor interceptor;
    private Pointcut pointcut;

    private Pointcut createPointcut() {
        return new Pointcut() {

            @Override
            public ClassFilter getClassFilter() {
                return new ClassFilter() {
                    @Override
                    public boolean matches(Class<?> clazz) {
                        return AbstractAutoServiceRegistration.class.isAssignableFrom(clazz);
                    }
                };
            }

            @Override
            public MethodMatcher getMethodMatcher() {
                return MethodMatcher.TRUE;
            }
        };
    }

    @Override
    public Pointcut getPointcut() {
        return pointcut;
    }

    @Override
    public Advice getAdvice() {
        return interceptor;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.interceptor = new AutoServiceRegistrationDelayInterceptor(beanFactory);
        this.pointcut = createPointcut();
    }
}
