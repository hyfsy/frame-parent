//
// package io.github.hyfsy.frame.examples.service.swh;
//
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
//
// @RestController
// public class TestSwitchApi {
//
//     @Autowired
//     private TestSwitch swh;
//
//     @RequestMapping("/switch")
//     public String testSwitch() {
//         String rtn = String.format("gray: %s\nlist: %s\nmap: %s \nspringValue: %s\nspringProperties: %s\n",
//             TestSwitch.gray, TestSwitch.list, TestSwitch.map, swh.sv, swh.sp);
//         return rtn;
//     }
// }
