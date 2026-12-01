package io.github.hyfsy.frame.examples.service3.hot;

import java.lang.reflect.Method;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.cglib.core.DebuggingClassWriter;
import org.springframework.cglib.proxy.Enhancer;
import org.springframework.cglib.proxy.MethodInterceptor;
import org.springframework.cglib.proxy.MethodProxy;
import org.springframework.context.annotation.Configuration;

import io.github.hyfsy.frame.core.route.RouteAutoConfiguration;

public class CGLibTests {

    public static void main(String[] args) throws Exception {
        enhanceTest();
    }

    private static void enhanceTest() throws Exception {
        System.setProperty(DebuggingClassWriter.DEBUG_LOCATION_PROPERTY,
                "C:\\Users\\user\\Desktop\\test\\project\\frame-parent\\frame-examples\\frame-service3\\cglib");
        // System.setProperty(DebuggingClassWriter.DEBUG_LOCATION_PROPERTY, ".cglib");

        Object o2 = Enhancer.create(RouteAutoConfiguration.class, new Class[]{List.class}, new MethodInterceptor() {
            @Override
            public Object intercept(Object o, Method method, Object[] objects, MethodProxy methodProxy) throws Throwable {
                return methodProxy.invokeSuper(o, objects);
            }
        });
        System.out.println(o2);
        System.out.println(o2.getClass().isAnnotationPresent(PostConstruct.class));
        System.out.println(o2.getClass().isAnnotationPresent(Configuration.class));
        System.out.println();
        // Object o = Enhancer.create(CGLibTests.class, new Class[] {List.class}, new CallbackFilter() {
        //     @Override
        //     public int accept(Method method) {
        //         return 0;
        //     }
        // }, new Callback[] {new MethodInterceptor() {
        //     @Override
        //     public Object intercept(Object o, Method method, Object[] objects, MethodProxy methodProxy)
        //             throws Throwable {
        //         Object value = methodProxy.invokeSuper(o, objects);
        //         return value;
        //     }
        // }});
        //
        // Enhancer enhancer = new Enhancer();
        // enhancer.setSuperclass(AbstractList.class);
        // enhancer.setCallback(new MethodInterceptor() {
        //     @Override
        //     public Object intercept(Object o, Method method, Object[] objects, MethodProxy methodProxy)
        //             throws Throwable {
        //         return null;
        //     }
        // });
        // Object o1 = enhancer.create();
        //
        // System.out.println(o);
        // System.out.println(o1);

        System.out.println();
    }
}
