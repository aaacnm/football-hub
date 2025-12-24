# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

这是一个足球比赛报名系统，采用前后端分离架构：
- **后端**: Spring Boot + MyBatis
- **前端**: Vue 3 + Vue Router + Pinia + Element Plus + Axios
- **数据格式**: 前后端使用JSON格式进行数据交互

## 项目角色与背景 (Context)

- **项目名称**: 足球比赛报名系统
- **项目类型**: 前后端分离架构
- **核心角色**:
  - **普通用户 (User)**: 浏览、加入球队、创建球队、报名比赛。
  - **比赛管理员 (Admin)**: 比赛信息管理、比赛增删管理。
- **重要约束**: 本项目为**自营模式（单商户）**，**不存在**第三方卖家（Seller）逻辑。

## 系统角色与功能

### 普通用户功能
- 用户注册/登录
- 浏览比赛信息
- 创建球队并担任队长
- 加入已有球队
- 管理球队成员
- 比赛报名/取消报名
- 查看比赛赛程和报名状态

### 比赛管理员功能
- 管理员登录
- 发布比赛（包含比赛时间、场地、参赛队伍数量等基本信息）
- 取消比赛
- 管理比赛赛程
- 查看报名情况
- 比赛结果管理
- 系统用户管理

## 技术栈 (Tech Stack)

## 后端 (Backend)
- **核心框架**: Spring Boot 3.x
- **ORM框架**: MyBatis (配合 Mapper XML 或注解)
- **数据库**: MySQL 8.0
- **构建工具**: Maven
- **开发语言**: Java 17+
- **工具库**: Lombok, Hutool (推荐使用)
- **接口规范**: RESTful API, JSON格式
- **安全**: Spring Security + JWT
- **数据验证**: Spring Validation

## 前端 (Frontend)
- **核心框架**: Vue 3 (使用 Composition API + `<script setup>`)
- **构建工具**: Vite
- **开发语言**: JavaScript 或 TypeScript (推荐 TS)
- **路由**: Vue Router 4.x
- **状态管理**: Pinia
- **UI组件库**: Element Plus
- **HTTP请求**: Axios

## 数据库核心设计 (Database Schema)

请仿照我其他项目核心实体进行开发（字段仅供参考，自行创建，可扩展）：

- **sys_user (用户表)**: `id`, `username`, `password` (加密), `nickname`, `mobile`, `role` (0:普通用户, 1:管理员)
- **team (球队表)**: `id`, `name`, `logo`, `description`, `captain_id`, `status` (1:正常, 0:解散), `create_time`
- **player (球员表)**: `id`, `team_id`, `user_id`, `name`, `position`, `jersey_number`, `join_time`
- **match (比赛表)**: `id`, `title`, `description`, `match_time`, `location`, `max_teams`, `current_teams`, `status` (0:报名中, 1:报名截止, 2:进行中, 3:已结束, 4:已取消), `create_time`, `organizer_id`
- **registration (报名表)**: `id`, `match_id`, `team_id`, `status` (0:待审核, 1:已通过, 2:已拒绝), `apply_time`, `remark`
- **match_result (比赛结果表)**: `id`, `match_id`, `team1_id`, `team2_id`, `team1_score`, `team2_score`, `winner_id`, `create_time`

## 架构与代码规范 (Architecture)

## 后端规范

### 1. 分层架构
- `controller`: Web层，处理HTTP请求，参数校验，返回统一响应结果。
- `service`: 业务逻辑层，处理核心业务。
- `mapper`: 数据访问接口层。
- `entity/domain`: 数据库实体类 (与数据库表一一对应)。
- `dto`: 数据传输对象 (接收前端参数)。
- `vo`: 视图对象 (返回给前端的数据，隐藏敏感信息)。

### 2. 统一响应格式
所有接口必须返回如下 JSON 结构：
```json
{
  "code": 200,      // 200表示成功，其他为错误码
  "msg": "操作成功", // 提示信息
  "data": { ... }   // 具体数据对象或数组
}
```

### 3. 异常处理
使用 `@RestControllerAdvice` 进行全局异常捕获，并返回上述统一格式。

# 开发准则 (Rules)
1.  **命名规范**:
    - Java 类名使用 `PascalCase` (如 `ProductService`)。
    - 方法和变量使用 `camelCase` (如 `getUserInfo`)。
    - 数据库表和字段使用 `snake_case` (如 `order_status`)。
