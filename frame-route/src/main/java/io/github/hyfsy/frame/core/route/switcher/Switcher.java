
package io.github.hyfsy.frame.core.route.switcher;

import java.lang.reflect.Method;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;

public class Switcher {

    public static final Logger LOGGER = LoggerFactory.getLogger(Switcher.class);

    public static boolean isEnabled(String key) {
        try {
            return getBean(GraceSwitcher.class).isEnabled(key);
        } catch (Throwable e) {
            LOGGER.warn("Failed to check switch enabled", e);
            return false;
        }
    }

    private static GraceSwitcher graceSwitcher;

    private static GraceSwitcher getBean(Class<?> klass) {
        if (graceSwitcher != null) {
            return graceSwitcher;
        }
        try {
            Class<?> util = ClassUtils.forName("io.github.hyfsy.frame.core.util.ApplicationContextUtil", null);
            Method method = ReflectionUtils.findMethod(util, "getBean", Class.class);
            ReflectionUtils.makeAccessible(method);
            graceSwitcher = (GraceSwitcher)ReflectionUtils.invokeMethod(method, null, klass);
        } catch (ClassNotFoundException e) {
            // return null;
        }
        return graceSwitcher;
    }
}
