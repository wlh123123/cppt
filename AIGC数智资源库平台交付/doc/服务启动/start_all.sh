#!/bin/bash
echo "正在启动8个服务实例..."

# 实例1-8
for i in {1..8}; do
    PORT=$((8088 + i))           # 端口：8089-8096
    if [ $i -eq 1 ]; then
        JAR_NAME="airp-admin-server.jar"
        PROFILE="dev"
    else
        JAR_NAME="airp-admin-server$i.jar"
        PROFILE="dev$i"
    fi
    
    # 创建日志目录
    mkdir -p "/data/zjq/server/server$i/logs/airp-admin-server"
    
    nohup /www/server/java/jdk1.8.0_371/bin/java -jar -Xmx1024M -Xms256M \
        /data/zjq/server/server${i}/${JAR_NAME} \
        --server.port=${PORT} \
        --spring.profiles.active=${PROFILE} > /dev/null 2>&1 &
    
    echo "实例$i 已启动 (端口:${PORT}, 配置:${PROFILE})"
    sleep 1
done

echo "所有服务启动完成！"
echo "日志位置：/data/zjq/server/server*/logs/airp-admin-server/"
