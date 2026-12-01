//
// package io.github.hyfsy.frame.examples.service.feign;
//
// import lombok.AllArgsConstructor;
// import lombok.Data;
// import lombok.NoArgsConstructor;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PostMapping;
//
// @org.springframework.cloud.openfeign.FeignClient("demo-service")
// public interface FeignClient {
//
//     @GetMapping("/feign/1")
//     void send1();
//
//     @GetMapping("/feign/send")
//     void feignSend();
//
//     @PostMapping("/feign/send/content")
//     Response feignSendContent(Request request);
//
//     @Data
//     @NoArgsConstructor
//     @AllArgsConstructor
//     public static class Request {
//         private String id;
//     }
//
//     @Data
//     @NoArgsConstructor
//     @AllArgsConstructor
//     public static class Response {
//         private String id;
//         private String name;
//     }
// }
