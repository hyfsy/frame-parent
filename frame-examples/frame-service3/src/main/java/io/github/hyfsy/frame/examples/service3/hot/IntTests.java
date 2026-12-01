package io.github.hyfsy.frame.examples.service3.hot;

public class IntTests {

    public static void main(String[] args) {
        D d = new D();
        d.invoke();
    }

    public static class E implements A {
        @Override
        public void invoke() {
            A.super.invoke();
            // this.invoke();
        }
    }

    public static class D extends C implements A, B {

        @Override
        public void invoke() {
            super.invoke();
            // A.super.invoke();
        }
    }

    public static class C implements A, B {

        @Override
        public void invoke() {
            System.out.println("C");
        }

        // @Override
        public void invoke2() {

        }
    }

    public interface A {
        default void invoke() {
            System.out.println("A");
        }
        // void invoke2();
    }
    public interface B {
        default void invoke() {
            System.out.println("B");
        }
    }
}
