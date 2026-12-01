
package io.github.hyfsy.frame.common.concurrent;

import com.alibaba.ttl.TransmittableThreadLocal;
import io.github.hyfsy.frame.common.constant.FrameConstants;

import java.util.function.Supplier;

class TtlOp {

    public static boolean enabled() {
        return ttlExists && Boolean.TRUE
            .equals(Boolean.valueOf(System.getProperty(FrameConstants.PROPERTY_PREFIX + ".ttl.enabled", "true")));
    }

    public static <T> ThreadLocal<T> withInitial(Supplier<T> supplier) {
        return InnerTtlOp.withInitial(supplier);
    }

    public static Object capture() {
        return InnerTtlOp.capture();
    }

    public static Object replay(Object captured) {
        return InnerTtlOp.replay(captured);
    }

    public static void restore(Object backup) {
        InnerTtlOp.restore(backup);
    }

    private static boolean ttlExists;

    static {
        try {
            Class.forName("com.alibaba.ttl.TransmittableThreadLocal");
            ttlExists = true;
        } catch (ClassNotFoundException e) {
            ttlExists = false;
        }
    }

    private static class InnerTtlOp {

        public static <T> ThreadLocal<T> withInitial(Supplier<T> supplier) {
            return TransmittableThreadLocal.withInitial(supplier);
        }

        public static Object capture() {
            return TransmittableThreadLocal.Transmitter.capture();
        }

        public static Object replay(Object captured) {
            return TransmittableThreadLocal.Transmitter.replay(captured);
        }

        public static void restore(Object backup) {
            TransmittableThreadLocal.Transmitter.restore(backup);
        }
    }
}
