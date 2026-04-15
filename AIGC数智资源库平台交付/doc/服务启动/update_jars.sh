#!/bin/bash

BASE_DIR="/data/zjq/server"
SOURCE_JAR="$BASE_DIR/server1/airp-admin-server.jar"

echo "正在清理目标目录..."
for i in {2..9}; do
    TARGET_DIR="$BASE_DIR/server$i"
    
    # 删除所有以 airp-admin-server 开头的 jar 文件
    find "$TARGET_DIR" -name "airp-admin-server*.jar" -type f -delete 2>/dev/null
done

echo "正在复制新的jar文件..."
for i in {2..9}; do
    TARGET_DIR="$BASE_DIR/server$i"
    TARGET_JAR="$TARGET_DIR/airp-admin-server$i.jar"
    
    # 确保目录存在
    mkdir -p "$TARGET_DIR"
    
    # 复制文件
    cp -f "$SOURCE_JAR" "$TARGET_JAR"
done

echo "操作完成！"