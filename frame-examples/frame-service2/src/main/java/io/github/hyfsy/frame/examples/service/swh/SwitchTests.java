//
// package io.github.hyfsy.frame.examples.service.swh;
//
// import java.util.ArrayList;
// import java.util.HashMap;
// import java.util.List;
// import java.util.Map;
//
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.boot.context.properties.ConfigurationProperties;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.stereotype.Component;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
//
// import com.alibaba.csp.ahas.switchcenter.anotation.Switch;
// import com.alibaba.csp.ahas.switchcenter.anotation.SwitchListener;
// import com.taobao.csp.switchcenter.annotation.AppSwitch;
// import com.taobao.csp.switchcenter.annotation.NameSpace;
// import com.taobao.csp.switchcenter.core.Listener;
// import com.taobao.csp.switchcenter.core.SwitchCallback;
//
// import lombok.Data;
//
// @Configuration
// public class SwitchTests {
//
//     @NameSpace(nameSpace = "test")
//     @Switch
//     public static class TestSwitch {
//
//         @AppSwitch(des = "测试配置")
//         public static boolean gray = false;
//
//         @AppSwitch(des = "list测试配置")
//         public static List<Object> list = new ArrayList<>();
//
//         @AppSwitch(des = "map测试配置", callback = TestSwitchCallback.class)
//         public static Map<String, Object> map = new HashMap<>();
//
//         @Value("${springValue:}")
//         public String sv;
//
//         @Autowired
//         public Prop sp;
//
//     }
//
//     @Data
//     @Component
//     @ConfigurationProperties("test-prop")
//     public static class Prop {
//         private int i;
//         private String s;
//     }
//
//     @RestController
//     public static class TestSwitchApi {
//
//         @Autowired
//         private TestSwitch swh;
//
//         @RequestMapping("/switch")
//         public String testSwitch() {
//             String rtn = String.format("gray: %s\nlist: %s\nmap: %s \nspringValue: %s\nspringProperties: %s\n",
//                 TestSwitch.gray, TestSwitch.list, TestSwitch.map, swh.sv, swh.sp);
//             return rtn;
//         }
//     }
//
//     public static class TestSwitchCallback implements SwitchCallback<Void> {
//         // no return value
//         @Override
//         public Void excute(String nameSpace, String name, String value) {
//             // use config to do something, ie: change log levels
//             return null;
//         }
//     }
//
//     @SwitchListener
//     public static class TestSwitchListener implements Listener {
//         @Override
//         public void valueChange(String appName, String nameSpace, String name, String value) {
//             // receive modify notification, use for audit
//             System.out.printf("valueChange %s-%s-%s-%s%n", appName, nameSpace, name, value);
//         }
//     }
// }
