# Spring AI ReAct Agent

基于 Spring AI 和 MCP (Model Context Protocol) 的 ReAct (Reasoning + Acting) 模式 AI Agent 应用程序。

![Version](https://img.shields.io/badge/version-1.0.0-blue.svg)
![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-green.svg)
![React](https://img.shields.io/badge/React-18.2.0-blue.svg)

## ✨ 特性

- 🤖 **ReAct 模式**：Reasoning + Acting 循环，智能思考并执行工具
- 🔌 **MCP 集成**：通过 Model Context Protocol 连接外部工具服务
- 💬 **实时对话**：支持流式响应，打字机效果
- 📊 **思考过程可视化**：展示 Agent 的思考步骤、工具调用和观察结果
- 🎨 **现代化 UI**：使用 shadcn/ui + Tailwind CSS 构建精美界面
- 🗃️ **数据持久化**：PostgreSQL 存储对话历史
- 🐳 **Docker 支持**：一键部署完整应用
- 🔄 **前后端分离**：独立的 Spring Boot 后端和 React 前端

## 🏗️ 架构

```
┌─────────────────┐    HTTP/WebSocket    ┌─────────────────┐
│                 │ ────────────────────> │                 │
│   React 前端      │                      │  Spring Boot    │
│   (Vite + TS)    │ <─────────────────── │   后端           │
│                 │    SSE 流式响应      │  (Spring AI)    │
└─────────────────┘                      └────────┬────────┘
                                                 │
                                                 │ MCP 协议
                                                 │
                                        ┌────────▼────────┐
                                        │  MCP Server     │
                                        │  localhost:8081 │
                                        └─────────────────┘
                                                 │
                                                 │ OpenAI API
                                                 │
                                        ┌────────▼────────┐
                                        │  OpenAI         │
                                        │  GPT-4          │
                                        └─────────────────┘
```

## 📦 技术栈

### 后端
- **Java 17**
- **Spring Boot 3.2.5**
- **Spring AI 1.0.0-M1** (OpenAI 集成)
- **Spring Data JPA** (数据持久化)
- **PostgreSQL 15** (数据库)
- **OkHttp** (MCP 客户端)
- **Lombok** (代码简化)

### 前端
- **React 18** + **TypeScript**
- **Vite** (构建工具)
- **Tailwind CSS** (样式)
- **shadcn/ui** (组件库)
- **React Markdown** (Markdown 渲染)
- **Axios** (HTTP 请求)
- **Lucide React** (图标)

## 🚀 快速开始

### 前置要求

- Java 17+
- Node.js 18+
- PostgreSQL 15+ (或使用 Docker)
- Maven 3.9+
- MCP Server 运行在 `localhost:8081`

### 1. 克隆项目

```bash
git clone <repository-url>
cd spring-react-agent
```

### 2. 配置环境变量

```bash
cp .env.example .env
```

编辑 `.env` 文件，设置你的 OpenAI API Key：

```env
OPENAI_API_KEY=sk-your-actual-api-key-here
```

### 3. 使用 Docker Compose 启动（推荐）

```bash
docker-compose up -d
```

这将自动启动：
- PostgreSQL 数据库
- Spring Boot 后端（端口 8080）
- React 前端（端口 80）

访问：
- 前端界面：http://localhost
- 后端 API：http://localhost:8080
- API 文档：http://localhost:8080/swagger-ui.html

### 4. 本地开发

#### 后端开发

```bash
cd backend

# 编译项目
mvn clean install

# 运行应用
mvn spring-boot:run
```

后端将在 `http://localhost:8080` 启动。

#### 前端开发

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端将在 `http://localhost:5173` 启动。

---

## 📖 使用指南

### API 端点

#### 对话 API

**发送消息（非流式）**

```bash
POST /api/v1/chat
Content-Type: application/json

{
  "message": "帮我查询今天的会议",
  "conversationId": "optional-conversation-id",
  "userId": "default",
  "enableStream": false
}
```

**发送消息（流式）**

```bash
POST /api/v1/chat/stream
Content-Type: text/event-stream

{
  "message": "帮我查询今天的会议",
  "conversationId": "optional-conversation-id",
  "userId": "default",
  "maxIterations": 10
}
```

#### 对话管理 API

```bash
# 获取所有对话
GET /api/v1/conversations?userId=default

# 创建新对话
POST /api/v1/conversations?userId=default&title=新对话

# 获取对话详情
GET /api/v1/conversations/{id}

# 获取对话消息
GET /api/v1/conversations/{id}/messages?userId=default

# 删除对话
DELETE /api/v1/conversations/{id}?userId=default

# 更新对话标题
PUT /api/v1/conversations/{id}?userId=default
Content-Type: application/json
{
  "title": "新标题"
}
```

#### 健康检查

```bash
GET /health
```

### 流式响应格式

SSE 流事件类型：

```json
{"type": "start"}
{"type": "thought", "content": "我需要查询今天的会议..."}
{"type": "action", "toolName": "query_meetings", "toolParams": {"date": "2025-02-14"}}
{"type": "observation", "content": "找到了3个会议..."}
{"type": "message_content", "content": "今天有以下会议..."}
{"type": "done", "conversationId": "...", "messageId": "..."}
```

---

## 🔧 配置说明

### 后端配置 (`backend/src/main/resources/application.yml`)

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/agent
    username: postgres
    password: password

  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      model: gpt-4
      temperature: 0.7

mcp:
  server-url: http://localhost:8081
  connection-timeout: 5000
  read-timeout: 30000

agent:
  max-iterations: 10
  max-token-limit: 4000
  enable-streaming: true
```

### 前端配置

创建 `frontend/.env` 文件：

```env
VITE_API_URL=http://localhost:8080/api/v1
```

---

## 🛠️ MCP 工具说明

Agent 通过 MCP 协议连接到工具服务，当前支持的工具：

1. **create_meeting** - 创建会议
2. **update_meeting** - 更新会议
3. **delete_meeting** - 删除会议
4. **query_meetings** - 查询会议
5. **get_user_info** - 获取用户信息
6. **get_current_time** - 获取当前时间
7. **calculator** - 计算器

## 📁 项目结构

```
spring-react-agent/
├── backend/
│   ├── src/main/java/com/agent/
│   │   ├── ReactAgentApplication.java
│   │   ├── config/              # Spring 配置
│   │   ├── agent/               # ReAct Agent 核心
│   │   ├── mcp/                 # MCP 客户端
│   │   ├── controller/          # REST API
│   │   ├── service/             # 业务逻辑
│   │   ├── model/               # 数据模型
│   │   └── repository/          # JPA Repository
│   └── src/main/resources/
│       ├── application.yml
│       └── prompts/react-system.txt  # 系统提示词
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   │   ├── ui/              # shadcn/ui 组件
│   │   │   ├── chat/            # 聊天组件
│   │   │   └── sidebar/         # 侧边栏组件
│   │   ├── hooks/               # React Hooks
│   │   ├── services/            # API 服务
│   │   ├── types/               # TypeScript 类型
│   │   └── lib/                 # 工具函数
│   └── package.json
│
├── docker-compose.yml
├── .env.example
└── README.md
```

## 🔍 ReAct 工作流程

```
用户输入
    ↓
Thought: 思考需要做什么
    ↓
需要调用工具?
    ├─ 是 → Action: 调用工具
    │         ↓
    │       Observation: 获取结果
    │         ↓
    │       继续 Thought...
    │
    └─ 否 → Final Answer: 返回答案
         ↓
       完成
```

## 🧪 测试

### 后端测试

```bash
cd backend

# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=ChatServiceTest
```

### 前端测试

```bash
cd frontend

# 运行单元测试
npm test

# 运行 E2E 测试
npm run test:e2e
```

## 📊 监控和日志

### 查看日志

```bash
# Docker 日志
docker-compose logs -f backend
docker-compose logs -f frontend

# 本地开发日志
# 后端日志输出到控制台
# 检查 application.yml 中的 logging.level 配置
```

### 健康检查

```bash
# 检查后端状态
curl http://localhost:8080/health

# 检查 MCP 连接
curl http://localhost:8080/api/v1/conversations/status
```

## 🚀 性能优化

### 后端优化

- 启用数据库连接池（默认配置）
- 使用缓存（Redis，可选）
- 异步处理非阻塞操作

### 前端优化

- 代码分割和懒加载
- 启用 Gzip 压缩
- 使用 CDN 托管静态资源

参考：[frontend/DEPLOYMENT.md](frontend/DEPLOYMENT.md)

## 🐛 故障排除

### 后端无法启动

1. 检查 Java 版本：`java -version`
2. 检查端口占用：`netstat -ano | findstr :8080`
3. 检查数据库连接：`psql -h localhost -U postgres -d agent`

### MCP 连接失败

1. 确保 MCP 服务运行在 `localhost:8081`
2. 检查防火墙设置
3. 查看日志：`docker-compose logs backend | grep MCP`

### 前端无法连接后端

1. 检查 `.env` 中的 `VITE_API_URL`
2. 确保后端服务正常运行
3. 检查 CORS 配置

## 🤝 贡献指南

欢迎贡献！请遵循以下步骤：

1. Fork 本仓库
2. 创建特性分支：`git checkout -b feature/amazing-feature`
3. 提交更改：`git commit -m 'Add amazing feature'`
4. 推送分支：`git push origin feature/amazing-feature`
5. 提交 Pull Request

### 代码规范

- 后端：遵循 Google Java Style Guide
- 前端：遵循 Airbnb JavaScript/TypeScript Style Guide
- 使用 ESLint 和 Prettier 格式化代码

## 📄 许可证

MIT License - 详见 [LICENSE](LICENSE) 文件

## 📞 联系方式

- 项目主页：[GitHub Repository]
- 问题反馈：[Issues]
- 讨论区：[Discussions]

## 🙏 致谢

- [Spring AI](https://spring.io/projects/spring-ai) - Spring AI 框架
- [MCP (Model Context Protocol)](https://modelcontextprotocol.io/) - MCP 协议
- [OpenAI](https://openai.com/) - GPT-4 API
- [shadcn/ui](https://ui.shadcn.com/) - UI 组件库
- [Vercel](https://vercel.com/) - Vite 构建工具

---

**享受使用 Spring AI ReAct Agent！** 🚀
