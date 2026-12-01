
package io.github.hyfsy.frame.examples.service3;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// http://localhost:8085/test?a=1&b=2
@RestController
public class Api_Temp {

    @RequestMapping(value = "/test", params = {"a", "b"})
    public void test0(@RequestParam("a") String a, @RequestParam("b") String b) {
        System.out.println("test0");
    }

    @RequestMapping(value = "/test", params = "a")
    public void test1(@RequestParam("a") String a) {
        System.out.println("test1");
    }

    @RequestMapping(value = "/test", params = "b")
    public void test2(@RequestParam("b") String b) {
        System.out.println("test2");
    }
}
