package io.github.hyfsy.frame.core.route.shadow.baffle;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;

public interface BaffleStrategy {

    BaffleResult process(BaffleConfig baffleConfig, BaffleArgs args) throws BaffleException;
    BaffleResult processAsync(BaffleConfig baffleConfig, BaffleArgs args) throws BaffleException;

    public static class BaffleArgs {

        private final Type returnType;
        private final ClassLoader classLoader;
        private Map<String, Object> arguments = new LinkedHashMap<>();
        private ProcessCallback processCallback;
        private ForwardCallback forwardCallback;

        public static BaffleArgs create(Type returnType, ClassLoader classLoader) {
            return new BaffleArgs(returnType, classLoader);
        }

        private BaffleArgs(Type returnType, ClassLoader classLoader) {
            this.returnType = returnType;
            this.classLoader = classLoader;
        }

        public Type getReturnType() {
            return returnType;
        }

        public ClassLoader getClassLoader() {
            return classLoader;
        }

        public Map<String, Object> getArguments() {
            return arguments;
        }

        public BaffleArgs setArguments(Map<String, Object> arguments) {
            this.arguments = arguments;
            return this;
        }

        public BaffleArgs addArgument(String key, Object value) {
            this.arguments.put(key, value);
            return this;
        }

        public ProcessCallback getProcessCallback() {
            return processCallback;
        }

        public BaffleArgs setProcessCallback(ProcessCallback processCallback) {
            this.processCallback = processCallback;
            return this;
        }

        public ForwardCallback getForwardCallback() {
            return forwardCallback;
        }

        public BaffleArgs setForwardCallback(ForwardCallback forwardCallback) {
            this.forwardCallback = forwardCallback;
            return this;
        }

        public static class Key {
            public static final String REQUEST = "request"; // forward
            public static final String METHOD = "method"; // forward/log
            public static final String CLASS = "class"; // log
            public static final String URL = "url"; // log
            public static final String IS_INTERFACE = "isInterface"; // log
            public static final String LOGGER = "logger"; // log
            public static final String ARGS = "args"; // business
        }
    }

    public static class BaffleResult {
        /**
         * 忽略挡板，继续执行业务逻辑
         */
        public static final BaffleResult CONTINUE = new BaffleResult(null);

        Object result;

        public BaffleResult(Object result) {
            this.result = result;
        }

        public Object get() {
            return result;
        }
    }

    public static interface ProcessCallback {
        Object call(Object returnValue) throws Throwable;
    }

    public static interface ForwardCallback {
        void forward(String url) throws Throwable;
    }

    public static class BaffleException extends RuntimeException {
        public BaffleException() {
            super();
        }

        public BaffleException(String message) {
            super(message);
        }

        public BaffleException(String message, Throwable cause) {
            super(message, cause);
        }

        public BaffleException(Throwable cause) {
            super(cause);
        }
    }

    public static class BlockedBaffleException extends BaffleException {
        public BlockedBaffleException(String message) {
            super(message);
        }
    }
}
