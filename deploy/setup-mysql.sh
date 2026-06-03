#!/bin/bash
# ==========================================
# MySQL 初始化脚本（Ubuntu 24.04）
# ==========================================

echo ">>> 安装 MySQL..."
sudo apt update
sudo apt install -y mysql-server
sudo systemctl start mysql
sudo systemctl enable mysql

echo ">>> 创建数据库和用户..."
sudo mysql << SQL
CREATE DATABASE IF NOT EXISTS wechat_assistant
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'wechat'@'localhost'
  IDENTIFIED BY 'WeChat@2026';

GRANT ALL PRIVILEGES ON wechat_assistant.* TO 'wechat'@'localhost';
FLUSH PRIVILEGES;
SQL

echo ">>> 导入建表 SQL..."
sudo mysql wechat_assistant < /home/ubuntu/wechat-assistant/schema.sql

echo ">>> 验证表..."
mysql -u wechat -pWeChat@2026 wechat_assistant -e "SHOW TABLES;"

echo ">>> 数据库初始化完成！"
