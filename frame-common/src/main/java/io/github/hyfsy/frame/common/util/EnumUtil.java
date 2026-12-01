

package io.github.hyfsy.frame.common.util;

import java.lang.reflect.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import sun.misc.Unsafe;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class EnumUtil {

    public static <T extends Enum<T>> T addEnum(Class<T> enumClass, String name, Object... params) {

        synchronized (enumClass) {

            // 获取原来
            T[] enums = getEnumValues(enumClass);

            // 检查
            checkEnum(enums, name);

            // 创建
            T instance = newEnumInstance(enumClass, enums, name, params);

            // 添加
            Enum<T>[] newEnums = setEnumInstance(enumClass, enums, instance);

            // 清除缓存
            resetEnumCache(enumClass, newEnums);

            return instance;
        }
    }

    private static <T extends Enum<T>> T[] getEnumValues(Class<T> enumClass) {
        return ReflectionUtil.getField(enumClass, "$VALUES", null);
    }

    private static <T extends Enum<T>> void checkEnum(T[] enums, String name) {
        for (T e : enums) {
            if (e.name().equals(name)) {
                throw new IllegalArgumentException("repeat name: " + name);
            }
        }
    }

    private static <T extends Enum<T>> T newEnumInstance(Class<T> enumClass, T[] enums, String name, Object... args) {

        String enumName = name.toUpperCase(Locale.ROOT);
        int enumOrdinal = enums.length;

        if (args == null) {
            args = new Object[] {enumName, enumOrdinal};
        } else {
            Object[] enumArgs = new Object[args.length + 2];
            enumArgs[0] = enumName;
            enumArgs[1] = enumOrdinal;
            System.arraycopy(args, 0, enumArgs, 2, args.length);
            args = enumArgs;
        }

        Constructor<T> constructor = ReflectionUtil.findConstructor(enumClass, args);
        // 绕过枚举检查
        Object ca = ReflectionUtil.getField(constructor.getClass(), "constructorAccessor", constructor);
        if (ca == null) {
            ca = ReflectionUtil.invokeMethod(constructor, constructor.getClass(), "acquireConstructorAccessor", null);
        }
        return ReflectionUtil.invokeMethod(ca, ca.getClass(), "newInstance", new Class[] {Object[].class},
            (Object)args);
    }

    private static <T extends Enum<T>> T[] setEnumInstance(Class<T> enumClass, T[] enums, T instance) {
        List<Enum<T>> enumList = Arrays.stream(enums).collect(Collectors.toList());
        enumList.add(instance);
        T[] newValues = enumList.toArray((T[])Array.newInstance(enumClass, 0));
        Field valuesField = ReflectionUtil.findField(enumClass, "$VALUES");
        Unsafe unsafe = UnsafeHolder.getUnsafe();
        Object base = unsafe.staticFieldBase(valuesField);
        long fieldOffset = unsafe.staticFieldOffset(valuesField);
        unsafe.putObject(base, fieldOffset, newValues);
        return newValues;
    }

    private static <T extends Enum<T>> void resetEnumCache(Class<T> enumClass, Enum<T>[] newEnums) {
        ReflectionUtil.setField(Class.class, "enumConstants", enumClass, newEnums);
        ReflectionUtil.setField(Class.class, "enumConstantDirectory", enumClass,
            Arrays.stream(newEnums).collect(Collectors.toMap(Enum::name, Function.identity())));
    }

    private static class ReflectionUtil {

        static Field findField(Class<?> clazz, String fieldName) {
            try {
                return clazz.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                throw new IllegalStateException("Field not found: " + fieldName);
            }
        }

        static <T> T getField(Class<?> clazz, String fieldName, Object obj) {
            Field field = findField(clazz, fieldName);
            field.setAccessible(true);
            try {
                return (T)field.get(obj);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Field get failed: " + fieldName);
            }
        }

        static <T> void setField(Class<T> clazz, String fieldName, Object obj, Object args) {
            Field field = findField(clazz, fieldName);
            field.setAccessible(true);
            try {
                field.set(obj, args);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Field set failed: " + fieldName);
            }
        }

        static <T> T invokeMethod(Object obj, Class<?> clazz, String methodName, Class[] clazzs, Object... args) {
            try {
                Method method = clazz.getDeclaredMethod(methodName, clazzs);
                method.setAccessible(true);
                return (T)method.invoke(obj, args);
            } catch (NoSuchMethodException e) {
                throw new IllegalStateException("Method not found: " + methodName);
            } catch (InvocationTargetException | IllegalAccessException e) {
                throw new IllegalStateException("Method invoke failed: " + methodName);
            }
        }

        static <T> Constructor<T> findConstructor(Class<T> clazz, Object... args) {
            try {
                return AdaptedConstructorResolver.findConstructor(clazz, args);
            } catch (NoSuchMethodException e) {
                throw new RuntimeException("new enum instance failed", e);
            }
        }
    }

    private static class UnsafeHolder {

        private static final Unsafe unsafe;

        static {
            try {
                Unsafe instance = null;
                for (Field field : Unsafe.class.getDeclaredFields()) {
                    if (field.getType() == Unsafe.class) {
                        field.setAccessible(true);
                        instance = (Unsafe)field.get(null);
                        break;
                    }
                }
                if (instance == null) {
                    throw new IllegalStateException("Can't find instance of sun.misc.Unsafe");
                } else {
                    unsafe = instance;
                }
            } catch (Throwable e) {
                throw new ExceptionInInitializerError(e);
            }
        }

        public static Unsafe getUnsafe() {
            return unsafe;
        }
    }

    private static class AdaptedConstructorResolver {

        private static final Map<Class<?>, Class<?>> primitiveWrapperTypeMap = new IdentityHashMap<>(8);

        static {
            primitiveWrapperTypeMap.put(Boolean.class, boolean.class);
            primitiveWrapperTypeMap.put(Byte.class, byte.class);
            primitiveWrapperTypeMap.put(Character.class, char.class);
            primitiveWrapperTypeMap.put(Double.class, double.class);
            primitiveWrapperTypeMap.put(Float.class, float.class);
            primitiveWrapperTypeMap.put(Integer.class, int.class);
            primitiveWrapperTypeMap.put(Long.class, long.class);
            primitiveWrapperTypeMap.put(Short.class, short.class);
            primitiveWrapperTypeMap.put(Void.class, void.class);
        }

        public static <T> Constructor<T> findConstructor(Class<T> enumClass, Object... params)
            throws NoSuchMethodException {
            Class<?>[] paramTypes = Arrays.stream(params).map(Object::getClass).toArray(Class<?>[]::new);

            Constructor<?>[] declaredConstructors = enumClass.getDeclaredConstructors();
            List<Constructor<?>> constructors = Arrays.stream(declaredConstructors)
                .filter(c -> c.getParameterCount() == paramTypes.length).collect(Collectors.toList());
            if (constructors.size() <= 0) {
                throw new NoSuchMethodException(enumClass.getName() + ".<init>" + argumentTypesToString(paramTypes));
            }
            if (constructors.size() == 1) {
                return (Constructor<T>)constructors.get(0);
            }

            // 自适应类型匹配查找
            for (Constructor<?> constructor : constructors) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                boolean match = true;
                for (int i = 0; i < parameterTypes.length; i++) {
                    Class<?> parameterType = parameterTypes[i];
                    Class<?> paramType = paramTypes[i];
                    if (parameterType == paramType || parameterType == primitiveWrapperTypeMap.get(paramType)) {
                        //
                    } else {
                        match = false;
                        break;
                    }
                }
                if (match) {
                    return (Constructor<T>)constructor;
                }
            }

            throw new NoSuchMethodException(enumClass.getName() + ".<init>" + argumentTypesToString(paramTypes));
        }

        private static String argumentTypesToString(Class<?>[] argTypes) {
            StringBuilder buf = new StringBuilder();
            buf.append("(");
            if (argTypes != null) {
                for (int i = 0; i < argTypes.length; i++) {
                    if (i > 0) {
                        buf.append(", ");
                    }
                    Class<?> c = argTypes[i];
                    buf.append((c == null) ? "null" : c.getName());
                }
            }
            buf.append(")");
            return buf.toString();
        }
    }
}
