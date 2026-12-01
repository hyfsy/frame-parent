create table t_message_transaction
(
    c_id                 bigint unsigned primary key auto_increment,
    c_type               varchar(255),
    c_content            longtext,
    c_content_type       varchar(255),
    c_headers            text,
    c_status             int,
    c_ex                 text,
    c_service            varchar(50),
    c_retry_time         int,
    c_send_type          int,
    c_ext                text,
    c_trace_id           bigint,
    c_creator_id         bigint unsigned,
    c_created_timestamp  timestamp,
    c_modifier_id        bigint unsigned,
    c_modified_timestamp timestamp,
    c_revision           int unsigned,
    c_is_deleted         tinyint unsigned
);