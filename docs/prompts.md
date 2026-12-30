# AI 使用说明与核心提示词

## 使用的 AI 工具

- **豆包（Doubao）AI 编程助手**：用于工程脚手架搭建、后端核心代码生成、前端页面生成、文档撰写与代码审查。
- 辅助工具：Python（生成演示账号的 BCrypt 密码哈希）、Maven/Node（本地编译与运行验证）。

## 用在哪些模块

| 模块                 | AI 参与内容                                                     |
| -------------------- | ---------------------------------------------------------------- |
| 工程骨架与配置       | 生成 `pom.xml`、`application.yml`、启动类、各 Config 类           |
| 认证与安全           | 生成 JWT 工具/过滤器、Spring Security 配置、UserDetails、401/403 |
| RBAC                 | 生成用户/角色/权限的实体、Mapper、Service、Controller            |
| 业务模块             | 生成图书、借阅（状态机、防越权、分页搜索）的 Service/Controller  |
| 前端                 | 生成 Vue 3 页面（登录、图书、我的借阅、借阅审批、用户）          |
| 文档                 | 生成 README、SQL 脚本、ER 图/架构图                              |
| 验证                 | 运行 `mvn compile`、`npm run build`，根据报错修复                |

## 核心提示词原文（节选）

> 以下为本次开发中驱动核心代码生成的关键提示词（已去除与任务无关的寒暄），每条标注对应代码文件与人工修改说明。

---

### 提示词 1：整体需求与技术选型

> "我要做图书馆借阅管理系统的课程设计，后端用 Spring Boot 3 + MyBatis-Plus + MySQL，需要完整的登录认证、RBAC 五表权限模型（后端强制校验）、至少两个业务实体、跨角色状态流转、分页搜索、统一返回和全局异常处理，前端用 Vue 3 只做演示。请搭建完整可运行的后端工程并生成建表和种子数据脚本。"

**对应生成文件**：
- `library-backend/pom.xml`、`src/main/resources/application.yml`、`LibraryApplication.java`
- `sql/schema.sql`、`sql/data.sql`
- 各包目录结构

**人工修改**：确认 MySQL 账号密码与本机一致（`application.yml` 的 `datasource`）；演示账号密码哈希由人工用 Python `bcrypt` 生成后填入 `data.sql`。

---

### 提示词 2：JWT 认证 + 退出登录使旧 Token 失效（不用 Redis）

> "实现 JWT 登录，退出登录必须在服务端使凭证失效，退出后用旧 Token 调接口返回 401。不要用 Redis，用版本号方案。另外登录失败不能泄露是用户不存在还是密码错误。"

**对应生成文件**：
- `library-backend/src/main/java/com/example/library/security/JwtTokenProvider.java`
- `.../security/JwtAuthenticationFilter.java`
- `.../security/CustomUserDetails.java`
- `.../security/UserDetailsServiceImpl.java`
- `.../config/SecurityConfig.java`
- `.../service/AuthService.java`（`logout()` 递增 `token_version`）

**人工修改**：将 `tokenVersion` 校验逻辑从"仅登录时校验"调整为"过滤器每次请求都与数据库比对"，确保登出后立即生效；确认 `UserDetailsServiceImpl` 每次请求查库以实现权限实时生效。

---

### 提示词 3：RBAC 后端强制权限校验

> "用 @PreAuthorize 做接口级权限校验，绕过前端直接调用要返回 403；权限要能在数据库配置并即时生效，不能写死在代码里；提供查询当前用户角色和权限的接口。"

**对应生成文件**：
- `controller/UserController.java`、`RoleController.java`、`BookController.java`、`BorrowController.java` 等（方法上的 `@PreAuthorize`）
- `config/SecurityConfig.java`（`@EnableMethodSecurity`）
- `security/SecurityUtils.java`（`hasPermission`）
- `service/AuthService.java`（`me()` 返回 `UserInfoVO`）
- `sql/data.sql`（29 个权限 + 角色-权限映射）

