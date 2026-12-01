create table t_message_exactly_once
(
    c_message_id         varchar(255) primary key,
    c_created_timestamp  timestamp,
    c_modified_timestamp timestamp,
    c_is_deleted         tinyint unsigned
);