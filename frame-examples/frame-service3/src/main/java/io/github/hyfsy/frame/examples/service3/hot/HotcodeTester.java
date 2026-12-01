
package io.github.hyfsy.frame.examples.service3.hot;

/*

-Dhotcode.shieldStackTrace=false
-Dhotcode.verify=true
-Dhotcode.verifyClassPattern=io.github.hyfsy(.*)?
-Dhotcode.verifyIgnoreClassNotFound=true
-Dhotcode.sysout.before=false
-Dhotcode.log.console=false
-Dhotcode.log.level=DEBUG
-Dhotcode.dump=true
-Dhotcode.base=C:\Users\\user\Desktop\test\project\frame-parent
-javaagent:C:\Users\\user\Desktop\test\ali\hotcode\hotcode2\hotcode2.core\target\hotcode2.jar

 */
public class HotcodeTester {

    public static void start(Runnable r) {
        start(r, 3000);
    }

    public static void start(Runnable r, long interval) {
        new Thread(() -> {
            while (true) {
                try {
                    r.run();
                } catch (Throwable e) {
                    e.printStackTrace();
                }
                try {
                    Thread.sleep(interval);
                } catch (InterruptedException e) {
                }
            }
        }).start();
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}
