# 智效 Agent 工作台

前后端分离的 Agent 对话平台：Vue 3 + Spring Boot 3 + Spring AI + MySQL 8.0。

## 目录结构

```text
wz-agent/
├── frontend/     # Vue 3 + Element Plus
├── backend/      # Spring Boot 3 + Spring AI
└── 智能体素材/    # UI 设计参考图
```

## 环境要求

- Node.js 18+
- Java 17+
- Maven 3.9+
- MySQL 8.0（本地 `agent_db` 库）

## 快速开始

### 1. 数据库

确认 MySQL 已创建库和用户：

```sql
CREATE DATABASE IF NOT EXISTS agent_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

首次启动后端会自动执行 `backend/src/main/resources/db/schema.sql` 建表。

### 2. 后端配置

```bash
cd backend
copy .env.example .env
```

编辑 `.env`，填入 DB 密码与 AI Key：

```bash
DB_USERNAME=agent
DB_PASSWORD=your_password
DEEPSEEK_API_KEY=sk-xxx
DASHSCOPE_API_KEY=sk-xxx
JWT_SECRET=your_random_jwt_secret_at_least_32_chars
```

启动：

```bash
mvn spring-boot:run
```

后端地址：http://localhost:8080

### 3. 前端

```bash
cd frontend
npm install
npm run dev
```

前端地址：http://localhost:5173

## API 概览

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/auth/register` | 注册 |
| POST | `/api/auth/login` | 登录 |
| GET | `/api/conversations` | 会话列表 |
| POST | `/api/conversations` | 新建会话 |
| GET | `/api/conversations/{id}/messages` | 历史消息 |
| DELETE | `/api/conversations/{id}` | 删除会话 |
| GET | `/api/chat/stream` | SSE 流式对话 |

## Git 安全

- **切勿提交** `backend/.env`
- 各分支切换时 `.env` 保留在本地，无需重新配置
- 提交前可运行 `backend/scripts/check-secrets.sh`

## 分支规范

```text
main      # 稳定版
develop   # 日常集成
feature/* # 功能分支
```

## AI Key 申请

- DeepSeek：https://platform.deepseek.com/
- 通义千问（DashScope）：https://dashscope.aliyun.com/
