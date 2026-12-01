// package io.github.hyfsy.frame.examples.service.db.mapper;
//
// import java.util.List;
//
// import org.apache.ibatis.annotations.Mapper;
// import org.apache.ibatis.annotations.Select;
//
// import com.baomidou.mybatisplus.annotation.TableField;
// import com.baomidou.mybatisplus.annotation.TableId;
// import com.baomidou.mybatisplus.annotation.TableName;
// import com.baomidou.mybatisplus.core.mapper.BaseMapper;
//
// @Mapper
// public interface TestMapper extends BaseMapper<TestMapper.Test> {
//
//     @Select("select c_id as id, c_revision as revision from test.t_test")
//     public List<Test> findAll_AlreadyExist();
//
//     public List<Test> findAll_Xml();
//     public List<Test> findAll_Xml1();
//
//     // @Select("select c_id, c_revision from t_test")
//     // public List<Test> findAll_New();
//
//     @TableName("t_test")
//     public static class Test {
//
//         @TableId("c_id")
//         private Long id;
//         @TableField("c_revision")
//         private Integer revision;
//
//         public Long getId() {
//             return id;
//         }
//
//         public void setId(Long id) {
//             this.id = id;
//         }
//
//         public Integer getRevision() {
//             return revision;
//         }
//
//         public void setRevision(Integer revision) {
//             this.revision = revision;
//         }
//     }
//
// }
