package io.github.hyfsy.frame.common.reflect;

import java.lang.reflect.*;
import java.util.Map;
import java.util.Objects;

public class Reflect {

    private final Object obj;

    private Reflect(Object obj) {
        this.obj = obj;
    }

    public static boolean exist(String className) {
        try {
            forName(className);
            return true;
        } catch (ReflectException e) {
            return false;
        }
    }

    public static boolean exist(String className, ClassLoader classLoader) {
        try {
            forName(className, classLoader);
            return true;
        } catch (ReflectException e) {
            return false;
        }
    }

    public static Reflect on(Class<?> clazz) {
        return on((Object) clazz);
    }

    public static Reflect on(String className) {
        return on(forName(className));
    }

    public static Reflect on(String className, ClassLoader classLoader) {
        return on(forName(className, classLoader));
    }

    public static Reflect on(Object obj) {
        return new Reflect(obj);
    }

    private static Reflect on() {
        return on((Object) null);
    }

    public static <T extends AccessibleObject> T accessible(T accessible) {

        if (accessible == null || accessible.isAccessible()) return accessible;

        if (accessible instanceof Member) {
            Member member = (Member) accessible;

            if (Modifier.isPublic(member.getModifiers()) &&
                    Modifier.isPublic(member.getDeclaringClass().getModifiers())) {

                return accessible;
            }
        }

        accessible.setAccessible(true);
        return accessible;
    }

    public Class<?> type() {
        if (obj instanceof Class) {
            return (Class<?>) obj;
        }
        else {
            return obj.getClass();
        }
    }

    public Reflect field(String name) {
        Field field = field0(name);
        return on(field);
    }

    public Reflect method(String name) {
        Method method = method0(name);
        return on(method);
    }

    public Reflect method(String name, Class<?>... types) {
        Method method = method0(name, types);
        return on(method);
    }

    public Reflect constructor(Class<?>... types) {
        Constructor<?> constructor = constructor0(types);
        return on(constructor);
    }

    public boolean existField(String name) {
        try {
            field0(name);
            return true;
        } catch (ReflectException e) {
            return false;
        }
    }

    public boolean existMethod(String name) {
        return existMethod(name, new Object[0]);
    }

    public boolean existMethod(String name, Object... args) {
        try {
            method0(name, args);
            return true;
        } catch (ReflectException e) {
            return false;
        }
    }

    public boolean existConstructor() {
        return existConstructor(new Object[0]);
    }

