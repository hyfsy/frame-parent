create table t_api_change_detection
(
    c_id            varchar(255) comment 'api唯一id值',
    c_api_id        int comment '@ApiExceptionHandler注解id值',
    c_method        varchar(255) comment '方法',
    c_uri           varchar(255) comment 'uri路径',
    c_service       varchar(255) comment '所属服务',
    c_content       varchar(255) comment 'api内容值',
    c_created_date  datetime comment '新增时间',
    c_modified_date datetime comment '变更时间',
    c_revision      int comment 'api版本变更值',
    c_deleted       int comment '是否删除',
    primary key (c_id)
);