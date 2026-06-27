# UAS 统一认证系统

基于 Spring Boot 3 + Sa-Token + OAuth2 的统一认证授权系统。

## 项目结构

```
├── uas-admin/                # 后台管理模块（端口 8080）
│   ├── src/main/java/        # Java 后端代码
│   └── src/main/resources/   # 配置文件、SQL、Mapper XML
├── uas-auth/                  # 认证授权模块
├── uas-common/                # 公共工具模块
├── uas-frontend/              # 前端管理页面（Vue 3 + Vite）
├── uas-snake-game/            # 贪吃蛇小游戏（OAuth2 第三方应用示例）
├── sql/                       # 数据库脚本
│   └── recreate.sql           # 【推荐】一键重建所有表 + 初始化数据
├── pom.xml                    # Maven 父工程
└── README.md
```

## 技术栈

| 组件 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 3.2.0 |
| JDK | Java | 17 |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis | - |
| 消息队列 | RabbitMQ |（可选）|
| ORM | MyBatis-Plus | 3.5.5 |
| 权限认证 | Sa-Token | 1.39.0 |
| 验证码 | AJ-Captcha | 1.3.0 |
| API 文档 | Knife4j | 4.4.0 |
| 前端 | Vue 3 + Vite | - |
| UI 组件 | Element Plus | - |
| 第三方应用示例 | Node.js + Express | - |

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis
- Node.js 18+（前端）
- RabbitMQ（可选，不启用可注释配置）

### 1. 创建数据库并初始化表结构

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS `uas_system` DEFAULT CHARSET utf8mb4;
```

```bash
# 执行重建脚本（一键建表 + 初始化数据）
mysql -u root -p uas_system < sql/recreate.sql
```

> 也可按需单独执行 `sql/` 目录下的单个 SQL 文件。

### 2. 配置数据库及中间件连接

修改 `uas-admin/src/main/resources/application.yml` 中以下配置：

```yaml
spring:
  datasource:
    username: root          # 数据库用户名
    password: root          # 数据库密码
    url: jdbc:mysql://localhost:3306/uas_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai

  data:
    redis:
      host: localhost       # Redis 地址
      port: 6379            # Redis 端口
      password:             # Redis 密码（如无则留空）

  rabbitmq:
    host: localhost         # RabbitMQ 地址（如果不使用可注释相关代码）
    port: 5672
    username: guest
    password: guest
```

### 3. 启动后端

```bash
# 编译打包
mvn clean package -DskipTests

# 启动后台管理模块
cd uas-admin
mvn spring-boot:run
```

启动后访问：
- API 文档：http://localhost:8080/swagger-ui.html
- Knife4j：http://localhost:8080/doc.html

### 4. 启动前端

```bash
cd uas-frontend
npm install
npm run dev
```

启动后访问：http://localhost:5173

### 5. 启动第三方应用示例（可选）

贪吃蛇小游戏作为 OAuth2 第三方应用示例：

```bash
cd uas-snake-game
npm install
npm start
```

启动后访问：http://localhost:8081

## 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 系统管理员 |
| test | 123456 | 普通用户 |

## 页面地址

| 页面 | 地址 |
|------|------|
| 登录页 | http://localhost:5173/login |
| 用户管理 | http://localhost:5173/ |
| 应用列表 | http://localhost:5173/apps |
| 登录日志 | http://localhost:5173/login-logs |

## OAuth2 授权流程

系统支持标准的 OAuth2 授权码模式（Authorization Code）：

1. 访问第三方应用（如贪吃蛇小游戏：http://localhost:8081）
2. 点击"登录"，跳转至认证中心
3. 输入用户名密码完成登录
4. 授权应用获取用户信息
5. 跳转回第三方应用，完成认证

OAuth 相关配置在 `application.yml` 中：

```yaml
oauth:
  frontend-url: http://localhost:5176   # OAuth 授权回调地址
```

## 开发指南

### 代码生成

使用 MyBatis-Plus 的代码生成器可快速生成 Mapper、Service、Controller 层代码。

### 新增模块

在父 `pom.xml` 中添加模块声明：

```xml
<modules>
    <module>uas-admin</module>
    <module>uas-common</module>
    <module>uas-auth</module>
</modules>
```
