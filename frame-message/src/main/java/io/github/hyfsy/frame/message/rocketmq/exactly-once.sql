-- https://help.aliyun.com/zh/apsaramq-for-rocketmq/cloud-message-queue-rocketmq-4-x-series/developer-reference/use-the-exactly-once-delivery-semantics-to-send-and-receive-messages
CREATE TABLE `transaction_record`
(
    `consumer_group` varchar(128) NOT NULL DEFAULT '',
    `message_id`     varchar(255) NOT NULL DEFAULT '',
    `topic_name`     varchar(255) NOT NULL DEFAULT '',
    `ctime`          bigint(20) NOT NULL,
    `queue_id`       int(11) NOT NULL,
    `offset`         bigint(20) NOT NULL,
    `broker_name`    varchar(255) NOT NULL DEFAULT '',
    `id`             bigint(20) NOT NULL AUTO_INCREMENT,
    PRIMARY KEY (`id`),
    UNIQUE KEY `message_id_unique_key` (`message_id`),
    KEY              `ctime_key` (`ctime`),
    KEY              `load_key` (`queue_id`,`broker_name`,`topic_name`,`ctime`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