**人工修改**：核对每个 `@PreAuthorize` 的权限字符串与 `data.sql` 中 `sys_permission` 的 `permission_code` 完全一致；为"借阅列表"使用 `hasAuthority('borrow:list') or hasAuthority('borrow:listAll')` 兼容读者与管理员。

---

### 提示词 4：借阅状态机 + 防水平越权

> "借阅记录要有状态流转：读者提交 → 管理员批准借出 → 归还/驳回，非法状态跳转后端拒绝；普通用户只能看和操作自己的借阅记录，改请求里的 ID 不能越权，越权返回 403；列表支持分页和按状态/关键词搜索。"

**对应生成文件**：
- `service/BorrowService.java`（状态机 `ensureStatus`、归属校验 `checkOwner`、分页搜索 `page`）
- `controller/BorrowController.java`
- `enums/BorrowStatus.java`
- `entity/BorrowRecord.java`

**人工修改**：把"扣减库存"的时机从提交时改到批准借出时（避免重复申请超额预占）；确认归还时同时处理 `BORROWED` 和 `OVERDUE` 两种状态；关键词搜索改为先查 `sys_user`/`book` 得到 id 集合再过滤，保证分页正确。

---

### 提示词 5：统一返回与全局异常处理

> "所有接口统一返回 {code, message, data}，写全局异常处理器，不能把 Java 异常堆栈返回给前端；参数校验用 @Valid，401 和 403 也要返回统一 JSON。"

**对应生成文件**：
- `common/result/Result.java`、`ResultCode.java`、`PageResult.java`
- `common/exception/BusinessException.java`、`GlobalExceptionHandler.java`
- `security/JwtAuthenticationEntryPoint.java`、`JwtAccessDeniedHandler.java`

**人工修改**：补充了 `MethodArgumentNotValidException`、`ConstraintViolationException` 等校验异常的分支；确保 401/403 同时被 Spring Security 过滤器链和全局异常处理器统一成 JSON。

---

### 提示词 6：前端最小可演示

> "用 Vue 3 + Element Plus 做一个最小前端，能登录、看图书、读者提交借阅、管理员审批归还，按权限显示菜单，调用上面的后端接口。"

**对应生成文件**：
- `library-frontend/src/main.js`、`router/index.js`、`api/request.js`、`stores/auth.js`
- `library-frontend/src/layouts/MainLayout.vue`
- `library-frontend/src/views/Login.vue`、`Dashboard.vue`、`Books.vue`、`MyBorrows.vue`、`BorrowManage.vue`、`Users.vue`
- `library-frontend/vite.config.js`（`/api` 代理）

**人工修改**：在请求拦截器里统一处理 401 自动跳转登录、403 提示；菜单按 `hasPermission` 控制显隐；借阅操作按钮按当前状态动态显示。**另修复联调问题**：`Login.vue` 原先先调 `getMe()` 再 `setAuth()`，此时拦截器读不到 Token 导致 `/auth/me` 返回 401，登录始终失败；改为先 `setAuth(res.data.token, null)` 落 Token，再请求 `getMe()` 并 `setUser()`。

---

## 验证记录

- 后端：JDK 21 + Maven 3.9.16 执行 `mvn clean package` → **BUILD SUCCESS**（74 个源文件编译通过，生成可执行 jar）。
- 数据库：MySQL 8.0.29 执行 `schema.sql` + `data.sql` → 8 张表、29 项权限、3 个角色、3 个演示账号、5 本图书建库成功。
- 运行验证：后端 `8080` 正常启动；`/auth/login`（三个账号）均返回 200 并签发 Token；`/auth/me`、`/books` 带 Token 返回 200；退出后旧 Token 返回 401；读者调管理接口返回 403；非法状态流转返回业务码 2004；弱密码注册返回 400。
- 前端：Node 22.20.0 + Vite 8.4.5 执行 `npm install`（85 个包）与 `npm run dev` 正常，页面 `http://localhost:5173` 可登录并操作。
- 所有 AI 生成代码均经过逐文件阅读核对，未使用现成全栈脚手架。
