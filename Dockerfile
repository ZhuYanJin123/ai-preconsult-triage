# ---------------------------------------------------------------- 阶段 1：前端
# 用 Vite 打包 Vue 源码，产物按 vite.config.js 的约定写到 ../src/main/resources/static
FROM node:20-alpine AS frontend
WORKDIR /build
COPY frontend/package.json frontend/package-lock.json ./frontend/
RUN cd frontend && npm ci --no-audit --no-fund --registry=https://registry.npmmirror.com
COPY frontend ./frontend
RUN cd frontend && npm run build

# ---------------------------------------------------------------- 阶段 2：后端
# 用 JDK 17 构建可执行 JAR，并把阶段 1 的前端产物并入 resources
FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /build
# 使用阿里云镜像仓库加速依赖下载（容器内实测 5.7 MB/s vs 官方 0.6 MB/s）
COPY docker/maven-settings.xml /root/.m2/settings.xml
COPY pom.xml ./
COPY src ./src
RUN rm -rf ./src/main/resources/static
COPY --from=frontend /build/src/main/resources/static ./src/main/resources/static
RUN mvn -B -q clean package -DskipTests

# ---------------------------------------------------------------- 阶段 3：运行时
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -Dfile.encoding=UTF-8"
RUN apk add --no-cache tzdata \
    && cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
    && echo "Asia/Shanghai" > /etc/timezone \
    && addgroup -S app && adduser -S -G app app
COPY --from=backend /build/target/*.jar /app/app.jar
RUN chown -R app:app /app
USER app
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
