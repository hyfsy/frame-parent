package io.github.hyfsy.frame.examples.service3.hot;

import java.util.ArrayList;
import java.util.List;

/*
-Dhotcode.verify=true -Dhotcode.verifyClassPattern=(.*)?examples(.*)? -Dhotcode.shieldStackTrace=false -Dhotcode.sysout.before=true -Dhotcode.log.console=true -Dhotcode.log.level=DEBUG -Dhotcode.dump=true -Dhotcode.base=C:\Users\\user\Desktop\test\project\frame-parent\frame-examples\frame-service3\target\classes -javaagent:C:\Users\\user\Desktop\test\ali\hotcode\hotcode2\hotcode2.core\target\hotcode2.jar
 */
public class InterfaceTests {

    public static void main(String[] args) {
        HotcodeTester.start(InterfaceTests::run, 5_000);
    }

    // public static class C {
    //     public static class C extends B {
    //         public static class C extends B2 {
        public static class C implements A {
    //     public static class C implements A1 {
    //     public static class C extends B1 {

        // @Override
        // public void run() {
        //     System.out.println("C run");
        // }
        // public void run2() {
        //     System.out.println("C run");
        // }
    }

    private static void run() {
        C c = new C();
        c.run();
        // c.print();
        // D d = new D();
        // d.run();
    }

    public interface A {
        List<String> xxxxx = new ArrayList<>();
        // void run();
        default void run() {
            System.out.println("A");
            new Exception().printStackTrace();
        }
    }
}
