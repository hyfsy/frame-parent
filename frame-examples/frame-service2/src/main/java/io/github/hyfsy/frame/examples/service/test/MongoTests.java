// package io.github.hyfsy.frame.examples.service.test;
//
// import javax.annotation.Resource;
//
// import com.hyf.hotrefresh.common.util.IOUtils;
// import com.mongodb.ExplainVerbosity;
// import com.mongodb.MongoNamespace;
// import com.mongodb.client.gridfs.model.GridFSFile;
// import com.mongodb.operation.AsyncReadOperation;
// import com.mongodb.operation.FindOperation;
// import com.mongodb.operation.ReadOperation;
// import org.bson.BsonReader;
// import org.bson.codecs.Codec;
// import org.bson.codecs.Decoder;
// import org.bson.codecs.DecoderContext;
// import org.bson.types.ObjectId;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.data.annotation.Id;
// import org.springframework.data.mongodb.core.MongoTemplate;
// import org.springframework.data.mongodb.core.mapping.Field;
// import org.springframework.data.mongodb.core.query.Criteria;
// import org.springframework.data.mongodb.core.query.Query;
// import org.springframework.data.mongodb.gridfs.GridFsResource;
// import org.springframework.data.mongodb.gridfs.GridFsTemplate;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
//
// import com.alibaba.fastjson.JSON;
//
// import lombok.Data;
//
// import java.io.ByteArrayInputStream;
// import java.io.IOException;
// import java.util.List;
//
// @Configuration
// public class MongoTests {
//
//     @RestController
//     @RequestMapping("/mongo")
//     public static class MongoApi {
//         @Resource
//         private MongoTemplate mongoTemplate;
//         @Resource
//         private GridFsTemplate gridFsTemplate;
//         @RequestMapping("/send")
//         public void send() throws IOException {
//             Response response = new Response();
//             // response.set_id(System.currentTimeMillis());
//             response.setTime(System.currentTimeMillis());
//             Response demo1 = mongoTemplate.insert(response, "demo");
//             System.out.println(demo1);
//             Response demo = mongoTemplate.findById(new ObjectId(response.get_id()), Response.class, "demo");
//             System.out.println(demo);
//             List<Response> responses = mongoTemplate.find(Query.query(Criteria.where("_id").is(response.get_id())), Response.class, "demo");
//             System.out.println(responses);
//             byte[] jsonBytes = JSON.toJSONBytes(demo);
//             ObjectId objectId = gridFsTemplate.store(new ByteArrayInputStream(jsonBytes), "response.json", "application/json");
//             System.out.println(objectId.toString());
//             GridFSFile gridFSFile = gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(objectId)));
//             System.out.println(gridFSFile);
//             if (gridFSFile != null) {
//                 GridFsResource resource = gridFsTemplate.getResource(gridFSFile);
//                 String json = IOUtils.readAsString(resource.getInputStream());
//                 Response response1 = JSON.parseObject(json, Response.class);
//                 System.out.println(response1);
//             }
//         }
//
//         @Data
//         public static class Response {
//             private String _id;
//             private Long time;
//         }
//     }
//
//     @Configuration
//     public static class MongoConfiguration {
//
//         // @Bean
//         // public MongoTemplate<String, Object> mongoTemplate(RedisConnectionFactory redisConnectionFactory) {
//         //     RedisTemplate<String, Object> redisTemplate = new RedisTemplat e<>();
//         //     redisTemplate.setConnectionFactory(redisConnectionFactory);
//         //     redisTemplate.setKeySerializer(RedisSerializer.string());
//         //     redisTemplate.setHashKeySerializer(RedisSerializer.string());
//         //     redisTemplate.setValueSerializer(RedisSerializer.json());
//         //     redisTemplate.setHashValueSerializer(RedisSerializer.json());
//         //     return redisTemplate;
//         // }
//     }
// }