2.  **安全性**:
    - 密码必须通过 BCrypt 或 MD5 加盐加密存储。
    - 敏感接口需验证 Header 中的 JWT Token。
3.  **代码质量**:
    - 生成的代码应包含简洁的**中文注释**，解释关键逻辑。
    - 避免硬编码，常量请提取到枚举或常量类中。

### 后端开发规范
- 使用RESTful API设计风格
- 统一返回JSON格式数据，使用Result包装类统一返回格式
- 使用JWT进行身份认证
- 使用MyBatis进行数据库操作
- 使用Lombok减少样板代码
- 添加适当的异常处理和数据验证
- 使用 `@RestControllerAdvice` 进行全局异常捕获，并返回统一格式

## 前端规范

### 1. 组件风格
必须使用 Vue 3 的 `<script setup>` 语法糖：
```vue
<script setup>
import { ref, reactive } from 'vue'
// 业务逻辑...
</script>
<template>
   <!-- 模板内容 -->
</template>
```

### 2. 网络请求
- Axios 必须封装在 `src/utils/request.js` 中，配置请求/响应拦截器（处理 Token 注入和统一错误提示）。
- API 接口方法需统一管理，例如放在 `src/api/` 目录下。

### 前端开发规范
- 使用Vue 3 Composition API
- 使用Pinia进行状态管理
- 使用Vue Router进行路由管理
- 使用Element Plus组件库
- 使用Axios进行HTTP请求，并封装请求拦截器
- 响应式设计，适配移动端

### API设计规范
```
// 用户相关API
POST /api/auth/register     # 用户注册
POST /api/auth/login        # 用户登录
POST /api/auth/refresh      # 刷新token

// 球队相关API
POST /api/teams            # 创建球队
GET  /api/teams/{id}       # 获取球队详情
PUT  /api/teams/{id}       # 更新球队信息

// 比赛相关API
GET  /api/matches          # 获取比赛列表
POST /api/matches          # 发布比赛（管理员）
PUT  /api/matches/{id}     # 更新比赛信息（管理员）
DELETE /api/matches/{id}   # 取消比赛（管理员）

// 报名相关API
POST /api/registrations    # 报名比赛
DELETE /api/registrations/{id}  # 取消报名
GET  /api/registrations/my      # 获取我的报名
```

## 项目结构

### 后端目录结构
```
src/main/java/com/football/
├── controller/          # 控制器层
├── service/            # 服务层
├── mapper/             # MyBatis映射器
├── entity/             # 实体类
├── dto/                # 数据传输对象
├── config/             # 配置类
├── common/             # 公共类（工具、常量、异常等）
└── security/           # 安全配置

src/main/resources/
├── mapper/             # MyBatis XML映射文件
├── application.yml     # 配置文件
└── db/migration/       # 数据库脚本（可选）
```

### 前端目录结构
```
src/
├── components/         # 公共组件
├── views/              # 页面组件
├── router/             # 路由配置
├── stores/             # Pinia状态管理
├── api/                # API请求封装
├── utils/              # 工具函数
├── assets/             # 静态资源
├── styles/             # 全局样式
└── layouts/            # 布局组件
```

# 常用命令 (Commands)
- **后端启动**: `mvn spring-boot:run`
- **前端安装**: `npm install`
- **前端启动**: `npm run dev`
- **前端打包**: `npm run build`

### 后端开发命令
```bash
# 进入后端目录
cd back/football

# 运行开发服务器
mvn spring-boot:run

# 编译项目
mvn clean compile

# 运行测试
mvn test

# 打包项目
mvn clean package
```

### 前端开发命令
```bash
# 进入前端目录
cd front/football

# 安装依赖
npm install

# 运行开发服务器
npm run dev

# 构建生产版本
npm run build

# 预览生产构建
npm run serve
```

## 核心功能实现要点

### 身份认证与授权
- 使用JWT token进行身份认证
- 基于角色的访问控制（RBAC）
- 前端路由守卫，根据用户角色控制页面访问
- API请求拦截器，自动添加token

### 状态管理
- 用户登录状态存储在Pinia中
- 比赛数据和报名状态集中管理
- 响应式数据更新，自动同步UI

### 用户体验
- 使用Element Plus提供统一的UI体验
- 添加加载状态和错误处理
- 表单验证和用户友好的错误提示
- 响应式设计，支持移动端访问

## 测试要点
- 后端单元测试覆盖核心业务逻辑
- API接口测试
- 前端组件测试
- 端到端测试主要用户流程