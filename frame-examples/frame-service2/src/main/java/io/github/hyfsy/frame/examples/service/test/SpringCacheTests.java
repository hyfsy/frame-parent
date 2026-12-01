// package io.github.hyfsy.frame.examples.service.test;
//
// import org.springframework.cache.Cache;
// import org.springframework.cache.CacheManager;
// import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
//
// import javax.annotation.Resource;
// import java.util.concurrent.Callable;
//
// @Configuration
// public class SpringCacheTests {
//
//     @Bean
//     public CacheManager cacheManager() {
//         return new ConcurrentMapCacheManager("A");
//     }
//
//     @RestController
//     @RequestMapping("/spring")
//     public static class CacheApi {
//
//         @Resource
//         private CacheManager cacheManager;
//
//         @GetMapping
//         public void testCache() {
//             Cache cache = cacheManager.getCache("A");
//             String s1 = "1";
//             cache.put(s1, "1");
//             byte[] b2 = new byte[]{2};
//             cache.put(b2, "2");
//             char[] c3 = new char[]{'3'};
//             cache.put(c3, "3");
//             Object o4 = new Object();
//             cache.put(o4, "4");
//
//             Cache.ValueWrapper r1 = cache.get(s1);
//             String r2 = cache.get(b2, String.class);
//             String r3 = cache.get(c3, String.class);
//             String r4 = cache.get(o4, String.class);
//             String r5 = cache.get("5", new Callable<String>() {
//                 @Override
//                 public String call() throws Exception {
//                     return "5";
//                 }
//             });
//             cache.evict(b2);
//             cache.putIfAbsent("6", "6");
//
//             System.out.println();
//         }
//
//     }
// }
