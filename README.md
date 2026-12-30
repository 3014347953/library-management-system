# 图书馆借阅管理系统

> 课程：工业互联网应用系统后端技术（开放性考试 / 课程设计）
> 完成日期：2026 年 12 月 27 日
> 代码仓库：<https://github.com/3014347953/library-management-system>（公开仓库，教师/助教可直接访问；如需协作权限可在 Settings → Collaborators 添加）
> 现场演示脚本：[docs/演示脚本.md](docs/演示脚本.md)

前后端分离的图书馆借阅管理系统。后端基于 **Spring Boot 3 + Spring Security + JWT + MyBatis-Plus + MySQL**，实现了完整的登录认证体系、基于角色的访问控制（RBAC，后端强制校验）、跨角色借阅状态流转、防水平越权、分页搜索与统一异常处理；前端为 **Vue 3 + Element Plus**，用于调用后端接口完成现场演示。

---

## 目录

1. [项目简介](#1-项目简介)
2. [信息表](#2-信息表)
3. [技术栈](#3-技术栈)
4. [系统架构](#4-系统架构)
5. [RBAC 设计](#5-rbac-设计)
6. [数据库设计](#6-数据库设计)
7. [功能清单](#7-功能清单)
8. [接口文档](#8-接口文档)
9. [本地运行步骤](#9-本地运行步骤)
10. [演示账号](#10-演示账号)
11. [第三方代码声明](#11-第三方代码声明)
12. [AI 使用说明与核心提示词](#12-ai-使用说明与核心提示词)

---

## 1. 项目简介

- **题目名称**：图书馆借阅管理系统
- **解决的问题**：面向高校/小型图书馆，提供图书的馆藏管理与读者借阅的线上审批流程，替代手工登记；通过角色权限控制，使读者、图书管理员、系统管理员各司其职。
- **目标用户**：
  - **读者（READER）**：浏览图书、提交借阅申请、查看并取消自己的借阅记录。
  - **图书管理员（LIBRARIAN）**：管理图书与分类，审批借出、驳回、确认归还，标记逾期。
  - **超级管理员（SUPER_ADMIN）**：用户与角色管理、权限分配，拥有全部权限。

## 2. 信息表

| 姓名   | 学号         | 班级               | 负责模块 | 主要文件/目录                                                                 |
| ------ | ------------ | ------------------ | -------- | ----------------------------------------------------------------------------- |
| 邵佳露 | 24219111312  | 24 计算机科学与技术 | 全部     | `library-backend/`（后端全部模块）、`library-frontend/`（前端演示）、`sql/` |

## 3. 技术栈

| 层次   | 技术                          | 版本      | 说明                                  |
| ------ | ----------------------------- | --------- | ------------------------------------- |
| 前端   | Vue                           | 3.5.x     | 仅用于调用后端接口完成演示            |
| 前端   | Vite                          | 8.x       | 构建工具                              |
| 前端   | Element Plus                  | 最新      | UI 组件库                             |
| 前端   | Vue Router / Axios            | 4.x / 最新 | 路由与 HTTP 客户端                    |
| 后端   | JDK                           | 17        | Spring Boot 3 要求                    |
| 后端   | Spring Boot                   | 3.3.5     | 主框架                                |
| 后端   | Spring Security               | 6.x       | 认证与权限                            |
| 后端   | JWT (jjwt)                    | 0.12.6    | 无状态 Token                          |
| 后端   | MyBatis-Plus                  | 3.5.7     | ORM（含分页插件、逻辑删除、自动填充） |
| 后端   | SpringDoc OpenAPI             | 2.6.0     | Swagger 接口文档                      |
| 后端   | Bean Validation               | —         | 后端参数校验                          |
| 数据库 | MySQL                         | 8.x       | 持久化数据库                          |
| 工具   | Maven                         | 3.9.x     | 后端构建                              |
| 版本   | GitHub / GitLab               | —         | 代码管理                              |

## 4. 系统架构

### 4.1 总体架构图

```mermaid
flowchart LR
  Browser[浏览器<br/>Vue3 前端 :5173] -->|HTTP + JWT /api| Backend[Spring Boot 后端 :8080]
  Backend -->|JDBC| MySQL[(MySQL 8<br/>library_db)]
  Backend -->|运行时生成| Swagger[Swagger UI<br/>/api/swagger-ui.html]
  style Browser fill:#e1f5fe
  style Backend fill:#fff3e0
  style MySQL fill:#e8f5e9
```

### 4.2 后端分层与包结构

严格遵循 MVC 分层：Controller 只做参数接收与返回，业务逻辑在 Service，数据访问在 Mapper；使用 DTO/VO，不直接把数据库实体返回前端。

```
library-backend/src/main/java/com/example/library
├── LibraryApplication.java        # 启动类（含 @MapperScan、@EnableScheduling）
├── common/
│   ├── result/                    # Result / ResultCode / PageResult（统一返回）
│   ├── exception/                 # BusinessException + GlobalExceptionHandler
│   └── constants/                 # RoleConstants
├── config/                        # SecurityConfig、MyBatisPlusConfig、WebConfig(CORS)、OpenApiConfig、MyMetaObjectHandler
├── security/                      # JwtTokenProvider、JwtAuthenticationFilter、CustomUserDetails、UserDetailsServiceImpl、SecurityUtils、401/403 处理器
├── controller/                    # 接口层（RESTful + @PreAuthorize）
├── service/                       # 业务层
├── mapper/                        # 数据层（MyBatis-Plus BaseMapper）
├── entity/                        # 数据库实体
├── dto/                           # 请求对象（含参数校验注解）
├── vo/                            # 响应对象
└── enums/                         # BorrowStatus 借阅状态枚举
```

请求处理链路：`Filter → Controller(@Valid) → Service → Mapper → MySQL`。

### 4.3 登录 → 携带 Token → 权限校验 完整流程

```mermaid
sequenceDiagram
  autonumber
  participant C as 前端
  participant F as JwtAuthenticationFilter
  participant U as UserDetailsServiceImpl(查库)
  participant A as SecurityContext
  participant Ctrl as Controller(@PreAuthorize)
  participant Svc as Service
  C->>Ctrl: POST /auth/login (用户名+密码)
  Ctrl->>Svc: 认证 (AuthenticationManager)
  Svc->>U: loadUserByUsername
  U-->>Svc: CustomUserDetails(用户+角色+权限)
  Svc-->>C: 200 { token }
  Note over C,Svc: 后续请求都带上 Authorization: Bearer <token>
  C->>F: GET /books (携带 Token)
  F->>F: 校验 JWT 签名 + 过期时间
  F->>U: 按 username 加载最新用户/角色/权限
  U-->>F: CustomUserDetails
  F->>F: 校验 tokenVersion == 数据库值 & 账号启用
  alt 校验通过
    F->>A: 写入 Authentication(含权限列表)
    A->>Ctrl: 放行
    Ctrl->>Ctrl: @PreAuthorize("hasAuthority('book:list')")
    alt 有权限
      Ctrl->>Svc: 业务处理
      Svc-->>C: 200 { code, message, data }
    else 无权限
      Ctrl-->>C: 403 { code:403, message:"无权限访问" }
    end
  else 过期/版本号不一致/被禁用
    F-->>C: 401 { code:401 }
  end
```

> **退出登录使旧 Token 失效**：`/auth/logout` 将用户 `token_version + 1`。JWT 中携带了签发时的 `tokenVersion`，过滤器每次请求都与数据库比对，不一致则不建立认证 → 旧 Token 调任何接口都返回 401（无需 Redis/黑名单）。

## 5. RBAC 设计

### 5.1 角色列表（≥3 个角色）

| 角色编码     | 角色名称   | 说明                                                       |
| ------------ | ---------- | ---------------------------------------------------------- |
| SUPER_ADMIN  | 超级管理员 | 拥有全部权限，负责用户/角色/权限管理                       |
| LIBRARIAN    | 图书管理员 | 管理图书分类与图书，审批借阅（借出/驳回/归还/标记逾期）   |
| READER       | 读者       | 浏览图书、提交借阅、管理自己的借阅记录（注册默认角色）     |

### 5.2 角色 × 权限 矩阵（接口/操作级权限）

权限均为 `模块:操作` 形式，细分到接口级别。✅ 表示该角色拥有此权限。

| 权限编码                | 说明           | SUPER_ADMIN | LIBRARIAN | READER |
| ----------------------- | -------------- | :---------: | :-------: | :----: |
| user:list               | 用户列表       |      ✅      |           |        |
| user:create             | 新增用户       |      ✅      |           |        |
| user:update             | 更新用户       |      ✅      |           |        |
| user:delete             | 删除用户       |      ✅      |           |        |
| user:status             | 启用/禁用用户  |      ✅      |           |        |
| user:assignRole         | 分配角色       |      ✅      |           |        |
| role:list               | 角色列表       |      ✅      |           |        |
| role:create             | 新增角色       |      ✅      |           |        |
| role:update             | 更新角色       |      ✅      |           |        |
| role:delete             | 删除角色       |      ✅      |           |        |
| role:assignPermission   | 分配权限       |      ✅      |           |        |
| permission:list         | 权限列表       |      ✅      |    ✅     |        |
| category:list           | 分类列表       |      ✅      |    ✅     |   ✅   |
| category:create         | 新增分类       |      ✅      |    ✅     |        |
| category:update         | 更新分类       |      ✅      |    ✅     |        |
| category:delete         | 删除分类       |      ✅      |    ✅     |        |
| book:list               | 图书列表       |      ✅      |    ✅     |   ✅   |
| book:view               | 图书详情       |      ✅      |    ✅     |   ✅   |
| book:create             | 新增图书       |      ✅      |    ✅     |        |
| book:update             | 更新图书       |      ✅      |    ✅     |        |
| book:delete             | 删除图书       |      ✅      |    ✅     |        |
| borrow:create           | 提交借阅       |      ✅      |           |   ✅   |
| borrow:list             | 借阅列表       |      ✅      |    ✅     |   ✅   |
| borrow:listAll          | 查看全部借阅   |      ✅      |    ✅     |        |
| borrow:view             | 借阅详情       |      ✅      |    ✅     |   ✅   |
| borrow:approve          | 批准借出       |      ✅      |    ✅     |        |
| borrow:reject           | 驳回借阅       |      ✅      |    ✅     |        |
| borrow:return           | 确认归还       |      ✅      |    ✅     |        |
| borrow:cancel           | 取消借阅       |      ✅      |           |   ✅   |

### 5.3 权限校验在代码中的实现位置

| 校验点                 | 实现位置                                                                                                  | 效果                                                       |
| ---------------------- | --------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------- |
| 接口级权限强制校验     | 各 `Controller` 方法上的 `@PreAuthorize("hasAuthority('xxx')")`（`config/SecurityConfig` 开启 `@EnableMethodSecurity`） | 绕过前端直接调接口，无权限返回 **403**                     |
| 认证与 Token 失效      | `security/JwtAuthenticationFilter` + `JwtTokenProvider`；登出/改密递增 `sys_user.token_version`          | 未登录/旧 Token 返回 **401**；退出后旧 Token 立即失效      |
| 权限实时生效           | `security/UserDetailsServiceImpl` 每次请求都从数据库加载最新角色与权限                                    | 管理员修改权限后，用户重新请求即按新权限生效               |
| 数据归属校验（防越权） | `service/BorrowService.checkOwner()`：普通用户只能查看/操作 `user_id == 当前用户` 的记录                  | 改请求中的 ID 不能越权操作他人数据，越权抛 **403**         |
| 状态流转合法性         | `service/BorrowService` 的状态机：只允许约定的状态跳转，非法跳转抛 `ILLEGAL_STATUS_TRANSITION`           | 后端拒绝非法的状态变更                                     |

权限编码从数据库 `sys_permission` 加载，**不写死在代码里**；管理员可通过“分配权限”接口实时调整。

## 6. 数据库设计

### 6.1 ER 图

共 **8 张表**：RBAC 5 张 + 业务 3 张（图书分类、图书、借阅记录）。

```mermaid
erDiagram
  sys_user ||--o{ sys_user_role : "拥有"
  sys_role ||--o{ sys_user_role : "分配给"
  sys_role ||--o{ sys_role_permission : "拥有"
  sys_permission ||--o{ sys_role_permission : "授予"
  book_category ||--o{ book : "包含"
  sys_user ||--o{ borrow_record : "借阅"
  book ||--o{ borrow_record : "被借阅"

  sys_user {
    bigint id PK
    varchar username UK
    varchar password "BCrypt 哈希"
    varchar nickname
    varchar email
    varchar phone
    tinyint status
    int token_version
    tinyint deleted
    datetime created_at
    datetime updated_at
  }
  sys_role {
    bigint id PK
    varchar role_code UK
    varchar role_name
    varchar description
  }
  sys_permission {
    bigint id PK
    varchar permission_code UK
    varchar permission_name
    varchar resource_type
  }
  borrow_record {
    bigint id PK
    bigint user_id FK
    bigint book_id FK
    date borrow_date
    date due_date
    date return_date
    varchar status
    varchar remark
  }
```

### 6.2 表用途说明

| 表名              | 用途                                                                 | 关键约束                                     |
| ----------------- | -------------------------------------------------------------------- | -------------------------------------------- |
| sys_user          | 系统用户，密码 BCrypt 哈希存储，`token_version` 用于 Token 失效       | `username` 唯一；`deleted` 逻辑删除          |
| sys_role          | 角色（SUPER_ADMIN / LIBRARIAN / READER）                             | `role_code` 唯一                             |
| sys_permission    | 接口/操作级权限（如 `book:create`）                                  | `permission_code` 唯一                       |
| sys_user_role     | 用户-角色多对多关联（一个用户可拥有多个角色）                        | 联合主键 `(user_id, role_id)`                |
| sys_role_permission | 角色-权限多对多关联                                                 | 联合主键 `(role_id, permission_id)`          |
| book_category     | 图书分类（业务实体）                                                 | `name` 唯一                                  |
| book              | 图书（业务实体），一个分类下有多本图书（一对多）                     | `category_id` 索引；`deleted` 逻辑删除       |
| borrow_record     | 借阅记录（业务实体），一个用户/一本图书对应多条记录（一对多），有状态流转 | `user_id`/`book_id`/`status` 索引            |

所有业务表与 RBAC 表均含 `created_at` / `updated_at`（由 MyBatis-Plus 自动填充）。

建表脚本见 [`sql/schema.sql`](library-backend/sql/schema.sql)，种子数据见 [`sql/data.sql`](library-backend/sql/data.sql)。

## 7. 功能清单

### 按角色已实现功能

**超级管理员（SUPER_ADMIN）**
- 用户管理：增删改查、启用/禁用、分配角色
- 角色管理：增删改查、分配权限
- 权限列表查询
- 图书分类、图书的完整 CRUD
- 借阅审批全部操作 + 查看所有借阅记录
- 图书/借阅的分页与搜索

**图书管理员（LIBRARIAN）**
- 图书分类、图书的完整 CRUD
- 借阅审批：批准借出、驳回、确认归还、标记逾期
- 查看所有用户的借阅记录（支持按用户/状态/关键词筛选）
- 图书分页搜索

**读者（READER）**
- 浏览图书列表（关键词/分类搜索）
- 提交借阅申请
- 查看自己的借阅记录、取消待借出的申请

**公共（所有登录用户）**
- 登录 / 注册（新用户默认 READER）/ 退出登录
- 修改自己的密码
- 查询当前用户信息（含角色与权限列表，`/auth/me`）

### 借阅状态流转（跨角色，后端控制）

```
读者提交 → PENDING(待借出)
              ├─ 管理员批准 → BORROWED(已借出) ── 管理员确认归还 → RETURNED(已归还)
              │                              └─ 超期未还 → OVERDUE(已逾期) ── 归还 → RETURNED
              ├─ 管理员驳回 → REJECTED(已驳回)
              └─ 读者取消   → CANCELED(已取消)
```
非法状态跳转（如直接把已归还改成已借出）会被后端拒绝，返回“非法的状态流转”。

### 已知问题 / 未实现
- 用户、角色的**前端页面**未做编辑表单（后端接口完整可用），现场演示这部分通过 **Swagger UI** 或 Postman 调用接口完成。
- 未引入 Redis；Token 失效采用 `token_version` 版本号方案（满足任务书“JWT 加入黑名单/版本号失效”要求）。
- 图书封面、附件上传未实现（`cover_url` 仅存字符串 URL）。

### 开发过程中的问题与修复记录
| 问题现象 | 定位过程 | 解决方式 |
| --- | --- | --- |
| 登录页提示「未登录或登录已过期」，始终无法登录 | 用 Postman 直接调 `/auth/login` 与 `/auth/me` 均返回 200，说明后端无问题；核对 `views/Login.vue` 发现先调用 `getMe()`、后执行 `setAuth()`，请求拦截器读不到 Token，`/auth/me` 无 `Authorization` 头 → 401 | 调整顺序：登录成功后先 `setAuth(token)` 落 Token，再请求 `getMe()` 并 `setUser()` |
| 后端启动日志提示 `SysUserRole` / `SysRolePermission` 无 `@TableId` | MyBatis-Plus 对联合主键表无法生成 `xxById` 方法 | 关联表只使用条件构造器做增删查，功能不受影响，保留联合主键 |

## 8. 接口文档

- **Swagger UI 在线文档**：后端启动后访问 <http://localhost:8080/api/swagger-ui.html>（可在线调试，支持在右上角填入 `Bearer <token>`）。
- OpenAPI JSON：<http://localhost:8080/api/v3/api-docs>

### 接口列表摘要

| 模块   | 方法   | 路径                          | 说明                 | 所需权限              |
| ------ | ------ | ----------------------------- | -------------------- | --------------------- |
| 认证   | POST   | /auth/login                   | 登录                 | 公开                  |
| 认证   | POST   | /auth/register                | 注册（默认 READER）  | 公开                  |
| 认证   | POST   | /auth/logout                  | 退出（旧 Token 失效）| 登录                  |
| 认证   | GET    | /auth/me                      | 当前用户信息         | 登录                  |
| 用户   | GET    | /users                        | 分页查询用户         | user:list             |
| 用户   | GET    | /users/{id}                   | 用户详情             | user:list             |
| 用户   | POST   | /users                        | 新增用户             | user:create           |
| 用户   | PUT    | /users/{id}                   | 更新用户             | user:update           |
| 用户   | PATCH  | /users/{id}/status            | 启用/禁用            | user:status           |
| 用户   | DELETE | /users/{id}                   | 删除用户             | user:delete           |
| 用户   | PUT    | /users/assign-roles           | 分配角色             | user:assignRole       |
| 用户   | PUT    | /users/password               | 修改自己密码         | 登录                  |
| 角色   | GET    | /roles                        | 角色列表             | role:list             |
| 角色   | GET    | /roles/{id}                   | 角色详情             | role:list             |
| 角色   | POST   | /roles                        | 新增角色             | role:create           |
| 角色   | PUT    | /roles/{id}                   | 更新角色             | role:update           |
| 角色   | DELETE | /roles/{id}                   | 删除角色             | role:delete           |
| 角色   | PUT    | /roles/assign-permissions     | 分配权限             | role:assignPermission |
| 权限   | GET    | /permissions                  | 权限列表             | permission:list       |
| 分类   | GET/POST/PUT/DELETE | /categories[/{id}]  | 分类 CRUD            | category:*            |
| 图书   | GET    | /books                        | 分页+搜索图书        | book:list             |
| 图书   | GET    | /books/{id}                   | 图书详情             | book:view             |
| 图书   | POST   | /books                        | 新增图书             | book:create           |
| 图书   | PUT    | /books/{id}                   | 更新图书             | book:update           |
| 图书   | DELETE | /books/{id}                   | 删除图书             | book:delete           |
| 借阅   | POST   | /borrows                      | 读者提交借阅         | borrow:create         |
| 借阅   | GET    | /borrows                      | 分页+筛选借阅        | borrow:list / listAll |
| 借阅   | GET    | /borrows/{id}                 | 借阅详情             | borrow:view / listAll |
| 借阅   | PUT    | /borrows/{id}/approve         | 批准借出             | borrow:approve        |
| 借阅   | PUT    | /borrows/{id}/reject          | 驳回                 | borrow:reject         |
| 借阅   | PUT    | /borrows/{id}/return          | 确认归还             | borrow:return         |
| 借阅   | PUT    | /borrows/{id}/cancel          | 读者取消（仅本人）   | borrow:cancel         |
| 借阅   | PUT    | /borrows/mark-overdue         | 标记逾期             | borrow:return         |

> 所有需登录接口统一在请求头携带 `Authorization: Bearer <token>`。无权限返回 `403`，未登录/Token 失效返回 `401`，统一返回格式 `{code, message, data}`。

## 9. 本地运行步骤

> 预计 10–15 分钟可跑起来。

### 环境要求
- JDK **17+**
- Maven **3.8+**
- MySQL **8.x**
- Node.js **18+**（运行前端）

### 步骤 1：建库
```bash
# 在 MySQL 中执行（会自动创建 library_db 库 + 8 张表 + 种子数据）
mysql -uroot -proot < library-backend/sql/schema.sql
mysql -uroot -proot library_db < library-backend/sql/data.sql
```
> 如你的 MySQL 账号密码不是 `root/root`，修改 `library-backend/src/main/resources/application.yml` 中的 `spring.datasource.username/password`。

### 步骤 2：启动后端
```bash
cd library-backend
mvn spring-boot:run
```
后端启动后监听 `8080`，接口前缀 `/api`。
验证：浏览器打开 <http://localhost:8080/api/swagger-ui.html> 能看到接口文档即成功。

### 步骤 3：启动前端
```bash
cd library-frontend
npm install
npm run dev
```
前端启动后访问 <http://localhost:5173>，已配置 `/api` 代理到后端 `8080` 端口，可直接登录演示。

### 快速演示流程
1. 用 `reader / Reader@123` 登录 → 图书管理 → 借阅一本图书 → “我的借阅”出现一条 **待借出** 记录。
2. 退出，用 `librarian / Lib@12345` 登录 → “借阅审批” → 对该记录点 **批准**（变为 **已借出**，图书可借库存 -1）。
3. 读者登录可看到状态变为 **已借出**；管理员点 **确认归还** → 变为 **已归还**，库存 +1。
4. 权限验证：用 `reader` 账号在浏览器控制台/Postman 直接调 `DELETE /api/users/1`，应返回 **403**。
5. 退出失效验证：reader 登录后把 Token 复制到 Postman，调用 `/api/auth/logout`，再用旧 Token 调 `/api/auth/me`，应返回 **401**。

> 完整的现场演示口令、实测返回结果与答辩速答，见 [docs/演示脚本.md](docs/演示脚本.md)。

## 10. 演示账号

| 角色       | 用户名    | 密码        | 权限范围                 |
| ---------- | --------- | ----------- | ------------------------ |
| 超级管理员 | admin     | Admin@123   | 全部权限                 |
| 图书管理员 | librarian | Lib@12345   | 图书管理 + 借阅审批      |
| 读者       | reader    | Reader@123  | 浏览图书 + 自己的借阅    |

> 密码在数据库中均以 **BCrypt** 加盐哈希存储，任何接口都不会返回密码字段。

## 11. 第三方代码声明

- **Spring Boot / Spring Security / MyBatis-Plus / jjwt / SpringDoc**：作为依赖引入，遵循各自开源协议（Apache 2.0 等），仅使用其 API，未拷贝源码。
- **Element Plus**：前端 UI 组件库，MIT 协议，作为依赖引入。
- **前端脚手架**：使用 `create-vite` 生成 Vue 3 初始模板，其余页面/逻辑均为自行编写。
- **参考设计**：RBAC 五表模型与 JWT 过滤器的设计参考了通用 Spring Security 最佳实践，权限、登录、业务代码均为自行实现，未使用若依（RuoYi）、JeecgBoot、Pig 等现成全栈脚手架。

## 12. AI 使用说明与核心提示词

使用了 **Trae（内置 AI 编程助手）** 辅助开发，主要用于：搭建工程骨架、生成实体/DTO/VO、编写 JWT 与 RBAC 代码、前端页面生成、撰写文档。所有生成代码均经过人工审查、调整和编译验证（后端 `mvn compile`、前端 `npm run build` 均通过）。

核心提示词原文、对应生成的代码文件以及人工修改说明，见 [docs/prompts.md](docs/prompts.md)。
