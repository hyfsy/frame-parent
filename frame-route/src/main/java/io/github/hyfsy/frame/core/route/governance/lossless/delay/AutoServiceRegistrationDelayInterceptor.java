
package io.github.hyfsy.frame.core.route.governance.lossless.delay;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.beans.factory.BeanFactory;

public class AutoServiceRegistrationDelayInterceptor implements MethodInterceptor {

    private BeanFactory beanFactory;
    private volatile LosslessAsyncDelayService losslessAsyncDelayService;

    public AutoServiceRegistrationDelayInterceptor(BeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {

        String name = invocation.getMethod().getName();
        // 正常启动
        if ("onApplicationEvent".equals(name)) {
            // 延迟注册
            detectLosslessAsyncDelayService().delayRegister(invocation::proceed);
            return null;
        }
        // 手动启动
        else if ("start".equals(name)) {
            // 延迟注册
            detectLosslessAsyncDelayService().delayRegister(invocation::proceed);
            return null;
        }
        // // 功能放其他地方了
        // // 正常停止，服务器不可用
        // else if ("destroy".equals(name)) {
        // // do nothing
        // }
        // // 手动停止，服务器可用
        // else if ("stop".equals(name)) {
        // // 不立即停止
        // LosslessState.markTerminating();
        // }

        return invocation.proceed();
    }

    private LosslessAsyncDelayService detectLosslessAsyncDelayService() {
        if (losslessAsyncDelayService == null) {
            losslessAsyncDelayService = beanFactory.getBean(LosslessAsyncDelayService.class);
        }
        return losslessAsyncDelayService;
    }
}
