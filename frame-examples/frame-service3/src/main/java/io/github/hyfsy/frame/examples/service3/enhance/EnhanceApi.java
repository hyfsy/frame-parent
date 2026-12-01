
package io.github.hyfsy.frame.examples.service3.enhance;

import io.github.hyfsy.frame.common.enhance.*;
import io.github.hyfsy.frame.core.enhance.dynamic.AbstractDynamicEnhancer;
import io.github.hyfsy.frame.core.enhance.dynamic.Introduction;
import io.github.hyfsy.frame.core.enhance.dynamic.JdkEnhancer;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.annotation.Resource;

// @RestController
@RequestMapping("/send/enhance")
public class EnhanceApi {

    // @Configuration
    public static class EnhanceConfiguration {

        @Bean
        public Enhance TestConstructorEnhance() {
            return new Enhance()
                    .addEnhanceClass(new EnhanceClass(TestConstructor.class).addEnhanceMethod("test", new EnhanceBehavior() {
                        @Override
                        public Object invoke(Invocation invocation) throws Throwable {
                            System.out.println(invocation.getTarget());
                            return invocation.invoke();
                        }
                    }).addEnhanceMethod("testP", new EnhanceBehavior() {
                        @Override
                        public Object invoke(Invocation invocation) throws Throwable {
                            System.out.println(invocation.getTarget());
                            return invocation.invoke();
                        }
                    }))
                    .addEnhanceClass(new EnhanceClass(TestConstructorImpl.class).addEnhanceMethod(EnhanceMethod.CONSTRUCTOR, new EnhanceBehavior() {
                @Override
                public Object invoke(Invocation invocation) throws Throwable {
                    Object testConstructor = invocation.invoke();
                    return new TestConstructorImpl2((TestConstructor) testConstructor);
                }
            }));
        }
    }

    public static interface TestConstructorP {
        void testP();
    }

    public static interface TestConstructor extends TestConstructorP {
        void test();
    }

    @Service
    public static class TestConstructorImpl implements TestConstructor {
        @Override
        public void test() {
            System.out.println("test");
        }

        @Override
        public void testP() {
            System.out.println("testP");
        }
    }

    @Component
    public static class TestConstructorTest implements InitializingBean {

        @Resource
        private Enhancer enhancer;

        @Resource
        private TestConstructor testConstructor;

        @Override
        public void afterPropertiesSet() throws Exception {
            testConstructor.test();
            testConstructor.testP();
            System.out.println();
        }
    }

    public static class TestConstructorImpl2 implements TestConstructor {
        private final TestConstructor testConstructor;
        public TestConstructorImpl2(TestConstructor testConstructor) {
            this.testConstructor = testConstructor;
        }
        @Override
        public void test() {
            System.out.println("TestConstructorImpl2 test");
            testConstructor.test();
        }

        @Override
        public void testP() {
            System.out.println("TestConstructorImpl2 testP");
            testConstructor.testP();
        }
    }

    public static void main(String[] args) throws Exception {
        new EnhanceApi().enhance();
    }

    @GetMapping("/")
    public void enhance() throws Exception {
        AbstractDynamicEnhancer enhancer = JdkEnhancer.getInstance();
        // AbstractDynamicEnhancer enhancer = CglibEnhancer.getInstance();
        enhancer.enhance(new Enhance()
            .addEnhanceClass(new EnhanceClass(EnhanceService.class).addEnhanceMethod("invoke1", new EnhanceBehavior() {
                @Override
                public Object invoke(Invocation invocation) throws Throwable {
                    System.out.println("---invoke1 before");
                    return invocation.invoke();
                }
            }).addEnhanceMethod("invoke2", new EnhanceBehavior() {
                @Override
                public Object invoke(Invocation invocation) throws Throwable {
                    System.out.println("---invoke2 before");
                    return invocation.invoke();
                }
            })).addEnhanceClass(
                new EnhanceClass(EnhanceServicePI.class).addEnhanceMethod("invokePI", new EnhanceBehavior() {
                    @Override
                    public Object invoke(Invocation invocation) throws Throwable {
                        System.out.println("---invokePI before");
                        return invocation.invoke();
                    }
                }))
            .addEnhanceClass(new EnhanceClass(EnhanceServiceI.class).addEnhanceMethod("invoke0", new EnhanceBehavior() {
                @Override
                public Object invoke(Invocation invocation) throws Throwable {
                    // return invocation.invoke();
                    System.out.println("---invoke0 before");
                    System.out.println("invoke0");
                    return null;
                }
            })));

        EnhanceService enhanceService = new EnhanceServiceImpl();

        EnhanceServiceI enhanceServiceI = new EnhanceServiceI() {
            @Override
            public void invoke0() {
                System.out.println("invoke0");
            }
        };

        EnhanceService proxyEnhanceService = JdkEnhancer.enhance(enhanceService, Introduction.createByDelegate(EnhanceServiceI.class, enhanceServiceI));
        // EnhanceService proxyEnhanceService = CglibEnhancer.enhance(enhanceService, Introduction.createByDelegate(EnhanceServiceI.class, enhanceServiceI));

        proxyEnhanceService.invoke1();
        proxyEnhanceService.invoke2(1);
        proxyEnhanceService.invoke2(1, "sss");

        ((EnhanceServiceI) proxyEnhanceService).invoke0();
        ((EnhanceServicePI) proxyEnhanceService).invokePI();

    }

    public static interface EnhanceServiceI {
        public void invoke0();
    }

    public static interface EnhanceServicePI {
        public void invokePI();
    }

    public static class EnhanceServiceP implements EnhanceServicePI {
        @Override
        public void invokePI() {
            System.out.println("invokePI");
        }
    }

    public static interface EnhanceService {
        public void invoke1();

        public void invoke2(Integer id);

        public void invoke2(Integer id, String name);
    }

    public static class EnhanceServiceImpl extends EnhanceServiceP implements EnhanceService {

        @Override
        public void invoke1() {
            System.out.println("invoke1");
        }

        @Override
        public void invoke2(Integer id) {
            System.out.println("invoke2: " + id);
        }

        @Override
        public void invoke2(Integer id, String name) {
            System.out.println("invoke2: " + id + ", " + name);
        }
    }
}
