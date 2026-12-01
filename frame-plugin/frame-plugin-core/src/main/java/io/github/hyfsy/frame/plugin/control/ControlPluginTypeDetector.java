
package io.github.hyfsy.frame.plugin.control;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.github.hyfsy.frame.plugin.api.Plugin;
import io.github.hyfsy.frame.plugin.PluginControl;

public class ControlPluginTypeDetector {

    @SuppressWarnings("unchecked")
    public static <T extends Plugin> Class<T> detectPluginClass(Class<?> controlClass) {
        return (Class<T>)getAllGenericTypes(controlClass).stream()
            .filter(t -> t.getActualTypeArguments()[0] instanceof Class && t.getRawType() instanceof Class)
            .filter(t -> Plugin.class.isAssignableFrom((Class<?>)t.getActualTypeArguments()[0])
                && t.getActualTypeArguments()[0] != Plugin.class)
            .filter(t -> t.getRawType() instanceof Class<?>
                && PluginControl.class.isAssignableFrom((Class<?>)t.getRawType()))
            .map(t -> (Class<?>)t.getActualTypeArguments()[0]).findFirst().orElseThrow(() -> new RuntimeException(
                "Control class signature is illegal, can't detect Plugin class: " + controlClass.getName()));
    }

    private static List<ParameterizedType> getAllGenericTypes(Type type) {

        List<ParameterizedType> types = new ArrayList<>();

        if (type instanceof ParameterizedType) {
            ParameterizedType parameterizedType = (ParameterizedType)type;
            Type rawType = parameterizedType.getRawType();
            types.add(parameterizedType);
            types.addAll(getAllGenericTypes(rawType));
            return types;
        } else if (type instanceof Class<?>) {
            Class<?> clazz = (Class<?>)type;
            List<Type> genericInterfaces = new ArrayList<>(Arrays.asList(clazz.getGenericInterfaces()));
            Type genericSuperclass = clazz.getGenericSuperclass();
            if (genericSuperclass != null) {
                genericInterfaces.add(genericSuperclass);
            }
            genericInterfaces.forEach(t -> types.addAll(getAllGenericTypes(t)));
        }

        return types;
    }
}
