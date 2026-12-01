
package io.github.hyfsy.frame.examples.service;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.hyfsy.frame.api.RequestParamBody;
import com.hyf.hotrefresh.core.extend.ClassBytesDumper;

@RestController
@RequestMapping("/send")
public class Api {

    @RequestMapping("/param")
    public void testParam(@RequestParamBody A a) {
        System.out.println(a);
    }

    public static class A {
        private String s;
        private List<String> l;
        private List<Integer> sl;

        public String getS() {
            return s;
        }

        public List<String> getL() {
            return l;
        }

        public List<Integer> getSl() {
            return sl;
        }
    }

    @Autowired
    private ApplicationContext context;

    @GetMapping("/byte")
    public void _byte() throws Throwable {
        ClassBytesDumper.dump(ClassLoader.class, "E:\\ClassLoader.class");
        ClassBytesDumper.dump(Class.class, "E:\\Class.class");
        ClassBytesDumper.dump(Throwable.class, "E:\\Throwable.class");
        // String name = getClass().getName();
        // String name1 = Api.class.getName();
        // System.out.println(name);
        // System.out.println(name1);
        // System.out.println(name.equals(name1));
        // System.out.println(getClass().getName().equals(Api.class.getName()));
        // System.out.println(Cloneable.class.isAssignableFrom(Api.class));
        // aaa();
    }

    @Value("${server.port}")
    private int port;
    private final AtomicLong count = new AtomicLong();

    @RequestMapping("/testLossless")
    public String testParam() {
        String message = port + " " + count.incrementAndGet() + " " + System.currentTimeMillis();
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        System.out.println(message);
        return message;
    }

}
