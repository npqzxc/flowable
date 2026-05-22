# 工单管理系统（Flowable + React）

## 🛠 技术栈
- Frontend: React 18 + Ant Design + Axios + Zod + Vite
- Backend: Java 8 + Spring Boot 2.7 + Flowable 6.8 + Spring Data JPA + springdoc-openapi
- Database: MySQL 5.7

## 🚀 启动指南 (How to Run)
1. 确保 Docker Desktop 已启动。
2. 可选：复制环境变量模板并按需修改。
   ```bash
   cp .env.example .env
   ```
3. 在项目根目录执行：
   ```bash
   docker compose up --build
   ```
4. 首次启动会自动初始化数据库表、Flowable 引擎表与演示数据。

## 🔗 服务地址 (Services)
- Frontend: http://localhost:3000
- Backend API: http://localhost:8080
- Backend Swagger: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health
- Database: localhost:3306 (user: root / pass: root / db: workorder)

## 🧪 测试账号
- Admin: `admin / 123456`
- 发起人: `requester / 123456`
- 一级审批: `reviewer1 / 123456`
- 二级审批: `reviewer2 / 123456`
- 抄送用户: `observer / 123456`

## ✅ Verification
1. 打开 http://localhost:3000，使用 `admin` 登录。
2. 在“表单设计”新建或发布新版本表单；在“流程设计”拖拽审批节点并部署流程。
3. 使用 `requester` 登录，在“发起工单”选择流程并提交。
4. 使用 `reviewer1` / `reviewer2` 登录，在“审批中心”完成通过或驳回。
5. 回到“我的工单”查看状态同步（RUNNING/APPROVED/REJECTED）与审批历史。

## 🧱 项目结构
```text
.
├── backend
│   ├── Dockerfile
│   ├── pom.xml
│   ├── settings.xml
│   └── src/main/java/com/example/workorder
├── frontend
│   ├── Dockerfile
│   ├── nginx/default.conf
│   └── src
├── docker-compose.yml
├── .env.example
└── README.md
```

## 🐳 Docker 配置说明
- 全链路容器化：`frontend` + `backend` + `db` 全部由 `docker-compose.yml` 管理。
- 容器间访问：
  - 前端通过 Nginx 反向代理访问 `http://backend:8080`
  - 后端通过 `db:3306` 连接 MySQL
- MySQL 5.7 参数：
  - 字符集：`utf8mb4`
  - 时区：`+08:00`
- 前端构建：`npm ci` + `npm run build`
- 后端构建：Maven 多阶段构建，产出单体可执行 Jar

## 📌 已实现核心能力
- 动态表单设计（拖拽组件、版本发布、Schema 持久化）
- 自研流程设计画布（节点拖拽/重排、审批人配置、生成 BPMN 2.0 XML）
- 流程部署与版本管理（Flowable RepositoryService）
- 工单发起、待办/已办/抄送、审批通过/驳回、状态追踪
- 审批记录与历史查询
- 节点创建监听器（`DefaultTaskCreateListener`）
- 统一异常处理、接口校验、中文日志输出

## 🔧 关闭服务
```bash
docker compose down
```

若需清空数据库数据：
```bash
docker compose down -v
```
