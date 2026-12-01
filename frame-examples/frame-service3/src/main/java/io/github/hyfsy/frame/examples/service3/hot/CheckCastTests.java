package io.github.hyfsy.frame.examples.service3.hot;

import java.util.Arrays;
import java.util.List;

public class CheckCastTests {

    public static HotTests.A run3() {
        Object o = new HotTests.D();
        HotTests.D a = (HotTests.D) o;
        return a;
    }

    public static HotTests.A run4() {
        List<HotTests.D> list = Arrays.asList(new HotTests.D());
        return list.get(0);
    }

    public static HotTests.A run6() {
        return get();
    }

    private static <T> T get() {
        return (T)new HotTests.D();
    }

    public static E run8() {
        return Enum.valueOf(E.class, "A");
    }

    public static T run9(T<String> t) {
        String obj = t.obj;
        return t;
    }

    public static TI run91(TI t) {
        String obj = t.obj;
        return t;
    }

    public enum E {
        A,;
    }

    public class T<F> {
        F obj;
    }

    public class TI extends T<String> {}
}
