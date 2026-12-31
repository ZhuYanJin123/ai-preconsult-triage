# 部署指南

用 Docker 跑起整个项目，不依赖本地 JDK / Maven / Node / MySQL。

> 以下命令都在**项目根目录**执行，推荐使用 Git bash。

## 镜像说明

| 镜像 | 用途 |
|---|---|
| `ai-preconsult-app:latest` | 前后端 |
| `mysql:8.0` | 数据库 |
| `node:20-alpine`、`maven:3.9-eclipse-temurin-17`、`eclipse-temurin:17-jre-alpine` | 编译使用 |

1. 运行时仅两个容器（app、mysql），对外只开放 8080 端口，数据库不对外暴露接口。
2. 数据存在 Docker 命名卷，不在项目目录。
3. JDK / Node / Maven / MySQL 均在镜像内，源码只复制进编译阶段，不做挂载。

## 一、Docker Desktop 启动

```bash
# 看当前状态（stopped / running）
docker desktop status

# 启动
docker desktop start

# 重启（改了 Docker 配置、或拉镜像卡住时运行）
docker desktop restart

# 关闭（会停掉所有容器）
docker desktop stop
```

## 二、拉取基础镜像

下面 4 个镜像仅需拉取一次。

```bash
PROXY_DOMAIN="dockerproxy.net"

for img in node:20-alpine maven:3.9-eclipse-temurin-17 eclipse-temurin:17-jre-alpine mysql:8.0; do
  docker pull "${PROXY_DOMAIN}/library/$img"
  docker tag "${PROXY_DOMAIN}/library/$img" "$img"
  docker rmi "${PROXY_DOMAIN}/library/$img"
done
```

> `dockerproxy.net` 不通就依次换成 `docker.m.daocloud.io`、`docker.xuanyuan.me`、`hub.rat.dev`。

> 完成后 `docker images` 应能看到 `node`、`maven`、`eclipse-temurin`、`mysql` 这 4 条。

## 三、代码编译与运行

### 编译并运行

首次编译 / 代码存在修改时，运行：
```bash
docker compose up -d --build
```

若对依赖，如 `pom.xml` / `package.json` 有修改，则彻底重建：
```bash
docker compose build --no-cache
docker compose up -d
```

验证：
```bash
docker compose ps    # 2 个都 Up，mysql 后面有 healthy（首次约等 30 秒）
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8080/    # 期望 200
```

浏览器打开 <http://localhost:8080>，管理员 `admin` / `Admin@123456`，患者可自行注册。

### 停止与重启

```bash
docker compose stop     # 停掉 2 个容器，容器和数据库数据都还在
docker compose start    # 原样拉起来，不需要重新编译
```

## 四、清理

### 清空数据库，用全新数据库重跑

```bash
docker compose down -v
docker compose up -d
```

### 删掉所有内容，释放空间

```bash
docker compose down -v
docker rmi ai-preconsult-app:latest mysql:8.0
docker rmi node:20-alpine maven:3.9-eclipse-temurin-17 eclipse-temurin:17-jre-alpine
docker builder prune -af
docker system df    # 确认已归零
```

删完需要重新运行，则回第二节拉基础镜像，再回第三节跑 `docker compose up -d --build`。

## 五、换密钥 / 接大模型

需要自己配环境变量，具体见 [README.md](../README.md)。

使用大模型后，若将 `application.yml` 中的 `triage.llm.enabled` 改为 `true`，则需要：
```bash
docker compose up -d --build
```

仅改变 .env 时，执行：
```bash
docker compose up -d
```
