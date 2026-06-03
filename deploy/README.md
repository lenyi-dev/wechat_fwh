# 微信公众号智能早报助手 — 部署指南

## 一、准备工作

你需要：

- 腾讯云服务器（CentOS 7+ / Ubuntu 18+）
- 服务器有公网 IP
- 服务器已经**ICP 备案**（微信公众号要求）
- 如果使用域名，需要解析到服务器 IP

## 二、上传文件到服务器

```bash
# 在本地执行（Windows 可用 PowerShell 或 Git Bash）
scp target/wechat-briefing-assistant-1.0.0.jar root@你的服务器IP:/opt/
scp src/main/resources/sql/schema.sql root@你的服务器IP:/opt/
```

## 三、服务器操作

SSH 登录服务器后，按顺序执行：

### 1. 安装 Java 和 MySQL

```bash
# CentOS
yum install -y java-1.8.0-openjdk mysql-server nginx

# Ubuntu
apt update && apt install -y openjdk-8-jdk mysql-server nginx
```

### 2. 启动 MySQL 并创建数据库

```bash
systemctl enable mysqld && systemctl start mysqld

# 登录 MySQL 建库建表
mysql -u root -p

CREATE DATABASE IF NOT EXISTS wechat_assistant DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE wechat_assistant;
SOURCE /opt/schema.sql;
exit;
```

### 3. 配置环境变量

```bash
# 创建环境变量文件
cat > /opt/env.sh << 'EOF'
export MYSQL_HOST=127.0.0.1
export MYSQL_PORT=3306
export MYSQL_DATABASE=wechat_assistant
export MYSQL_USERNAME=root
export MYSQL_PASSWORD=你的MySQL密码
export WECHAT_APP_ID=wxeced9277dcb139a6
export WECHAT_APP_SECRET=13eae3eb250c81f51d2fce0810820095
export WECHAT_TOKEN=wechat-token
export WEATHER_API_KEY=kt54e69dkx.re.qweatherapi.com
export OPENAI_ENABLED=false
EOF
```

### 4. 启动应用

```bash
source /opt/env.sh
nohup java -Xms256m -Xmx512m -jar /opt/wechat-briefing-assistant-1.0.0.jar --spring.profiles.active=prod > /opt/app.log 2>&1 &

# 检查日志
tail -f /opt/app.log
```

看到 `Started WechatAssistantApplication` 表示启动成功。

### 5. 配置 Nginx（让微信能访问 80 端口）

```bash
cat > /etc/nginx/conf.d/wechat.conf << 'EOF'
server {
    listen 80;
    server_name _;
    location /wechat/callback {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
EOF

nginx -t && systemctl reload nginx
```

## 四、微信后台配置

1. 登录 https://mp.weixin.qq.com/
2. 左侧「开发」→「基本配置」→「服务器配置」
3. 点击「修改配置」：

```
URL:        http://你的服务器IP/wechat/callback
Token:      wechat-token
EncodingAESKey: 点击「随机生成」
消息加解密方式:   选择「明文模式」
```

4. 点击「提交」，微信会验证你的服务器

## 五、日常使用

### 公众号操作指令

用户关注公众号后，发送以下消息：

| 指令 | 示例 | 说明 |
|------|------|------|
| 添加提醒 | `提醒 2026-06-04 15:00 开项目评审会` | 保存提醒事项 |
| 查看提醒 | `我的提醒` | 列出未完成的提醒 |
| 删除提醒 | `删除提醒 123` | 删除指定 ID 的提醒 |

### 自动功能

- 每天 **7:00** 自动推送早报（天气 + 待办 + 笑话）
- 天气含「雨」字自动追加雨伞提醒
- 每分钟扫描到期提醒并推送

### 查看日志

```bash
tail -f /opt/app.log
```

### 重启应用

```bash
# 停掉旧进程
ps -ef | grep wechat-briefing | grep -v grep | awk '{print $2}' | xargs kill
# 重新启动
source /opt/env.sh && nohup java -Xms256m -Xmx512m -jar /opt/wechat-briefing-assistant-1.0.0.jar --spring.profiles.active=prod > /opt/app.log 2>&1 &
```
