-- H2 兼容的建表语句（用于测试环境）
DROP TABLE IF EXISTS `push_log`;
DROP TABLE IF EXISTS `reminder`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `openid` VARCHAR(64) NOT NULL,
  `nickname` VARCHAR(64) NOT NULL,
  `city` VARCHAR(64) NOT NULL,
  `create_time` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`)
);

CREATE TABLE `reminder` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `content` VARCHAR(255) NOT NULL,
  `remind_time` DATETIME NOT NULL,
  `status` TINYINT NOT NULL DEFAULT 0,
  `create_time` DATETIME NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_reminder_user_id` (`user_id`),
  KEY `idx_reminder_remind_time` (`remind_time`),
  KEY `idx_reminder_status` (`status`)
);

CREATE TABLE `push_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `push_type` VARCHAR(64) NOT NULL,
  `push_content` TEXT,
  `push_time` DATETIME NOT NULL,
  `result` VARCHAR(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_pushlog_user_id` (`user_id`),
  KEY `idx_pushlog_push_type` (`push_type`),
  KEY `idx_pushlog_push_time` (`push_time`)
);
