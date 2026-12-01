//
// package io.github.hyfsy.frame.examples.service.feign;
//
// import io.github.hyfsy.frame.core.route.RouteContext;
// import io.github.hyfsy.frame.core.util.ApplicationContextUtil;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.cloud.openfeign.EnableFeignClients;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.*;
// import org.springframework.web.client.RestTemplate;
//
// @EnableFeignClients("io.github.hyfsy.frame.examples.service.feign")
// @RestController
// @RequestMapping("/feign")
// public class FeignTests {
//
//     @Autowired(required = false)
//     private FeignClient feignClient;
//
//     @GetMapping("/baffle")
//     public void baffle() throws Throwable {
//         RestTemplate restTemplate = ApplicationContextUtil.getBean(RestTemplate.class);
//         FeignClient.Response response1 = restTemplate.postForObject("http://www.baidu.com/api/v4/test/resttemplate1", new FeignClient.Request("1"), FeignClient.Response.class);
//         System.out.println(response1);
//         ResponseEntity<FeignClient.Response> responseEntity = restTemplate.postForEntity("http://www.baidu.com/api/v4/test/resttemplate2", new FeignClient.Request("1"), FeignClient.Response.class);
//         System.out.println(responseEntity);
//
//         System.out.println();
//
//         // feignClient.send1();
//         // feignClient.feignSend();
//         FeignClient.Response response = feignClient.feignSendContent(new FeignClient.Request(String.valueOf(System.currentTimeMillis())));
//         System.out.println(response);
//     }
//
//     @GetMapping
//     public void feign() throws Throwable {
//         feignClient.send1();
//         feignClient.feignSend();
//     }
//
//     @GetMapping("/send")
//     public void feignSend() throws Throwable {
//         System.out.println("/feign/send2 -> target [" + RouteContext.get().getRouteData() + "]");
//         // Thread.sleep(1000000L);
//     }
//
//     @PostMapping("/send/content")
//     public FeignClient.Response feignSendContent(@RequestBody FeignClient.Request request) throws Throwable {
//         return new FeignClient.Response(request.getId(), request.getId());
//     }
//
//     @GetMapping("/sleep")
//     public void sleep() throws InterruptedException {
//         Thread.sleep(1000000L);
//     }
// }
