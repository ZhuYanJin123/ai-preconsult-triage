# 安诊云 · 智能预问诊平台

对应实训题目五：AI 智能问诊系统。

## 技术栈

- 前端：Vue 3
- 后端：Java 17、Spring Boot 3.2、Spring Data JPA、Spring Security + JWT
- 数据库：MySQL 8
- 规则引擎：关键词 + 权重 + 置信度阈值，纯 Java 实现
- 轻量 RAG：字符二元组相似检索，不依赖向量数据库
- 大模型：可选 OpenAI 兼容接口，失败自动回退规则提取

## 核心功能

- 症状采集：患者填写自由文本症状描述
- 结构化摘要：主诉 / 现病史 / 持续时间 / 既往史 / 过敏史
- 分诊建议：关键词匹配打分，覆盖率低于阈值提示人工分诊，并给出命中关键词解释
- 医生确认：确认或修正摘要，生成新版本并记录字段级修正日志
- 修正后重新分诊：医生确认后自动用新摘要再次运行规则引擎
- 知识库：医生确认后自动沉淀，供后续大模型整理时检索增强
- 权限与脱敏：JWT 认证，患者 / 医生 / 管理员三类角色隔离，列表页姓名手机号脱敏

## 部署与运行

使用 Docker 单端口部署：见 [DEPLOY.md](docs/DEPLOY.md)。

或直接使用脚本一键部署：
```bash
bash scripts/deploy-init.sh 
```

## 本地开发

### 数据库

需要预先拉取 mysql 镜像，见 [拉取基础镜像](docs/DEPLOY.md#二拉取基础镜像) 。

使用 docker 启动数据库：

```bash
docker compose -f docker-compose.yml -f docker-compose.dev.yml up -d mysql
docker compose ps
```

暂停，保留数据：
```bash
docker compose -f docker-compose.yml -f docker-compose.dev.yml stop mysql
```

暂停后恢复：
```bash
docker compose -f docker-compose.yml -f docker-compose.dev.yml start mysql
docker compose ps
```

删除数据库所有数据：
```bash
docker compose -f docker-compose.yml -f docker-compose.dev.yml down -v
```

### 后端

这里仅提供 api 接口，页面由 vite 提供。

```bash
mvn spring-boot:run
```

### 前端

```bash
cd frontend
# npm ci      # 安装依赖
npm run dev
```

## 大模型、环境变量配置

在 `application.yml` 中配置：

```yaml
triage:
  llm:
    enabled: true
    base-url: https://api.deepseek.com/v1
    api-key: ...
    model: deepseek-chat
    timeout-seconds: ...
```

其中，模型密钥可以在环境变量中配置：
```bash
SECRET=$(openssl rand -hex 32)
cat > .env <<EOF
JWT_SECRET=$SECRET
OPENAI_API_KEY=sk-your-api-key
EOF
```

大模型只负责把自由文本整理成结构化字段，分诊仍走规则引擎；不配置或调用失败时自动回退规则提取。

## 重要说明

本系统仅用于课程实训演示，分诊规则为简化示例，不构成任何医疗建议。
