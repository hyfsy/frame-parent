// package io.github.hyfsy.frame.examples.service.db;
//
// import io.github.hyfsy.frame.examples.service.db.mapper.TestMapper;
// import org.mybatis.spring.annotation.MapperScan;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.CommandLineRunner;
// import org.springframework.stereotype.Component;
//
// import javax.annotation.Resource;
// import java.util.List;
//
// @Component
// @MapperScan("io.github.hyfsy.frame.examples.service.db.mapper")
// public class MapperService implements CommandLineRunner {
//
//     @Autowired(required = false)
//     private TestMapper testMapper;
//
//     @Override
//     public void run(String... args) throws Exception {
//         if (testMapper == null) {
//             return;
//         }
//         List<TestMapper.Test> tests = testMapper.selectList(null);
//         System.out.println("======================");
//         System.out.println("======================");
//         System.out.println("======================");
//         System.out.println("======================");
//         System.out.println("======================");
//         System.out.println(tests);
//     }
// }
