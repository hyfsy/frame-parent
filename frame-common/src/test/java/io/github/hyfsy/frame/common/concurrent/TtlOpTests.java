
package io.github.hyfsy.frame.common.concurrent;

public class TtlOpTests {

    // -javaagent:D:\0workspace\env\.m2\com\alibaba\transmittable-thread-local\2.14.4\transmittable-thread-local-2.14.4.jar
    public static void main(String[] args) throws InterruptedException {
        System.out.println(TtlOp.enabled());

        Baggage baggage = Baggage.get();

        // put();
        //
        // print();

        task(() -> {

            print();
            sleep();
            put();
            task(() -> print());
        });

        task(() -> {

            sleep();
            sleep();
            print();
            put();
            task(() -> print());

            String export = export();
            task(() -> {
                importX(export);
                print();
            });
        });

        Thread.currentThread().join();
    }

    public static Thread task(Runnable r) {
        Thread thread = new Thread(r);
        thread.start();
        return thread;
    }

    public static void put() {
        String s = String.valueOf(System.currentTimeMillis());
        Baggage.putUserData("ud", "ud=" + s);
        Baggage.putUserData("ud2", s);
        // Baggage.putAttribute("attr", "attr=" + s);
        Baggage.putAttachment("attach", "attach=" + s);
    }

    public static void print() {
        System.out.println(Baggage.getUserData("ud")
            // + " | " + Baggage.getAttribute("attr")
            + " | " + Baggage.getAttachment("attach"));
        System.out.println("exportUserData: " + export());
    }

    public static String export() {
        return Baggage.exportUserData();
    }

    public static void importX(String data) {
        Baggage.importUserData(data);
    }

    public static void sleep() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
