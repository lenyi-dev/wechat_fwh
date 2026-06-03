#!/bin/bash
# ==========================================
# 微信公众号智能早报助手 - 服务器部署脚本
# 适用: CentOS 7+ / Ubuntu 18+
# ==========================================
set -e

APP_NAME="wechat-assistant"
APP_VERSION="1.0.0"
JAR_NAME="${APP_NAME}-${APP_VERSION}.jar"
DEPLOY_DIR="/opt/${APP_NAME}"
JAVA_OPTS="-Xms256m -Xmx512m -Dfile.encoding=UTF-8"

echo "=== 更新系统包 ==="
# CentOS
if command -v yum &>/dev/null; then
    sudo yum install -y java-1.8.0-openjdk mysql mysql-server nginx
# Ubuntu
elif command -v apt &>/dev/null; then
    sudo apt update && sudo apt install -y openjdk-8-jdk mysql-server nginx
fi

echo "=== 检查 Java ==="
java -version

echo "=== 启动 MySQL ==="
sudo systemctl enable mysqld mysql 2>/dev/null || sudo systemctl enable mysql
sudo systemctl start mysqld mysql 2>/dev/null || sudo systemctl start mysql

echo "=== 创建数据库 ==="
MYSQL_PASS="${MYSQL_ROOT_PASSWORD:-your_mysql_password}"

mysql -u root -p"${MYSQL_PASS}" -e "
CREATE DATABASE IF NOT EXISTS wechat_assistant DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE wechat_assistant;
SOURCE /opt/wechat-assistant/schema.sql;
" 2>/dev/null || echo "数据库可能已存在，跳过"

echo "=== 创建部署目录 ==="
sudo mkdir -p ${DEPLOY_DIR}

echo "=== 配置 systemd 服务 ==="
sudo tee /etc/systemd/system/${APP_NAME}.service > /dev/null << EOF
[Unit]
Description=WeChat Briefing Assistant
After=network.target mysql.service

[Service]
Type=simple
User=root
WorkingDirectory=${DEPLOY_DIR}
ExecStart=/usr/bin/java ${JAVA_OPTS} -jar ${DEPLOY_DIR}/${JAR_NAME} --spring.profiles.active=prod
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
EOF

echo "=== 配置环境变量（请修改为你的真实 Key）==="
sudo tee ${DEPLOY_DIR}/env.sh > /dev/null << 'EOF'
# 数据库
export MYSQL_HOST=127.0.0.1
export MYSQL_PORT=3306
export MYSQL_DATABASE=wechat_assistant
export MYSQL_USERNAME=your_db_user
export MYSQL_PASSWORD=your_db_password

# 微信公众号（去 mp.weixin.qq.com 获取）
export WECHAT_APP_ID=your_app_id
export WECHAT_APP_SECRET=your_app_secret
export WECHAT_TOKEN=your_token

# 和风天气（去 console.qweather.com 获取）
export WEATHER_API_KEY=your_weather_key
export WEATHER_DEFAULT_CITY=北京

# OpenAI 笑话（可选）
export OPENAI_ENABLED=false

# 笑话 API 备用（去 tianapi.com 获取）
export JOKE_FALLBACK_API_URL=
export JOKE_FALLBACK_API_KEY=

# DeepSeek AI 对话（去 platform.deepseek.com 获取）
export DEEPSEEK_ENABLED=false
export DEEPSEEK_API_KEY=your_deepseek_key
EOF

echo "=== 配置 Nginx 反向代理（80端口 -> 8080） ==="
sudo tee /etc/nginx/conf.d/${APP_NAME}.conf > /dev/null << 'EOF'
server {
    listen 80;
    server_name _;

    location /wechat/callback {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_read_timeout 10s;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
EOF

echo ""
echo "=========================================="
echo "  部署准备完成！接下来执行："
echo "=========================================="
echo ""
echo "  1. 上传 JAR 包到服务器："
echo "     scp target/${JAR_NAME} root@你的服务器IP:${DEPLOY_DIR}/"
echo "     scp src/main/resources/sql/schema.sql root@你的服务器IP:${DEPLOY_DIR}/"
echo ""
echo "  2. 编辑环境变量："
echo "     vi ${DEPLOY_DIR}/env.sh"
echo "     (修改为你的真实 Key)"
echo ""
echo "  3. 加载环境变量并启动服务："
echo "     source ${DEPLOY_DIR}/env.sh"
echo "     sudo systemctl daemon-reload"
echo "     sudo systemctl enable ${APP_NAME}"
echo "     sudo systemctl start ${APP_NAME}"
echo ""
echo "  4. 检查状态："
echo "     sudo systemctl status ${APP_NAME}"
echo "     journalctl -u ${APP_NAME} -f"
echo ""
echo "=========================================="
