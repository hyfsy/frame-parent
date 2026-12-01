
package io.github.hyfsy.frame.plugin.demo.impl;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

// @Validated
@RestController("controller1")
@RequestMapping("/test/c")
public class Controller1 implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        System.out.println("controller set");
        this.applicationContext = applicationContext;
    }

    @GetMapping("1")
    public String test1() {
        return this + " - " + System.currentTimeMillis();
    }

    @RequestMapping(value = "2", method = {RequestMethod.GET, RequestMethod.POST}, params = {"a", "b"},
        headers = {"a", "b"}, consumes = {"application/json", "application/html"},
        produces = {"application/json", "application/html"})
    public String test2() {
        return this + " - " + System.currentTimeMillis();
    }
}
