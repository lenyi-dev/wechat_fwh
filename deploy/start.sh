#!/bin/bash
# ==========================================
# 启动脚本 - 放到服务器 /home/ubuntu/wechat-assistant/ 下
# ==========================================
APP_DIR="/home/ubuntu/wechat-assistant"
JAR_NAME="wechat-briefing-assistant-1.0.0.jar"

cd $APP_DIR
source $APP_DIR/env.sh

# 杀掉旧进程
pkill -f wechat-briefing 2>/dev/null
sleep 1

# 启动
nohup java -Xms256m -Xmx512m -jar $JAR_NAME \
    --spring.profiles.active=prod \
    > app.log 2>&1 &

echo "PID: $!"
echo "日志: tail -f $APP_DIR/app.log"
