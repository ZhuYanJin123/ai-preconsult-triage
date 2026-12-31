#!/usr/bin/env bash
set -e

PROXY_DOMAIN="dockerproxy.net"

docker desktop start > /dev/null
docker desktop status > /dev/null

echo "[INFO] 已启动 docker 服务"

for img in node:20-alpine maven:3.9-eclipse-temurin-17 eclipse-temurin:17-jre-alpine mysql:8.0; do
  if docker images --quiet "$img" | grep -q .; then
    echo "[INFO] 跳过拉取本地已存在镜像: $img"
    continue
  fi
  echo "[INFO] 拉取镜像: $img"
  docker pull "${PROXY_DOMAIN}/library/$img"
  docker tag "${PROXY_DOMAIN}/library/$img" "$img"
  docker rmi "${PROXY_DOMAIN}/library/$img"
done

docker images | grep node > /dev/null
docker images | grep maven > /dev/null
docker images | grep eclipse-temurin > /dev/null
docker images | grep mysql > /dev/null

echo "[INFO] 所有镜像拉取成功"

echo "[INFO] 准备启动容器..."

docker compose up -d --build

echo "[INFO] 容器已拉起，等待服务就绪..."

code=000
for _ in $(seq 1 10); do
  code=$(curl -s -o /dev/null -w "%{http_code}" --max-time 3 http://localhost:8080/ || true)
  [ "$code" = "200" ] && break
  sleep 2
done

if [ "$code" -ne 200 ]; then
  echo "[ERROR] 连接测试失败，服务启动失败，错误码：$code"
  exit 1
fi

echo
echo "[INFO] 容器启动成功"
echo "[INFO] 如需关闭服务，请使用: docker compose stop; 再次开启使用 docker compose start"
echo
echo "[INFO] Serving on: http://localhost:8080/"
