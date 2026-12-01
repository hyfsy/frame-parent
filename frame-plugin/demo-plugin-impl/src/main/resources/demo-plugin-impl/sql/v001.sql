----check----


-- 数据是否存在
-- SELECT COUNT(*) FROM t_test WHERE c_id = 1;
-- 表是否存在
-- SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'test' and TABLE_NAME = 't_test';
-- 列是否存在
-- SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'test' and TABLE_NAME = 't_test' and COLUMN_NAME = 'c_id';
-- 列类型匹配
-- SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'test' and TABLE_NAME = 't_test' and COLUMN_NAME = 'c_id' and DATA_TYPE = 'bigint';

/* AUTO_DIALECT_TRANSLATE */select count(*) from t_test where c_id = 0;

---mysql---
select count(*) from t_test where c_id = 1;


----sql----
insert into t_test (c_id) values (0);

---mysql---

insert into t_test (c_id) values (1);

---oracle---
insert into t_test (c_id) values (1);
