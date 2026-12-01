// package io.github.hyfsy.frame.examples.service.test;
//
// import lombok.Data;
// import org.redisson.Redisson;
// import org.redisson.RedissonReactive;
// import org.redisson.RedissonRx;
// import org.redisson.api.*;
// import org.redisson.client.codec.Codec;
// import org.redisson.codec.JsonJacksonCodec;
// import org.redisson.config.Config;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.dao.DataAccessException;
// import org.springframework.data.redis.connection.*;
// import org.springframework.data.redis.core.RedisCallback;
// import org.springframework.data.redis.core.RedisTemplate;
// import org.springframework.data.redis.serializer.RedisSerializer;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.bind.annotation.RestController;
//
// import javax.annotation.Resource;
// import java.time.Duration;
// import java.util.concurrent.TimeUnit;
// import java.util.function.Function;
//
// @Configuration
// public class RedisTests {
//
//     @RestController
//     @RequestMapping("/redis")
//     public static class RedisApi {
//         @Resource
//         private RedisTemplate<String, Object> redisTemplate;
//         @RequestMapping("/get")
//         public Object get(@RequestParam String key) {
//             // return redisTemplate.opsForValue().get(key);
//             Object execute = redisTemplate.execute(new RedisCallback<Object>() {
//                 @Override
//                 public Object doInRedis(RedisConnection connection) throws DataAccessException {
//                     return connection.execute("GET", new byte[][]{key.getBytes()});
//                 }
//             });
//             System.out.println(execute);
//             return execute;
//         }
//
//         @RequestMapping("/set")
//         public void set(@RequestParam String key) {
//             Response response = new Response();
//             response.setId(System.currentTimeMillis());
//             redisTemplate.opsForValue().set(key, response, Duration.ofMillis(60000));
//         }
//     }
//
//     @RestController
//     @RequestMapping("/redisson")
//     public static class RedissonApi {
//         @Resource
//         private RedissonClient redissonClient;
//         @Resource
//         private RedissonRxClient redissonRxClient;
//         @Resource
//         private RedissonReactiveClient redissonReactiveClient;
//         @RequestMapping("/get")
//         public Object get(@RequestParam String key) {
//             return redissonClient.getBucket(key, new JsonJacksonCodec()).get();
//             // return redissonRxClient.getBucket(key, new JsonJacksonCodec()).get().blockingGet();
//             // return redissonReactiveClient.getBucket(key, new JsonJacksonCodec()).get().block();
//         }
//
//         @RequestMapping("/set")
//         public void set(@RequestParam String key) {
//             Response response = new Response();
//             response.setId(System.currentTimeMillis());
//             redissonClient.getBucket(key, new JsonJacksonCodec()).set(response, 60000000L, TimeUnit.MILLISECONDS);
//             // redissonRxClient.getBucket(key, new JsonJacksonCodec()).set(response, 60000000L, TimeUnit.MILLISECONDS).blockingGet();
//             // redissonReactiveClient.getBucket(key, new JsonJacksonCodec()).set(response, 60000000L, TimeUnit.MILLISECONDS).block();
//         }
//     }
//
//     @Configuration
//     public static class RedisConfiguration {
//
//         @Bean
//         public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
//             RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
//             redisTemplate.setConnectionFactory(redisConnectionFactory);
//             redisTemplate.setKeySerializer(RedisSerializer.string());
//             redisTemplate.setHashKeySerializer(RedisSerializer.string());
//             redisTemplate.setValueSerializer(RedisSerializer.json());
//             redisTemplate.setHashValueSerializer(RedisSerializer.json());
//             return redisTemplate;
//         }
//
//         @Bean
//         public RedissonClient redissonClient(@Value("${spring.redis.host:localhost}") String host,
//                                              @Value("${spring.redis.port:6379}") String port,
//                                              @Value("${spring.redis.password:}") String password,
//                                             @Value("${spring.redis.database:0}") Integer database
//                 // ,@Value("${spring.redis.timeout:3000}") Integer timeout
//         ) {
//             return create(host, port, password, database, Redisson::create);
//         }
//
//         @Bean
//         public RedissonRxClient redissonRx(@Value("${spring.redis.host:localhost}") String host,
//                                            @Value("${spring.redis.port:6379}") String port,
//                                            @Value("${spring.redis.password:}") String password,
//                                            @Value("${spring.redis.database:0}") Integer database
//                                            // ,@Value("${spring.redis.timeout:3000}") Integer timeout
//         ) {
//             return create(host, port, password, database, Redisson::createRx);
//         }
//
//         @Bean
//         public RedissonReactiveClient redissonReactive(@Value("${spring.redis.host:localhost}") String host,
//                                                        @Value("${spring.redis.port:6379}") String port,
//                                                        @Value("${spring.redis.password:}") String password,
//                                                        @Value("${spring.redis.database:0}") Integer database
//                                                        // ,@Value("${spring.redis.timeout:3000}") Integer timeout
//         ) {
//             return create(host, port, password, database, Redisson::createReactive);
//         }
//
//         private <T> T create(@Value("${spring.redis.host:localhost}") String host,
//                                              @Value("${spring.redis.port:6379}") String port,
//                                              @Value("${spring.redis.password:}") String password,
//                                              @Value("${spring.redis.database:0}") Integer database
//                                              // ,@Value("${spring.redis.timeout:3000}") Integer timeout
//                             , Function<Config, T> factory
//         ) {
//             Config config = new Config();
//             config.useSingleServer()
//                     .setAddress("redis://" + host + ":" + port)
//                     .setPassword(null)
//                     .setDatabase(database)
//                     .setTimeout(3000);
//             return factory.apply(config);
//         }
//     }
//
//     @Data
//     public static class Response {
//         private Long id;
//     }
// }