    public boolean existConstructor(Object... args) {
        try {
            constructor0(args);
            return true;
        } catch (ReflectException e) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T get() {
        return (T) obj;
    }

    public boolean exist() {
        return obj != null;
    }

    public <T> T get(String name) {
        Field field = field0(name);
        return get(field);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(Field field) {
        try {
            return (T) field.get(obj);
        } catch (Throwable e) {
            throw new ReflectException(e);
        }
    }

    public Reflect getR(String name) {
        return on((Object) get(name));
    }

    public Reflect getR(Field field) {
        return on((Object) get(field));
    }

    public Reflect set(String name, Object value) {
        Field field = field0(name);
        return set(field, value);
    }

    public Reflect set(Field field, Object value) {
        try {
            field.set(obj, value);
        } catch (Throwable e) {
            throw new ReflectException(e);
        }
        return this;
    }

    public Reflect copyTo(Object target, String name) {
        Reflect.on(target).set(name, get(name));
        return this;
    }

    public Reflect copyTo(Object target, Field field) {
        Reflect.on(target).set(field, get(field));
        return this;
    }

    public Reflect call(String name) {
        return call(name, new Object[0]);
    }

    public Reflect call(Method method) {
        return call(method, new Object[0]);
    }

    public Reflect call(String name, Object... args) {
        Method method = method0(name, args);
        return call(method, args);
    }

    public Reflect call(Method method, Object... args) {
        try {
            Class<?> returnType = method.getReturnType();
            Object result = method.invoke(obj, args);
            if (returnType == void.class) {
                return this;
            }
            return on(result);
        } catch (Throwable e) {
            throw new ReflectException(e);
        }
    }

    public <T> T create() {
        return create(new Object[0]);
    }

    public <T> T create(Constructor<?> constructor) {
        return create(constructor, new Object[0]);
    }

    public <T> T create(Object... args) {
        Constructor<?> constructor = constructor0(args);
        return create(constructor, args);
    }

    @SuppressWarnings("unchecked")
    public <T> T create(Constructor<?> constructor, Object... args) {
        try {
            return (T) constructor.newInstance(args);
        } catch (Throwable e) {
            throw new ReflectException(e);
        }
    }

    public Reflect createR() {
        return on((Object) create());
    }

    public Reflect createR(Constructor<?> constructor) {
        return on((Object) create(constructor));
    }

    public Reflect createR(Object... args) {
        return on((Object) create(args));
    }

    public Reflect createR(Constructor<?> constructor, Object... args) {
        return on((Object) create(constructor, args));
    }

    public Reflect fieldSilence(String name) {
        try {
            return field(name);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public Reflect methodSilence(String name) {
        try {
            return method(name);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public Reflect methodSilence(String name, Class<?>... types) {
        try {
            return method(name, types);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public Reflect constructorSilence(Class<?>... types) {
        try {
            return constructor(types);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public <T> T getSilence(String name) {
        try {
            return get(name);
        } catch (ReflectException e) {
            return null;
        }
    }

    public <T> T getSilence(Field field) {
        try {
            return get(field);
        } catch (ReflectException e) {
            return null;
        }
    }

    public Reflect getRSilence(String name) {
        try {
            return getR(name);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public Reflect getRSilence(Field field) {
        try {
            return getR(field);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public Reflect setSilence(String name, Object value) {
        try {
            return set(name, value);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public Reflect setSilence(Field field, Object value) {
        try {
            return set(field, value);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public Reflect callSilence(String name) {
        try {
            return call(name);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public Reflect callSilence(Method method) {
        try {
            return call(method);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public Reflect callSilence(String name, Object... args) {
        try {
            return call(name, args);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public Reflect callSilence(Method method, Object... args) {
        try {
            return call(method, args);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public <T> T createSilence() {
        try {
            return create();
        } catch (ReflectException e) {
            return null;
        }
    }

    public <T> T createSilence(Constructor<?> constructor) {
        try {
            return create(constructor);
        } catch (ReflectException e) {
            return null;
        }
    }

    public <T> T createSilence(Object... args) {
        try {
            return create(args);
        } catch (ReflectException e) {
            return null;
        }
    }

    public <T> T createSilence(Constructor<?> constructor, Object... args) {
        try {
            return create(constructor, args);
        } catch (ReflectException e) {
            return null;
        }
    }

    public Reflect createRSilence() {
        try {
            return createR();
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public Reflect createRSilence(Constructor<?> constructor) {
        try {
            return createR(constructor);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public Reflect createRSilence(Object... args) {
        try {
            return createR(args);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    public Reflect createRSilence(Constructor<?> constructor, Object... args) {
        try {
            return createR(constructor, args);
        } catch (ReflectException e) {
            return Reflect.on();
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T proxy(Class<T> proxyType) {
        boolean isMap = obj instanceof Map;
        InvocationHandler invocationHandler = new InvocationHandler() {
            @SuppressWarnings("null")
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                String name = method.getName();
                try {
                    return on(obj).call(name, args).get();
                } catch (ReflectException e) {
                    if (isMap) {
                        Map<String, Object> map = (Map<String, Object>) obj;
                        int length = (args == null ? 0 : args.length);

                        if (length == 0 && name.startsWith("get")) {
                            return map.get(property(name.substring(3)));
                        } else if (length == 0 && name.startsWith("is")) {
                            return map.get(property(name.substring(2)));
                        } else if (length == 1 && name.startsWith("set")) {
                            map.put(property(name.substring(3)), args[0]);
                            return null;
                        }
                    }
                    throw e;
                }
            }
        };
        return (T) Proxy.newProxyInstance(proxyType.getClassLoader(), new Class[]{proxyType}, invocationHandler);
    }

    @Override
    public boolean equals(Object obj) {
        return Objects.equals(this.obj, obj);
    }

    @Override
    public int hashCode() {
        return obj == null ? 0 : obj.hashCode();
    }

    @Override
    public String toString() {
        return String.valueOf(obj);
    }

    private static Class<?> forName(String className) {
        try {
            return Class.forName(className);
        } catch (Throwable e) {
            throw new ReflectException(e);
        }
    }

    private static Class<?> forName(String className, ClassLoader classLoader) {
        try {
            return Class.forName(className, true, classLoader);
        } catch (Throwable e) {
            throw new ReflectException(e);
        }
    }

    private Field field0(String name) {
        try {
            Class<?> type = type();
            try {
                return type.getField(name);
            } catch (NoSuchFieldException e) {
                do {
                    try {
                        return accessible(type.getDeclaredField(name));
                    } catch (NoSuchFieldException ignore) {
                    }
                }
                while ((type = type.getSuperclass()) != null);
                throw new ReflectException(e);
            }
        } catch (ReflectException e) {
            throw e;
        } catch (Throwable e) {
            throw new ReflectException(e);
        }
    }

    private Method method0(String name, Object... args) {
        Class<?> type = type();
        Class<?>[] types = types(args);
        try {
            return method0(name, types);
        } catch (ReflectException e) {
            do {
                Method[] methods = type.getDeclaredMethods();
                for (Method method : methods) {
                    if (method.getName().equals(name) && match(method.getParameterTypes(), types)) {
                        return accessible(method);
                    }
                }
            }
            while ((type = type.getSuperclass()) != null);
            throw e;
        }
    }

    private Method method0(String name, Class<?>[] types) {
        try {
            Class<?> type = type();
            try {
                return type.getMethod(name, types);
            } catch (NoSuchMethodException e) {
                do {
                    try {
                        return accessible(type.getDeclaredMethod(name, types));
                    } catch (NoSuchMethodException ignore) {
                    }
                }
                while ((type = type.getSuperclass()) != null);
                throw new ReflectException(e);
            }
        } catch (ReflectException e) {
            throw e;
        } catch (Throwable e) {
            throw new ReflectException(e);
        }
    }

    private Constructor<?> constructor0(Object... args) {
        Class<?> type = type();
        Class<?>[] types = types(args);
        try {
            return constructor0(types);
        } catch (ReflectException e) {
            Constructor<?>[] constructors = type.getDeclaredConstructors();
            for (Constructor<?> constructor : constructors) {
                if (match(constructor.getParameterTypes(), types)) {
                    return accessible(constructor);
                }
            }
            throw e;
        }
    }

    private Constructor<?> constructor0(Class<?>[] types) {
        try {
            Class<?> type = type();
            try {
                return type.getConstructor(types);
            } catch (NoSuchMethodException e) {
                do {
                    try {
                        return accessible(type.getDeclaredConstructor(types));
                    } catch (NoSuchMethodException ignore) {
                    }
                }
                while ((type = type.getSuperclass()) != null);
                throw new ReflectException(e);
            }
        } catch (ReflectException e) {
            throw e;
        } catch (Throwable e) {
            throw new ReflectException(e);
        }
    }

    private Class<?>[] types(Object... args) {
        Class<?>[] types = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            types[i] = arg == null ? null : arg.getClass();
        }
        return types;
    }

    private boolean match(Class<?>[] memberTypes, Class<?>[] argTypes) {
        if (memberTypes.length != argTypes.length) {
            return false;
        }

        for (int i = 0; i < memberTypes.length; i++) {
            Class<?> memberType = memberTypes[i];
            Class<?> argType = argTypes[i];
            if (argType == null) {
                continue;
            }
            if (!box(memberType).isAssignableFrom(box(argType))) {
                return false;
            }
        }
        return true;
    }

    private Class<?> box(Class<?> type) {
        if (type == null) {
            return null;
        }
        if (type.isPrimitive()) {
            if (boolean.class == type) {
                return Boolean.class;
            } else if (int.class == type) {
                return Integer.class;
            } else if (long.class == type) {
                return Long.class;
            } else if (short.class == type) {
                return Short.class;
            } else if (byte.class == type) {
                return Byte.class;
            } else if (double.class == type) {
                return Double.class;
            } else if (float.class == type) {
                return Float.class;
            } else if (char.class == type) {
                return Character.class;
            } else if (void.class == type) {
                return Void.class;
            }
        }
        return type;
    }

    private static String property(String string) {
        int length = string.length();

        if (length == 0) {
            return "";
        } else if (length == 1) {
            return string.toLowerCase();
        } else {
            return string.substring(0, 1).toLowerCase() + string.substring(1);
        }
    }
}
