
package io.github.hyfsy.frame.examples.gateway.atp;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;

import com.aliyun.atp.tool.ATPClient;
import com.aliyun.atp.tool.ClientException;
import com.aliyun.atp.tool.Main;
import io.github.hyfsy.frame.common.util.ExceptionUtil;

//
// String message = AtpApiClient.invoke(pid + " heap -file=heap.bin -object=all");
// System.out.println(message);
// String usage = AtpApiClient.usage();
// System.out.println(usage);
// String message = AtpApiClient.invoke("jmap -dump:format=b,file=heap.bin " + pid);
public class AtpApiClient {

    public static String usage() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream oldErr = System.err;
        System.setErr(ps);
        try {
            Method usage = Main.class.getDeclaredMethod("usage");
            usage.setAccessible(true);
            usage.invoke(null);
            return baos.toString();
        } catch (Exception e) {
            return ExceptionUtil.getExceptionStackTrace(e);
        } finally {
            System.setErr(oldErr);
        }
    }

    public static String invoke(String argsString) {
        String[] args = new String[0];
        if (argsString != null && !argsString.trim().isEmpty()) {
            args = argsString.split(" ");
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream oldOut = System.out;
        System.setOut(ps);
        try {
            ATPClient.execute(args);
            return baos.toString();
        } catch (ClientException e) {
            return ExceptionUtil.getExceptionStackTrace(e);
        } finally {
            System.setOut(oldOut);
        }
    }
}
