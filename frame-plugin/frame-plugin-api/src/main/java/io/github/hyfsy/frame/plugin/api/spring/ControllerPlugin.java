
package io.github.hyfsy.frame.plugin.api.spring;

import io.github.hyfsy.frame.plugin.api.Plugin;

import java.util.List;

public interface ControllerPlugin extends Plugin {

    List<Class<?>> controllerClasses();

}
