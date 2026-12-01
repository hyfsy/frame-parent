package io.github.hyfsy.frame.examples.service3.hot;

import java.lang.annotation.*;
import java.lang.reflect.AnnotatedType;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/*
-Dhotcode.verify=true -Dhotcode.verifyClassPattern=(.*)?examples(.*)?
-Dhotcode.verify=true -Dhotcode.verifyClassPattern=io.github.hyfsy(.*)?
-Dhotcode.testModel=true -Dhotcode.shieldStackTrace=false -Dhotcode.sysout.before=true -Dhotcode.log.console=true -Dhotcode.log.level=DEBUG -Dhotcode.dump=true -Dhotcode.base=C:\Users\\user\Desktop\test\project\frame-parent\frame-examples\frame-service3\target\classes -javaagent:C:\Users\\user\Desktop\test\ali\hotcode\hotcode2\hotcode2.core\target\hotcode2.jar
 */
public class HotTests {

    static AtomicInteger counter = new AtomicInteger();

    public static void main(String[] args) {
        HotcodeTester.start(HotTests::run, 5_000);
    }

    // @AnnR("abc")
    // @AnnR2(value = {
    //         // @AnnR("xxx"),
    //         // @AnnR("xxx2"),
    //         @AnnR("xxx33333")
    // })//, test = 111)
    // public static class C {
    public static class C {
    // public static class C implements A {
    //     A,
    //     B,
        // C,
        ;

        static {
            System.out.println(2);
        }

        // @Override
        // public void run() {
        //     System.out.println("C run");
        // }
        public String run2() {
            System.out.println("C run2");
            return "run2";
        }
    }

    // public static enum III {A,B,;}

    private static void run() {

        // System.out.println(III.class);
        // System.out.println(Arrays.toString(III.class.getEnumConstants()));
        // C c = new C();
        // String s = c.run2();
        // System.out.println(s);
        // c.print();
        Class<?> clazz = C.class;

        System.out.println(Arrays.toString(clazz.getEnumConstants()));

        // System.out.println(C.B);


        // AnnR[] annotationsByType = clazz.getAnnotationsByType(AnnR.class);
        // AnnR annR = annotationsByType[0];
        // System.out.println(annR.value());
        // System.out.println(annR);

        // AnnR2[] declaredAnnotationsByType = clazz.getDeclaredAnnotationsByType(AnnR2.class);
        // AnnR2 annR2 = declaredAnnotationsByType[0];
        // System.out.println(annR2.test());
        // System.out.println(annR2.test2());
        // System.out.println(Arrays.toString(annR2.value()));
        // System.out.println(annR2);

        // System.out.println("getAnnotationsByType: " + Arrays.toString(clazz.getAnnotationsByType(AnnR.class)));
        // System.out.println("getDeclaredAnnotationsByType: " + Arrays.toString(clazz.getDeclaredAnnotationsByType(AnnR.class)));
        // System.out.println("getDeclaredAnnotationsByType2: " + Arrays.toString(clazz.getDeclaredAnnotationsByType(AnnR2.class)));

        System.out.println("======================================================================");
    }

    private static void run3() {
        Class<? extends C> clazz = C.class;
        System.out.println("===============================" + counter.incrementAndGet() + "=======================================");
        System.out.println("clazz: " + clazz);

        System.out.println("getInterfaces: " + Arrays.toString(clazz.getInterfaces()));

        AnnotatedType annotatedSuperclass = clazz.getAnnotatedSuperclass();
        System.out.println("getAnnotatedSuperclass type: " + annotatedSuperclass.getType());
        System.out.println("getAnnotatedSuperclass anno: " + Arrays.toString(annotatedSuperclass.getDeclaredAnnotations()));
        AnnotatedType[] annotatedInterfaces = clazz.getAnnotatedInterfaces();
        System.out.println("getAnnotatedInterfaces type: " + Arrays.stream(annotatedInterfaces).map(AnnotatedType::getType).collect(Collectors.toList()));
        List<Annotation[]> collect = Arrays.stream(annotatedInterfaces).map(AnnotatedType::getDeclaredAnnotations).collect(Collectors.toList());
        List<String> collect1 = collect.stream().map(Arrays::toString).collect(Collectors.toList());
        System.out.println("getAnnotatedInterfaces anno: " + collect1);

        System.out.println("getDeclaredClasses: " + Arrays.toString(clazz.getDeclaredClasses()));
        System.out.println("getDeclaringClass: " + clazz.getDeclaringClass());
        System.out.println("getEnclosingClass: " + clazz.getEnclosingClass());
        System.out.println("getEnclosingMethod: " + clazz.getEnclosingMethod());
        System.out.println("getEnclosingConstructor: " + clazz.getEnclosingConstructor());

        System.out.println("desiredAssertionStatus: " + clazz.desiredAssertionStatus());
        System.out.println("isEnum: " + clazz.isEnum());
        System.out.println("isAnnotation: " + clazz.isAnnotation());
        System.out.println("getEnclosingConstructor: " + clazz.getEnclosingConstructor());
        System.out.println("getAnnotations: " + Arrays.toString(clazz.getAnnotations()));
        System.out.println("getDeclaredAnnotations: " + Arrays.toString(clazz.getDeclaredAnnotations()));
        System.out.println("getDeclaredAnnotationsByType: " + Arrays.toString(clazz.getDeclaredAnnotationsByType(AnnR.class)));
        System.out.println("getDeclaredAnnotationsByType2: " + Arrays.toString(clazz.getDeclaredAnnotationsByType(AnnR2.class)));
        System.out.println("getAnnotatedInterfaces: " + Arrays.toString(clazz.getAnnotatedInterfaces()));
        System.out.println("getAnnotatedSuperclass: " + clazz.getAnnotatedSuperclass());

        System.out.println("isInterface: " + clazz.isInterface());
        System.out.println("getModifiers: " + clazz.getModifiers());

        System.out.println("======================================================================");
    }

    private static <T> T cast(Object o, Class<T> clazz) {
        try {
            return clazz.cast(o);
        } catch (ClassCastException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static <T> Class<? extends T> asSubclass(Class<?> oriClass, Class<T> targetClass) {
        try {
            return oriClass.asSubclass(targetClass);
        } catch (ClassCastException e) {
            return null;
        }
    }

    public interface A {
        default void print() {
            System.out.println("A");
            // new Exception().printStackTrace();
        }
    }
    public abstract static class B implements A {

    }
    public interface A1 {
        void run();
    }
    public abstract static class B1 implements A1 {

    }
    public abstract static class B2 implements A1 {
        @Override
        public void run() {
            System.out.println("B2 run");
        }
    }
    public static class D extends B {

    }
    @Target({ElementType.TYPE, ElementType.FIELD, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.ANNOTATION_TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    public @interface Ann {
    }
    @Target({ElementType.TYPE, ElementType.FIELD, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.ANNOTATION_TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @Inherited
    public @interface Ann2 {
    }
    @Target({ElementType.TYPE, ElementType.FIELD, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.ANNOTATION_TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @Inherited
    @Repeatable(AnnR2.class)
    public @interface AnnR {
        String value() default "";
    }
    @Target({ElementType.TYPE, ElementType.FIELD, ElementType.METHOD, ElementType.CONSTRUCTOR, ElementType.ANNOTATION_TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @Inherited
    public @interface AnnR2 {
        AnnR[] value();
        // int test() default 1;
        // int test2() default 2;
    }
}
