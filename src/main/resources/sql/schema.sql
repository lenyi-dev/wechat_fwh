CREATE DATABASE IF NOT EXISTS `wechat_assistant` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `wechat_assistant`;

DROP TABLE IF EXISTS `push_log`;
DROP TABLE IF EXISTS `reminder`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `openid` VARCHAR(64) NOT NULL COMMENT '微信openid',
  `nickname` VARCHAR(64) NOT NULL COMMENT '昵称',
  `city` VARCHAR(64) NOT NULL COMMENT '城市',
  `create_time` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE `reminder` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `content` VARCHAR(255) NOT NULL COMMENT '提醒内容',
  `remind_time` DATETIME NOT NULL COMMENT '提醒时间',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态 0未发送 1已发送',
  `create_time` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_remind_time` (`remind_time`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='提醒事项表';

CREATE TABLE `push_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `push_type` VARCHAR(64) NOT NULL COMMENT '推送类型',
  `push_content` TEXT COMMENT '推送内容',
  `push_time` DATETIME NOT NULL COMMENT '推送时间',
  `result` VARCHAR(255) NOT NULL COMMENT '推送结果',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_push_type` (`push_type`),
  KEY `idx_push_time` (`push_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推送日志表';
