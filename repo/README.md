# 分时段资源预约管理系统

一个商业级的分时段资源预约管理系统，支持动态资源管理、半小时时段预约、可视化表格展示预约状态。

## 🚀 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue 3 + Vite + Element Plus + Pinia |
| 后端 | Spring Boot 2.7 + MyBatis + JWT |
| 数据库 | MySQL 8.0 (utf8mb4) |
| 容器化 | Docker |

## ✨ 核心功能

### 预约表格可视化
- 以半小时为时段单位展示预约状态（08:00-22:00，共28个时段）
- 横轴为时间段，纵轴为各个资源
- 连续时段预约自动合并显示（colspan动态计算）
- 绿色=已预约，黄色=待审批，白色=可预约
- 点击空白格子快速创建预约

### 资源管理
- 支持动态添加、编辑、删除资源
- 资源类型分类（会议室、培训室、活动场地等）
- 资源启用/禁用状态切换

### 预约管理
- 用户可在线预约资源
- 自动检测时段冲突防止重复预约
- 管理员审批预约申请（通过/拒绝）
- 预约状态跟踪

### 用户管理
- 用户注册/登录（JWT认证）
- 角色权限控制（管理员/普通用户）
- 个人信息和密码修改

## 📦 快速启动

### 前置要求
- Docker 20.10+

### 一键启动

```bash
docker build -t reservation-system-511 -f ../Dockerfile ..
docker run --rm -p 3000:80 -p 8000:8080 --name reservation-system-511 reservation-system-511
```

### 访问地址

| 服务 | 地址 |
|------|------|
| 前端 | http://localhost:3000 |
| 后端API | http://localhost:8000 |
| MySQL | 容器内 127.0.0.1:3306 |

## 🧪 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 普通用户 | user1 | 123456 |
| 普通用户 | user2 | 123456 |

## 📖 功能页面

### 管理员功能
| 页面 | 功能 |
|------|------|
| 仪表盘 | 系统统计数据概览 |
| 预约表格 | 可视化查看所有资源预约情况 |
| 资源管理 | 添加/编辑/删除/启用禁用资源 |
| 预约管理 | 审批用户预约申请（通过/拒绝/删除） |
| 用户管理 | 管理系统用户账号 |

### 普通用户功能
| 页面 | 功能 |
|------|------|
| 仪表盘 | 快捷操作入口 |
| 预约表格 | 点击空白格子创建预约 |
| 我的预约 | 查看和取消自己的预约 |
| 个人中心 | 修改个人信息和密码 |

## 🔧 本地开发

### 后端
```bash
cd backend
mvn spring-boot:run
# 访问 http://localhost:8000
```

### 前端
```bash
cd frontend
npm install
npm run dev
# 访问 http://localhost:3000
```

### 项目结构
```
资源预约管理系统511/
├── README.md              # 项目说明
├── result.md              # 交付说明
├── backend/               # Spring Boot后端
│   ├── pom.xml
│   └── src/main/java/com/reservation/
│       ├── controller/    # 6个REST控制器
│       ├── service/       # 4个业务服务
│       ├── mapper/        # 4个MyBatis接口
│       ├── entity/        # 3个实体类
│       ├── dto/           # 6个数据传输对象
│       ├── security/      # JWT认证模块
│       └── config/        # 配置类
├── frontend/              # Vue 3前端
│   ├── nginx.conf
│   └── src/
│       ├── views/         # 8个页面组件
│       ├── api/           # 4个API模块
│       ├── stores/        # Pinia状态管理
│       └── router/        # 路由配置
└── init/
    └── init.sql           # 数据库初始化脚本
```

## 📊 API接口

### 认证
- `POST /api/auth/login` - 登录
- `POST /api/auth/register` - 注册
- `GET /api/auth/info` - 获取用户信息

### 资源
- `GET /api/resources` - 资源列表
- `GET /api/resources/available` - 可用资源
- `POST /api/resources` - 创建资源
- `PUT /api/resources/{id}` - 更新资源
- `PUT /api/resources/{id}/status` - 更新状态
- `DELETE /api/resources/{id}` - 删除资源

### 预约
- `GET /api/reservations/schedule?date=YYYY-MM-DD` - 预约表格数据
- `GET /api/reservations/my` - 我的预约
- `POST /api/reservations` - 创建预约
- `PUT /api/reservations/{id}/status` - 审批预约
- `PUT /api/reservations/{id}/cancel` - 取消预约

### 用户
- `GET /api/users` - 用户列表
- `GET /api/users/profile` - 个人信息
- `PUT /api/users/profile` - 更新个人信息
- `PUT /api/users/{id}` - 更新用户
- `PUT /api/users/{id}/status` - 更新状态
- `DELETE /api/users/{id}` - 删除用户

### 仪表盘
- `GET /api/dashboard/stats` - 统计数据

## 🛑 停止服务

```bash
docker stop reservation-system-511
```

## 📝 注意事项

1. 首次启动需等待 MySQL 和后端服务就绪（约1-2分钟）
2. 容器启动时会导入 `init/init.sql`，适合演示和本地复现
3. 邮箱/手机号字段可选填，填写时会验证格式
