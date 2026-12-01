
package io.github.hyfsy.frame.plugin.demo.impl;

import io.github.hyfsy.frame.plugin.api.spring.ControllerPlugin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

@Component
public class TestControllerPlugin implements ControllerPlugin {

    @Autowired
    private ApplicationContext context;

    @Autowired(required = false)
    private Controller1 controller1;

    @Resource(name = "pluginManager")
    private Object pluginManager;

    @Override
    public List<Class<?>> controllerClasses() {
        return Collections.singletonList(Controller1.class);
    }


}
