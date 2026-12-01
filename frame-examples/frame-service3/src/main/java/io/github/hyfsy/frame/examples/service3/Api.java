
package io.github.hyfsy.frame.examples.service3;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.*;

import io.github.hyfsy.frame.api.RequestParamBody;
import io.github.hyfsy.frame.common.annotation.SpringApplicationName;

@RestController
@RequestMapping("/send")
public class Api {

    @Autowired
    private ApplicationContext context;

    @SpringApplicationName
    private String app;

    @RequestMapping("/param")
    public void aaa(@RequestParamBody A<Integer> a, @RequestParamBody(escape = false) B b, @RequestParamBody(required = false) C c) {
        System.out.println();
    }

    @GetMapping
    public void root(HttpServletRequest request) throws Exception {
        int i = 0;
    }

    @GetMapping("/refresh")
    public void refresh() throws Exception {}

    @GetMapping("/byte")
    public void _byte() throws Throwable {
        // ClassBytesDumper.dump(ClassLoader.class, "E:\\ClassLoader.class");
        // ClassBytesDumper.dump(Class.class, "E:\\Class.class");
        // ClassBytesDumper.dump(Throwable.class, "E:\\Throwable.class");
        // String name = getClass().getName();
        // String name1 = Api.class.getName();
        // System.out.println(name);
        // System.out.println(name1);
        // System.out.println(name.equals(name1));
        // System.out.println(getClass().getName().equals(Api.class.getName()));
        // System.out.println(Cloneable.class.isAssignableFrom(Api.class));
        // aaa();
    }

    @PostMapping("/refresh")
    public void p_refresh() throws Exception {}

    @GetMapping("/refresh/{XXX}")
    public void refresh_xxx(@PathVariable String XXX) throws Exception {}

    @PostMapping("/refresh/{XXX}")
    public void p_refresh_xxx(@PathVariable String XXX, @RequestParam String s) throws Exception {}

    public static class A<T> {
        private T t1;
        private List<T> t2;

        public T getT1() {
            return t1;
        }

        public void setT1(T t1) {
            this.t1 = t1;
        }

        public List<T> getT2() {
            return t2;
        }

        public void setT2(List<T> t2) {
            this.t2 = t2;
        }
    }

    public static class B {
        private String s;
        private Integer i;

        public String getS() {
            return s;
        }

        public void setS(String s) {
            this.s = s;
        }

        public Integer getI() {
            return i;
        }

        public void setI(Integer i) {
            this.i = i;
        }
    }

    public static class C {
        private String c = "c";

        public String getC() {
            return c;
        }

        public void setC(String c) {
            this.c = c;
        }
    }

}
