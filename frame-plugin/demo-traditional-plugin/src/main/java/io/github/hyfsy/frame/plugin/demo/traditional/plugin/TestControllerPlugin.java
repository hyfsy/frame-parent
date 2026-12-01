
package io.github.hyfsy.frame.plugin.demo.traditional.plugin;

import java.util.Collections;
import java.util.List;

import io.github.hyfsy.frame.plugin.api.spring.ControllerPlugin;

public class TestControllerPlugin implements ControllerPlugin {

    @Override
    public List<Class<?>> controllerClasses() {
        return Collections.singletonList(ErkaiDocumentGenerateController.class);
    }
}
