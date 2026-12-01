// package io.github.hyfsy.frame.examples.service.rest;
//
// import io.github.hyfsy.frame.api.RequestParamBody;
// import io.github.hyfsy.frame.examples.service.Api;
// import io.github.hyfsy.frame.examples.service.db.mapper.TestMapper;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
//
// import java.util.List;
//
// @RestController
// @RequestMapping("/send/mapper")
// public class MapperApi {
//
//     @Autowired(required = false)
//     private TestMapper testMapper;
//
//     @RequestMapping("/mapper")
//     public List<TestMapper.Test> testMapper(@RequestParamBody Api.A a) {
//         TestMapper.Test test = new TestMapper.Test();
//         test.setId(System.currentTimeMillis());
//         test.setRevision(1);
//         testMapper.insert(test);
//         return testMapper.findAll_AlreadyExist();
//     }
// }
