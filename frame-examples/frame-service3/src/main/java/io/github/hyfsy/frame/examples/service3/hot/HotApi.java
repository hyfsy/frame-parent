package io.github.hyfsy.frame.examples.service3.hot;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/*
http://localhost:8085/hot
-Dhotcode.shieldStackTrace=false -Dhotcode.remote=http://localhost:8027 -Dhotcode.sysout.before=true -Dhotcode.log.console=true -Dhotcode.log.level=DEBUG -Dhotcode.dump=true -Dhotcode.base=C:\Users\\user\Desktop\test\project\frame-parent\frame-examples\frame-service3\target\classes -javaagent:C:\Users\\user\Desktop\test\ali\hotcode\hotcode2\hotcode2.core\target\hotcode2.jar
java -jar -Dhotcode.sysout.before=true -Dhotcode.log.console=true -Dhotcode.log.level=DEBUG -Dhotcode.dump=true -Dhotcode.remote=http://localhost:8027 -javaagent:C:\Users\\user\Desktop\test\ali\hotcode\hotcode2\hotcode2.core\target\hotcode2.jar C:\Users\\user\Desktop\test\project\frame-parent\frame-examples\frame-service3\target\frame-service3-1.0.0-SNAPSHOT.jar
java -jar C:\Users\\user\Desktop\test\ali\hotcode\hotcode2\hotcode2.core\target\hotcode2.jar C:\Users\\user\Desktop\test\project\frame-parent 8027
java -jar C:\\Users\\user\\Desktop\\test\\ali\\hotcode\\hotcode2\\hotcode2.core\\target\\hotcode2.jar C:\\Users\\user\\Desktop\\test\\project\\frame-parent 8027
 */
@RestController
@RequestMapping("/hot")
public class HotApi { // <STR>

    // private static String s = "S";
    // private String s2 = "1";

    @RequestMapping
    public void hot() {
        System.out.println(1);

        // new Exception().printStackTrace();

        // System.out.println(Arrays.toString(getClass().getInterfaces()));
        // System.out.println(s);
        // System.out.println(s2);
        // invoke();

        // ArrayList<Integer> arrayList = new ArrayList<Integer>() {
        //     {add(1);add(2);}
        // };
        // ArrayList<Integer> arrayList2 = new ArrayList<Integer>() {
        //     {add(1);}
        // };
        // System.out.println(arrayList);
        // System.out.println(arrayList.getClass().getName());
        // System.out.println(arrayList2);
        // System.out.println(arrayList2.getClass().getName());

        // List<Object> collect = arrayList.stream()
        //         // .filter(a -> a > 1) //
        //         // .map(String::valueOf) //
        //         .collect(Collectors.toList());
        // System.out.println(collect);
        // System.out.println(collect.getClass().getName());

        // System.out.println(Arrays.toString(getClass().getTypeParameters()));

        // System.out.println(getGeneric(String.class, "xxx"));
        // int generic = getGeneric(Integer.class, 2);
        // System.out.println(generic);
        // System.out.println((Integer) getGeneric2(1));
        // HashMap<String, String> map = new HashMap<>();
        // map.put("k", "v");
        // System.out.println((Object) getGeneric3(map));

    }

    // static {
    //     System.out.println(1);
    //     System.out.println(2);
    // }

    // private void invoke() {
    //     System.out.println(1);
    // }

    private <T> T getGeneric(Class<T> klass, Object o) {
        return klass.cast(o);
    }

    private <T> T getGeneric2(Object o) {
        return (T) o;
    }

    private <T> T getGeneric3(Map<String, String> o) {
        o.forEach((k, v) -> {
            System.out.println(k + " - " + v);
        });
        for (Map.Entry<String, String> entry : o.entrySet()) {
            String k = entry.getKey();
            String v = entry.getValue();
            System.out.println(k + " - " + v);
        }
        return (T) o;
    }
}
