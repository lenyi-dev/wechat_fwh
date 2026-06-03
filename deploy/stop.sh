#!/bin/bash
# 停止应用
PID=$(ps -ef | grep wechat-briefing | grep -v grep | awk '{print $2}')
if [ -n "$PID" ]; then
    kill $PID
    echo "已停止 PID: $PID"
else
    echo "应用未运行"
fi
