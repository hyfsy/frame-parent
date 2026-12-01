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
// import org.springframework.stereotype.Component;
//
// import com.alibaba.csp.ahas.switchcenter.anotation.Switch;
// import com.taobao.csp.switchcenter.annotation.AppSwitch;
// import com.taobao.csp.switchcenter.annotation.NameSpace;
//
// import lombok.Data;
//
// /**
//  * curl http://localhost:8080/switch
//  *
//  * <pre>
//  *
//  * application.properties >>
//  * spring.application.name: demo-service
//  * spring.cloud.nacos.discovery.metadata.tag: gray
//  *
//  * switch.yaml >>
//  * demo-service: # 应用名
//  *   global: # 标签名
//  *     test.gray: false # 命名空间.字段名
//  *     test.list:
//  *       - a
//  *     test.map:
//  *       a: a11
//  *     # @Value 和 @ConfigurationProperties 无法指定命名空间，默认为全类名
//  *     io.github.hyfsy.frame.examples.service.swh.TestSwitch.sv: true
//  *     io.github.hyfsy.frame.examples.service.swh.TestSwitch$Prop.i: 1
//  *     io.github.hyfsy.frame.examples.service.swh.TestSwitch$Prop.s: "\"abc\""
//  *   gray:
//  *     test.gray: true
//  * </pre>
//  */
// @NameSpace(nameSpace = "test")
// @Switch
// public class TestSwitch {
//
//     @AppSwitch(des = "测试配置")
//     public static boolean gray = false;
//
//     @AppSwitch(des = "list测试配置")
//     public static List<Object> list = new ArrayList<>();
//
//     @AppSwitch(des = "map测试配置", callback = TestSwitchCallback.class)
//     public static Map<String, Object> map = new HashMap<>();
//
//     @Value("${springValue:}")
//     public String sv;
//
//     @Autowired
//     public Prop sp;
//
//     @Data
//     @Component
//     @ConfigurationProperties("test2")
//     public static class Prop {
//         private int i;
//         private String s;
//     }
// }
