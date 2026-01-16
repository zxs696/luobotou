# 企业级打地鼠游戏项目

## 项目概述

这是一个基于前后端分离架构的企业级打地鼠游戏项目，采用现代化的技术栈，实现了完整的用户认证、游戏逻辑、排行榜等功能。

## 技术栈

### 后端
- **框架**: Spring Boot 3.5.9
- **ORM**: MyBatis 3.0.5
- **数据库**: MySQL 8.0
- **缓存**: Redis
- **认证**: JWT (jjwt 0.11.5)
- **构建工具**: Maven

### 前端
- **框架**: Vue 3.5.24
- **路由**: Vue Router 4.6.4
- **状态管理**: Pinia 3.0.4
- **UI组件库**: Element Plus 2.13.1
- **HTTP客户端**: Axios 1.13.2
- **构建工具**: Vite 7.2.4

## 项目结构

### 后端结构
```
luobotou-server/
├── src/main/java/com/it/luobotou/
│   ├── common/              # 公共类
│   │   └── Result.java     # 统一响应结果
│   ├── config/             # 配置类
│   │   ├── CorsConfig.java
│   │   ├── RedisConfig.java
│   │   └── WebConfig.java
│   ├── controller/         # 控制器层
│   │   ├── AuthController.java
│   │   ├── GameController.java
│   │   ├── LeaderboardController.java
│   │   └── UserController.java
│   ├── dto/               # 数据传输对象
│   │   ├── request/       # 请求DTO
│   │   └── response/      # 响应DTO
│   ├── entity/            # 实体类
│   │   ├── GameConfig.java
│   │   ├── GameRecord.java
│   │   ├── Leaderboard.java
│   │   └── User.java
│   ├── exception/         # 异常处理
│   │   └── GlobalExceptionHandler.java
│   ├── interceptor/       # 拦截器
│   │   └── JwtInterceptor.java
│   ├── mapper/            # 数据访问层
│   │   ├── GameConfigMapper.java
│   │   ├── GameRecordMapper.java
│   │   ├── LeaderboardMapper.java
│   │   └── UserMapper.java
│   ├── service/           # 业务逻辑层
│   │   ├── AuthService.java
│   │   ├── GameService.java
│   │   ├── LeaderboardService.java
│   │   └── UserService.java
│   ├── util/              # 工具类
│   │   └── JwtUtil.java
│   └── LuobotouServerApplication.java
└── src/main/resources/
    ├── application.yml      # 应用配置
    └── schema.sql         # 数据库初始化脚本
```

### 前端结构
```
luobotou-web/
├── src/
│   ├── api/               # API接口
│   │   ├── auth.js
│   │   ├── game.js
│   │   └── leaderboard.js
│   ├── assets/            # 静态资源
│   │   ├── IMG_20260113_091515.jpg
│   │   ├── IMG_20260113_091538.png
│   │   ├── IMG_20260113_091554.png
│   │   └── IMG_20260113_091605.png
│   ├── components/        # 组件
│   │   ├── common/        # 公共组件
│   │   │   ├── LoginForm.vue
│   │   │   └── RegisterForm.vue
│   │   ├── game/         # 游戏组件
│   │   │   ├── GameBoard.vue
│   │   │   ├── Mole.vue
│   │   │   ├── ScoreBoard.vue
│   │   │   └── Timer.vue
│   │   └── ui/           # UI组件
│   │       ├── Footer.vue
│   │       ├── Header.vue
│   │       └── Loading.vue
│   ├── router/            # 路由配置
│   │   └── index.js
│   ├── stores/            # 状态管理
│   │   ├── config.js
│   │   ├── game.js
│   │   └── user.js
│   ├── utils/             # 工具函数
│   │   └── request.js
│   ├── views/             # 页面
│   │   ├── Game.vue
│   │   ├── Home.vue
│   │   ├── Leaderboard.vue
│   │   ├── Login.vue
│   │   └── UserCenter.vue
│   ├── App.vue
│   └── main.js
└── package.json
```

## 数据库设计

### 核心表结构

#### users (用户表)
- 存储用户基本信息
- 包含用户名、密码（加密）、昵称、头像等字段
- 支持邮箱和手机号

#### game_records (游戏记录表)
- 记录每次游戏的详细信息
- 包含分数、命中次数、未命中次数、命中率等
- 支持不同难度和游戏模式

#### leaderboard (排行榜表)
- 存储用户在不同难度下的最高分
- 使用唯一索引确保每个用户在每个难度下只有一条记录
- 支持实时排名查询

#### game_config (游戏配置表)
- 存储用户自定义游戏配置
- 包含难度、地鼠出现时长、游戏时长等
- 支持默认配置和用户自定义配置

## 核心功能

### 用户认证
- 用户注册（用户名、密码、昵称、邮箱）
- 用户登录（JWT Token认证）
- 个人信息管理
- 密码修改

### 游戏功能
- 游戏开始/暂停/继续/结束
- 地鼠随机出现
- 分数计算（基础分+连击加成）
- 倒计时功能
- 难度选择（简单/中等/困难）
- 游戏配置保存

### 排行榜
- 按难度分类的排行榜
- 实时排名查询
- 用户排名显示
- Redis缓存优化

### 用户中心
- 个人信息展示
- 游戏历史记录
- 统计数据（游戏次数、最高分）
- 资料编辑

## API接口

### 认证接口
- POST /api/auth/register - 用户注册
- POST /api/auth/login - 用户登录

### 用户接口
- GET /api/user/info - 获取用户信息
- PUT /api/user/info - 更新用户信息
- PUT /api/user/password - 修改密码

### 游戏接口
- POST /api/game/submit - 提交游戏分数
- GET /api/game/history - 获取游戏历史
- GET /api/game/history/count - 获取游戏记录数
- GET /api/game/config - 获取游戏配置
- PUT /api/game/config - 更新游戏配置

### 排行榜接口
- GET /api/leaderboard - 获取排行榜
- GET /api/leaderboard/rank - 获取用户排名

## 游戏规则

### 分数计算
- 基础分：每次命中得10分
- 连击加成：每5连击额外加5分
- 难度加成：困难模式有额外加成

### 难度设置
- **简单**: 地鼠出现3000ms，间隔2000ms
- **中等**: 地鼠出现2000ms，间隔1500ms
- **困难**: 地鼠出现1000ms，间隔800ms

### 游戏时长
- 默认60秒，可配置30-300秒

## 部署说明

### 后端部署
1. 创建MySQL数据库并执行schema.sql
2. 配置application.yml中的数据库连接信息
3. 安装Redis并启动服务
4. 运行Maven打包命令: `mvn clean package`
5. 运行JAR文件: `java -jar luobotou-server.jar`

### 前端部署
1. 安装依赖: `npm install`
2. 开发环境运行: `npm run dev`
3. 生产环境构建: `npm run build`
4. 将dist目录部署到Web服务器

## 特色功能

1. **响应式设计**: 支持PC和移动端
2. **动画效果**: 流畅的游戏动画和交互反馈
3. **音效支持**: 可开关的游戏音效
4. **数据持久化**: 游戏记录和配置持久化存储
5. **缓存优化**: Redis缓存排行榜数据
6. **JWT认证**: 安全的用户认证机制
7. **参数校验**: 完整的请求参数验证
8. **异常处理**: 统一的异常处理机制
9. **日志记录**: 完善的日志系统
10. **代码规范**: 遵循最佳实践和代码规范

## 开发者

- 项目基于企业级标准开发
- 采用分层架构设计
- 完整的前后端分离
- 支持扩展和维护

## 许可证

MIT License
