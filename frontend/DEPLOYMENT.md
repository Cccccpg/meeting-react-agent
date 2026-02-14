# 前端部署指南

## 目录

- [前提条件](#前提条件)
- [本地开发部署](#本地开发部署)
- [生产环境部署](#生产环境部署)
- [Docker部署](#docker部署)
- [环境变量配置](#环境变量配置)
- [常见问题](#常见问题)

---

## 前提条件

确保你已经安装了以下工具：

- Node.js 18+ 
- npm 或 yarn
- Docker (可选，用于容器化部署)
- 后端服务已启动在 `http://localhost:8080`

---

## 本地开发部署

### 1. 安装依赖

```bash
cd frontend
npm install
```

### 2. 配置环境变量（可选）

创建 `.env` 文件：

```env
VITE_API_URL=http://localhost:8080/api/v1
```

### 3. 启动开发服务器

```bash
npm run dev
```

默认会在 `http://localhost:5173` 启动。

### 4. 开发服务器特性

- 热模块替换 (HMR)
- 自动代理 API 请求到后端（通过 Vite 配置）

---

## 生产环境部署

### 1. 构建生产版本

```bash
npm run build
```

构建产物将输出到 `dist/` 目录。

### 2. 部署到静态服务器

#### 使用 Nginx

1. 安装 Nginx：
   - Ubuntu/Debian: `sudo apt install nginx`
   - macOS: `brew install nginx`

2. 将构建文件复制到 Nginx 目录：
   ```bash
   sudo cp -r dist/* /var/www/html/
   ```

3. 配置 Nginx（`/etc/nginx/sites-available/default`）：
   ```nginx
   server {
       listen 80;
       server_name your-domain.com;

       root /var/www/html;
       index index.html;

       location / {
           try_files $uri $uri/ /index.html;
       }

       location /api {
           proxy_pass http://backend:8080;
           proxy_set_header Host $host;
           proxy_set_header X-Real-IP $remote_addr;
       }
   }
   ```

4. 重启 Nginx：
   ```bash
   sudo systemctl restart nginx
   ```

#### 使用 Apache

1. 启用 mod_rewrite：
   ```bash
   sudo a2enmod rewrite
   ```

2. 配置虚拟主机：
   ```apache
   <Directory /var/www/html>
       RewriteEngine On
       RewriteBase /
       RewriteRule ^index\.html$ - [L]
       RewriteCond %{REQUEST_FILENAME} !-f
       RewriteCond %{REQUEST_FILENAME} !-d
       RewriteRule . /index.html [L]
   </Directory>
   ```

3. 重启 Apache：
   ```bash
   sudo service apache2 restart
   ```

### 3. 部署到云平台

#### Vercel

```bash
npm install -g vercel
vercel
```

#### Netlify

```bash
npm install -g netlify-cli
netlify deploy --prod
```

#### AWS S3 + CloudFront

1. 上传 `dist/` 目录到 S3 bucket
2. 设置静态网站托管
3. 配置 CloudFront distribution
4. 配置错误页面返回 `/index.html`

---

## Docker部署

### 单独部署前端

#### 1. 构建镜像

```bash
cd frontend
docker build -t react-agent-frontend .
```

#### 2. 运行容器

```bash
docker run -d -p 80:80 \
  -e VITE_API_URL=http://your-backend-url:8080/api/v1 \
  --name react-agent-frontend \
  react-agent-frontend
```

### 使用 Docker Compose（推荐）

#### 1. 完整部署

```bash
cd spring-react-agent
docker-compose up -d
```

这将同时启动：
- PostgreSQL 数据库
- Spring Boot 后端
- React 前端

#### 2. 管理服务

```bash
# 查看日志
docker-compose logs -f frontend

# 重启前端
docker-compose restart frontend

# 停止所有服务
docker-compose down

# 停止并删除数据卷
docker-compose down -v
```

---

## 环境变量配置

### .env 文件示例

```env
# API 地址
VITE_API_URL=http://localhost:8080/api/v1

# 如果使用 HTTPS
# VITE_API_URL=https://api.your-domain.com/api/v1

# 其他配置
NODE_ENV=production
```

### 在代码中使用

```typescript
const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1'
```

### Docker 环境变量

```bash
docker run -e VITE_API_URL=http://backend:8080/api/v1 react-agent-frontend
```

或在 `docker-compose.yml` 中设置：

```yaml
services:
  frontend:
    environment:
      - VITE_API_URL=http://backend:8080/api/v1
```

---

## 常见问题

### 1. API 请求 CORS 错误

**问题**：前端无法连接到后端 API

**解决方案**：
- 确保后端配置了 CORS（已在 `CorsConfig.java` 中配置）
- 检查 `VITE_API_URL` 是否正确
- 确保后端服务正在运行

### 2. 路由 404 错误

**问题**：刷新页面后显示 404

**解决方案**：
确保服务器配置了 SPA 路由支持，将所有路由重定向到 `index.html`

**Nginx**：
```nginx
location / {
    try_files $uri $uri/ /index.html;
}
```

### 3. 生产构建失败

**问题**：`npm run build` 报错

**解决方案**：
```bash
# 清理缓存
rm -rf node_modules package-lock.json
npm install

# 检查 TypeScript 错误
npm run lint

# 检查构建
npm run build
```

### 4. Docker 容器无法连接后端

**问题**：前端容器无法访问后端服务

**解决方案**：
- 使用 Docker network：`--network`
- 使用服务名称而非 localhost
- 确保在同一个 Docker Compose 网络中

```yaml
services:
  frontend:
    environment:
      - VITE_API_URL=http://backend:8080/api/v1
    depends_on:
      - backend
```

### 5. npm install 很慢

**解决方案**：
```bash
# 使用国内镜像
npm config set registry https://registry.npmmirror.com

# 或使用 yarn
npm install -g yarn
yarn install
```

---

## 性能优化建议

### 1. 启用 Gzip 压缩（Nginx）

```nginx
gzip on;
gzip_types text/plain text/css application/json application/javascript text/xml;
```

### 2. 配置缓存

```nginx
location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
    expires 1y;
    add_header Cache-Control "public, immutable";
}
```

### 3. 使用 CDN

将静态资源上传到 CDN：
- Cloudflare
- AWS CloudFront
- 阿里云 CDN

### 4. 优化构建

在 `vite.config.ts` 中：

```typescript
export default defineConfig({
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          'react-vendor': ['react', 'react-dom'],
          'ui-vendor': ['lucide-react'],
        },
      },
    },
  },
})
```

---

## 监控和日志

### 查看访问日志

**Nginx**：
```bash
tail -f /var/log/nginx/access.log
```

### 应用级别监控

考虑使用：
- Sentry（错误追踪）
- Google Analytics（用户分析）
- LogRocket（会话录制）

---

## 安全检查清单

- [ ] 确保使用 HTTPS
- [ ] 配置 CSP (Content Security Policy)
- [ ] 禁用 Source Map（生产环境）
- [ ] 设置适当的缓存策略
- [ ] 定期更新依赖：`npm audit fix`
- [ ] 使用 `.env` 文件管理敏感信息，不要提交到 Git
- [ ] 配置 CORS 限制允许的源

---

## 联系支持

如遇到问题，请：
1. 检查浏览器控制台错误
2. 查看 Docker 日志：`docker-compose logs`
3. 查看 Nginx 日志：`/var/log/nginx/`
4. 提交 Issue 到项目仓库
