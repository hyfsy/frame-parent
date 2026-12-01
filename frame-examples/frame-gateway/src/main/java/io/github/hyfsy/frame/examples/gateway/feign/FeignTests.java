//
// package io.github.hyfsy.frame.examples.gateway.feign;
//
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.cloud.openfeign.EnableFeignClients;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
//
// @EnableFeignClients("io.github.hyfsy.frame.examples.gateway.feign")
// @RestController
// @RequestMapping("/feign")
// public class FeignTests {
//
//     @Autowired(required = false)
//     private FeignClient feignClient;
//
//     @GetMapping
//     public void feign() throws Exception {
//         // feignClient.send1();
//         feignClient.feignSend();
//     }
//
//     @GetMapping("/feign/send")
//     public void feignSend() throws InterruptedException {
//         // System.out.println("/feign/send2 -> target [" + RouteContext.get().getRouteData() + "]");
//         // Thread.sleep(1000000L);
//     }
//
//     @GetMapping("/sleep")
//     public void sleep() throws InterruptedException {
//         Thread.sleep(1000000L);
//     }
// }
