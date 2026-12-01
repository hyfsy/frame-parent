
package io.github.hyfsy.frame.plugin.demo.impl;

import io.github.hyfsy.frame.plugin.api.spring.ControllerPlugin;
import org.springframework.boot.autoconfigure.web.servlet.error.BasicErrorController;

import java.util.Collections;
import java.util.List;

public class ErrorControllerPlugin implements ControllerPlugin {
    @Override
    public List<Class<?>> controllerClasses() {
        return Collections.singletonList(BasicErrorController.class);
    }
}
