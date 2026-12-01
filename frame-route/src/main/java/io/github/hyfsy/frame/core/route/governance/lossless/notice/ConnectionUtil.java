
package io.github.hyfsy.frame.core.route.governance.lossless.notice;

import java.io.IOException;
import java.net.ConnectException;

@Deprecated
public class ConnectionUtil {

    public static <T> T rstHandle(IOCallable<T> callable, Runnable handler) throws IOException {
        try {
            return callable.call();
        } catch (IOException e) {
            if (isRstException(e)) {
                handler.run();
            }
            throw e;
        }
    }

    private static boolean isRstException(IOException e) {
        return e instanceof ConnectException && "Connection refused: connect".equals(e.getMessage());
    }

    public interface IOCallable<V> {
        V call() throws IOException;
    }
}
