
package io.github.hyfsy.frame.common.util;

import java.io.PrintWriter;
import java.io.StringWriter;

public class ExceptionUtil {

    public static String getExceptionStackTrace(Throwable t) {
        if (t == null) {
            return null;
        }
        StringWriter sw = new StringWriter();
        try (PrintWriter ps = new PrintWriter(sw)) {
            t.printStackTrace(ps);
            ps.flush();
            return sw.toString();
        }
    }

    public static void snakyThrow(Throwable ex) {
        uncheckedThrow(ex);
    }

    @SuppressWarnings("unchecked")
    static <T extends Throwable> void uncheckedThrow(Throwable t) throws T {
        throw (T)t;
    }

}
