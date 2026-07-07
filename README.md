<p align="center">
  <h1 align="center">💬 EzChat</h1>
  <p align="center">仿微信全栈社交即时通讯应用</p>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/JDK-17-orange" alt="JDK 17"/>
  <img src="https://img.shields.io/badge/Spring_Boot-2.7.6-brightgreen" alt="Spring Boot 2.7.6"/>
  <img src="https://img.shields.io/badge/MyBatis--Plus-3.5.1-blue" alt="MyBatis-Plus"/>
  <img src="https://img.shields.io/badge/MySQL-8.0-red" alt="MySQL 8.0"/>
  <img src="https://img.shields.io/badge/WebSocket-✅-green" alt="WebSocket"/>
  <img src="https://img.shields.io/badge/uni--app-Vue_2-purple" alt="uni-app"/>
</p>

---

## 📋 目录

- [项目简介](#项目简介)
- [功能模块](#功能模块)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [数据库设计](#数据库设计)
- [快速开始](#快速开始)
- [接口文档](#接口文档)
- [架构设计](#架构设计)
- [核心亮点](#核心亮点)
- [效果预览](#效果预览)

---

## 项目简介

**EzChat** 是一款基于 Spring Boot + uni-app 构建的仿微信全栈社交应用，完整实现了**用户体系、好友系统、私聊/群聊即时通讯、朋友圈、群管理、后台 RBAC 权限管理**六大核心模块。支持文字/图片/视频/文件四种消息类型，通过 WebSocket 实现毫秒级实时消息推送。

### 适用场景

- 🎓 高校课程设计 / 毕业设计参考
- 🚀 社交应用 MVP 快速原型
- 💼 小型团队内部即时通讯工具
- 📖 Spring Boot + WebSocket 技术栈学习参考

---

## 功能模块

### 1. 用户系统

| 功能 | 说明 |
|------|------|
| 注册/登录 | 用户名+邮箱+密码注册，BCrypt 加密，JWT Token 认证 |
| 个人中心 | 修改头像、昵称、签名、地址、手机号等个人信息 |
| 修改密码 | 需验证原密码后修改 |
| 账号管理 | 管理员可启用/禁用账号、增删改查、Excel 批量导入导出 |

### 2. 好友系统

| 功能 | 说明 |
|------|------|
| 搜索用户 | 按用户名/昵称模糊搜索（排除自己、已禁用、已是好友） |
| 好友申请 | 发起申请 → 待处理 → 同意/拒绝 → 双向关系建立 |
| 重发机制 | 被拒绝后可重新发起（UPDATE 而非 INSERT 撞唯一约束） |
| 好友列表 | 展示所有好友及备注，支持删除好友（双向清除） |

### 3. 即时通讯 ⚡

| 功能 | 说明 |
|------|------|
| 私聊 | 一对一发送文字/图片/视频/文件，需验证好友关系 |
| 群聊 | 多人群聊，需验证群成员身份 |
| 消息类型 | TEXT / IMAGE / VIDEO / FILE 四种类型 |
| 实时推送 | WebSocket 全双工通信，服务端主动推送到会话全体成员 |
| 消息引用 | 引用一条消息后发送，气泡下方展示被引用内容摘要 |
| @ 功能 | 群聊中 @ 特定成员或 @所有人（群主/管理员权限） |
| 消息撤回 | 2 分钟内可撤回自己发送的消息，推送撤回事件 |
| 心跳保活 | PING/PONG 机制维持长连接 |

### 4. 朋友圈

| 功能 | 说明 |
|------|------|
| 发布动态 | 文字 + 多张图片（JSON 数组存储） |
| 好友圈 Feed | 按时间倒序展示好友 + 自己的动态，分页加载 |
| 个人朋友圈 | 查看指定用户动态（仅好友/本人可见） |
| 评论 | 支持盖楼回复（parent_id + reply_to_user_id） |
| 点赞 | 点赞/取消赞幂等操作（uk_moment_user 唯一索引） |
| 删除 | 可删除自己的动态或评论（级联清理） |

### 5. 群管理

| 功能 | 说明 |
|------|------|
| 创建群聊 | 选择好友拉入群，自动设为群主 |
| 邀请成员 | 群主/管理员邀请好友入群 |
| 踢人 | 群主可踢任何人，管理员可踢普通成员 |
| 管理员 | 群主设置/取消管理员 |
| 群资料 | 修改群名、群公告（群主/管理员权限） |
| 退群 | 普通成员可退群（群主需先转让） |

### 6. 后台管理（RBAC）

| 功能 | 说明 |
|------|------|
| 用户管理 | 分页条件查询、状态启用/禁用、Excel 导入导出 |
| 角色管理 | 增删改查，分页查询 |
| 菜单管理 | 树形菜单增删改查，图标字典管理 |
| 权限分配 | 角色-菜单绑定，自动补全父级菜单，@Transactional 原子操作 |
| 轮播图管理 | 增删改查，分页查询 |
| 文件管理 | 上传、下载、逻辑删除、批量逻辑删除、分页查询 |

---

## 技术栈

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| JDK | 17 | 运行环境 |
| Spring Boot | 2.7.6 | 应用框架 |
| MyBatis-Plus | 3.5.1 | ORM，Lambda 动态查询 + 分页 |
| MySQL | 8.0 | 关系型数据库 |
| WebSocket | Spring 原生 | 实时消息推送 |
| JWT (Auth0) | 3.10.3 | 无状态身份认证 |
| BCrypt (Hutool) | 5.7.20 | 密码加密 |
| Apache POI | 4.1.2 | Excel 导入导出 |
| Lombok | 1.18.36 | 简化实体代码 |
| Maven | 3.13.0 | 项目构建与依赖管理 |

### 前端

| 技术 | 说明 |
|------|------|
| uni-app | Vue 2 跨端框架（H5 + 微信小程序） |
| uView UI 2.x | 丰富 UI 组件库 |
| WebSocket API | 实时聊天通信 |

---

## 项目结构

```
TotalWork/
├── README.md
├── .gitignore
└── 源代码/
    ├── 220019.sql                          # 数据库初始化脚本（含示例数据）
    ├── springboot/                         # 后端 Spring Boot 工程
    │   ├── pom.xml                         # Maven 依赖
    │   └── src/main/
    │       ├── java/com/example/
    │       │   ├── Application.java        # 启动类
    │       │   ├── common/                 # 通用组件
    │       │   │   ├── Result.java         # 统一响应体
    │       │   │   ├── Constants.java      # 系统常量
    │       │   │   ├── ChatConstants.java  # 聊天模块常量
    │       │   │   └── RoleEnum.java       # 角色枚举
    │       │   ├── config/                 # 配置类
    │       │   │   ├── AuthAccess.java     # @AuthAccess 免鉴权注解
    │       │   │   ├── CorsConfig.java     # 跨域配置
    │       │   │   ├── InterceptorConfig   # JWT 拦截器注册
    │       │   │   ├── WebConfig.java      # 静态资源映射
    │       │   │   ├── MybatisPlusConfig   # 分页插件
    │       │   │   └── LocalDateTime...    # 日期序列化配置
    │       │   ├── controller/             # 控制器层（11个）
    │       │   │   ├── UserController      # 用户管理
    │       │   │   ├── FriendController    # 好友管理
    │       │   │   ├── ChatMessageController # 聊天消息
    │       │   │   ├── ChatGroupController # 群管理
    │       │   │   ├── MomentController    # 朋友圈
    │       │   │   ├── MenuController      # 菜单管理
    │       │   │   ├── RoleController      # 角色管理
    │       │   │   ├── RoleMenuController  # 角色菜单绑定
    │       │   │   ├── CarouselController  # 轮播图管理
    │       │   │   └── FileController      # 文件管理
    │       │   ├── service/                # 业务层（12个）
    │       │   ├── mapper/                 # 数据访问层（14个）
    │       │   ├── entity/                 # 实体类（14个）
    │       │   ├── dto/                    # 数据传输对象
    │       │   │   ├── UserPasswordDTO     # 密码修改 DTO
    │       │   │   └── WsClientCommand     # WebSocket 客户端指令
    │       │   ├── exception/              # 异常处理
    │       │   │   ├── ServiceException    # 业务异常
    │       │   │   └── GlobalExceptionHandler # 全局异常拦截
    │       │   ├── interceptor/
    │       │   │   └── JwtInterceptor      # JWT 鉴权拦截器
    │       │   ├── util/
    │       │   │   ├── TokenUtils          # JWT 生成/解析工具
    │       │   │   └── ExcelUtil           # Excel 导入导出工具
    │       │   └── websocket/              # WebSocket 模块
    │       │       ├── WebSocketConfig     # WebSocket 端点注册
    │       │       ├── JwtHandshakeInterceptor # 握手 JWT 校验
    │       │       ├── ChatWebSocketHandler # 消息收发处理器
    │       │       └── ChatSessionManager  # 在线会话管理器
    │       └── resources/
    │           ├── application.yml         # 应用配置
    │           └── static/launch.html      # 启动页
    └── uni-app/                            # 前端 uni-app 工程
        ├── App.vue                         # 应用入口
        ├── main.js                         # Vue 初始化 + 全局挂载
        ├── pages.json                      # 页面路由 + TabBar 配置
        ├── manifest.json                   # 应用配置
        ├── uni.scss                        # 全局样式变量
        ├── pages/
        │   ├── chat/                       # 聊天模块
        │   │   ├── list.vue                # 会话列表
        │   │   └── detail.vue              # 聊天详情（核心页面）
        │   ├── contact/                    # 通讯录模块
        │   │   ├── index.vue               # 联系人列表
        │   │   ├── search.vue              # 搜索添加好友
        │   │   └── new-friend.vue          # 新的朋友（待处理申请）
        │   ├── moment/                     # 朋友圈模块
        │   │   ├── index.vue               # 好友圈 Feed
        │   │   ├── publish.vue             # 发布动态
        │   │   └── user.vue                # 用户朋友圈
        │   ├── group/                      # 群聊模块
        │   │   ├── create.vue              # 创建群聊
        │   │   ├── detail.vue              # 群资料
        │   │   └── invite.vue              # 邀请成员
        │   ├── my/                         # 个人中心
        │   │   ├── my.vue                  # 我的主页
        │   │   ├── profile.vue             # 编辑资料
        │   │   └── password.vue            # 修改密码
        │   ├── user/profile.vue            # 查看用户资料
        │   ├── login/login.vue             # 登录页
        │   ├── register/register.vue       # 注册页
        │   └── index/index.vue             # 首页
        ├── utils/                          # 工具函数
        │   ├── request.js                  # HTTP 请求封装
        │   ├── socket.js                   # WebSocket 连接管理
        │   ├── storage.js                  # 本地存储工具
        │   ├── config.js                   # 配置常量
        │   └── upload.js                   # 文件上传封装
        ├── static/tabbar/                  # TabBar 图标
        └── uni_modules/uview-ui/           # uView UI 组件库
```

---

## 数据库设计

共 **15 张表**，分为两大模块：

### 系统管理（6 张表）

| 表名 | 说明 | 关键字段 |
|------|------|----------|
| `sys_user` | 用户表 | username(UK), email(UK), password(BCrypt), role, status, avatar_url, signature |
| `sys_role` | 角色表 | name, flag(ROLE_ADMIN/ROLE_USER) |
| `sys_menu` | 菜单表 | name, path, icon, pid(树形), sort_num |
| `sys_role_menu` | 角色菜单关联 | role_id + menu_id(复合主键) |
| `sys_dict` | 字典表 | name, value, type(icon) |
| `sys_carousel` | 轮播图表 | url, link |
| `sys_file` | 文件表 | name, type, size, url, md5, is_delete, enable |

### 聊天社交（9 张表）

| 表名 | 说明 | 关键索引 |
|------|------|----------|
| `wx_friend` | 好友关系 | uk_user_friend(user_id, friend_id) |
| `wx_friend_request` | 好友申请 | uk_from_to(from_user_id, to_user_id) |
| `wx_group` | 群信息 | owner_id |
| `wx_group_member` | 群成员 | uk_group_user(group_id, user_id) |
| `wx_message` | 聊天消息 | idx_private(from,to,time) + idx_group(group,time) |
| `wx_moment` | 朋友圈动态 | idx_user_time(user_id, create_time) |
| `wx_moment_comment` | 评论 | idx_moment(moment_id) |
| `wx_moment_like` | 点赞 | uk_moment_user(moment_id, user_id) |

### ER 关系图（文字描述）

```
sys_user ──1:N──→ wx_friend(user_id)         # 一个用户有多个好友
sys_user ──1:N──→ wx_friend_request(from/to)  # 一个用户可发起/收到多个申请
sys_user ──1:N──→ wx_message(from_user_id)    # 一个用户可发送多条消息
sys_user ──1:N──→ wx_moment(user_id)          # 一个用户可发布多条动态
sys_user ──1:N──→ wx_moment_comment(user_id)  # 一个用户可发表多条评论
sys_user ──1:N──→ wx_moment_like(user_id)     # 一个用户可点赞多个动态
wx_group  ──1:N──→ wx_group_member(group_id)  # 一个群有多个成员
wx_group  ──1:N──→ wx_message(group_id)       # 一个群有多条消息
wx_moment ──1:N──→ wx_moment_comment(moment_id) # 一条动态有多条评论
wx_moment ──1:N──→ wx_moment_like(moment_id)    # 一条动态有多个点赞
sys_role  ──N:M──→ sys_menu(role_menu)        # 角色-菜单多对多
```

---

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0+
- Maven 3.6+
- HBuilderX（前端开发，可选）

### 1. 克隆项目

```bash
git clone https://github.com/chh-012/EZchat.git
cd EZchat
```

### 2. 初始化数据库

执行 `源代码/220019.sql` 脚本，创建数据库并导入示例数据：

```sql
-- 使用 Navicat 或 MySQL 命令行执行
source 源代码/220019.sql;
```

数据库连接信息可在 `application.yml` 中修改：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/temp?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
```

### 3. 启动后端

```bash
cd 源代码/springboot
mvn clean package -DskipTests
java -jar target/springboot-0.0.1-SNAPSHOT.jar
```

服务启动于 `http://localhost:9090`。

### 4. 运行前端

使用 HBuilderX 打开 `源代码/uni-app` 目录，选择「运行 → 运行到浏览器 → Chrome」。

### 5. 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 用户 | user | 123456 |
| 用户 | user2 | 123456 |
| 用户 | user3 | 123456 |

---

## 接口文档

### 基础信息

- **Base URL:** `http://localhost:9090`
- **认证方式:** Header `token: <jwt_token>`（登录/注册除外）
- **响应格式:** `{ code: 200, msg: "请求成功", data: ... }`

### 用户模块

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | `/user/login` | 用户登录 | ❌ |
| POST | `/user/register` | 用户注册 | ❌ |
| POST | `/user` | 新增用户 | ✅ |
| PUT | `/user` | 更新用户信息 | ✅ |
| PUT | `/user/{id}/status` | 更新用户状态 | ✅ |
| PUT | `/user/{id}/password` | 修改密码 | ✅ |
| DELETE | `/user/{id}` | 删除用户 | ✅ |
| DELETE | `/user/batch` | 批量删除 | ✅ |
| GET | `/user` | 查询所有用户 | ✅ |
| GET | `/user/{id}` | 根据ID查询 | ✅ |
| GET | `/user/public/{id}` | 公开资料（脱敏） | ✅ |
| GET | `/user/page` | 分页查询 | ✅ |
| GET | `/user/export` | Excel 导出 | ✅ |
| POST | `/user/import` | Excel 导入 | ✅ |

### 好友模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/friend/search?keyword=` | 搜索用户 |
| POST | `/friend/request` | 发起好友申请 |
| POST | `/friend/request/{id}/accept` | 同意申请 |
| POST | `/friend/request/{id}/reject` | 拒绝申请 |
| GET | `/friend/incoming` | 待处理申请列表 |
| GET | `/friend/list` | 好友列表 |
| DELETE | `/friend/{friendId}` | 删除好友 |
| GET | `/friend/check/{friendId}` | 检查是否好友 |

### 聊天模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/chat/conversations` | 会话列表（私聊+群聊） |
| GET | `/chat/private/history` | 私聊历史（分页） |
| GET | `/chat/group/history` | 群聊历史（分页） |
| POST | `/chat/recall` | HTTP 撤回消息 |

> **WebSocket 端点:** `ws://localhost:9090/ws/chat?token=<jwt_token>`

### 群管理模块

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/group` | 创建群聊 |
| GET | `/group/list` | 我的群列表 |
| GET | `/group/{groupId}` | 群详情 |
| GET | `/group/{groupId}/members` | 群成员列表 |
| POST | `/group/{groupId}/invite` | 邀请成员 |
| POST | `/group/{groupId}/kick` | 踢人 |
| POST | `/group/{groupId}/admin` | 设置/取消管理员 |
| PUT | `/group/{groupId}/name` | 修改群名 |
| PUT | `/group/{groupId}/announcement` | 修改群公告 |
| POST | `/group/{groupId}/leave` | 退群 |

### 朋友圈模块

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/moment` | 发布动态 |
| GET | `/moment/feed` | 好友圈 Feed（分页） |
| GET | `/moment/user/{userId}` | 某用户朋友圈 |
| DELETE | `/moment/{id}` | 删除动态 |
| POST | `/moment/{momentId}/comment` | 评论/回复 |
| DELETE | `/moment/comment/{commentId}` | 删除评论 |
| POST | `/moment/{momentId}/like` | 点赞/取消赞 |

### 后台管理模块

| 模块 | 路径前缀 | 主要接口 |
|------|----------|----------|
| 角色管理 | `/role` | CRUD + 分页 |
| 菜单管理 | `/menu` | 树形菜单 CRUD + 图标字典 |
| 角色菜单 | `/roleMenu` | 设置/查询角色菜单 |
| 轮播图 | `/carousel` | CRUD + 分页 |
| 文件管理 | `/file` | 上传/下载/逻辑删除/批量删除/分页 |

---

## 架构设计

### 整体架构图

```
┌──────────────────────────────────────────────────────────────┐
│                    uni-app 前端 (H5 / 微信小程序)              │
│        17 个页面 · uView UI · HTTP 请求 · WebSocket 连接       │
├──────────────────────┬───────────────────────────────────────┤
│     HTTP REST API    │       WebSocket (/ws/chat)            │
│   JWT 拦截器鉴权     │     JWT 握手拦截器鉴权                  │
│   (除登录注册放行)    │     (URL 参数传 Token)                 │
├──────────────────────┴───────────────────────────────────────┤
│              Controller 层 (11 个 @RestController)           │
│   User | Friend | ChatMessage | ChatGroup | Moment          │
│   Menu | Role | RoleMenu | Carousel | File                  │
├──────────────────────────────────────────────────────────────┤
│              Service 层 (12 个 @Service)                     │
│   核心业务逻辑                                               │
│   好友双向维护 · 消息发送校验 · 撤回 2 分钟窗口                │
│   文件 MD5 去重 · 朋友圈权限控制 · RBAC 菜单绑定               │
├──────────────────────────────────────────────────────────────┤
│              Mapper 层 (14 个 BaseMapper<T> 子接口)          │
│   LambdaQueryWrapper 动态查询 · MyBatis-Plus 分页            │
├──────────────────────────────────────────────────────────────┤
│                    MySQL 8.0 (15 张表)                       │
│   6 张系统管理表 + 9 张聊天社交表                              │
└──────────────────────────────────────────────────────────────┘
```

### WebSocket 消息协议

**客户端 → 服务端：**

```json
// 发送消息
{"action":"SEND", "category":"PRIVATE", "toUserId":83, "msgType":"TEXT", "content":"你好"}
{"action":"SEND", "category":"GROUP", "groupId":4, "msgType":"IMAGE", "mediaUrl":"http://..."}

// 撤回消息
{"action":"RECALL", "messageId":123}

// 心跳
{"action":"PING"}
```

**服务端 → 客户端：**

```json
// 新消息
{"event":"MESSAGE", "payload":{...消息完整对象...}}

// 撤回通知
{"event":"RECALLED", "payload":{"messageId":123}}

// 撤回确认
{"event":"RECALL_OK", "payload":123}

// 错误
{"event":"ERROR", "msg":"非好友不能发消息"}
```

---

## 核心亮点

### 🔐 JWT 双通道鉴权
- HTTP 请求通过 `JwtInterceptor` 从 Header 取 Token
- WebSocket 握手通过 `JwtHandshakeInterceptor` 从 URL 参数取 Token
- 两者使用相同 HMAC256 签名验证逻辑，密钥为用户密码

### 💬 WebSocket 实时消息推送
- `ChatSessionManager` 基于 `ConcurrentHashMap` 管理在线用户 Session
- 私聊推送给双方，群聊批量推送给全体成员
- PING/PONG 心跳保活，连接断开自动清理

### 👥 好友双向关系模型
- 单向记录 + 双向写入（A→B 和 B→A 两条记录）
- 申请去重：唯一索引 + 历史拒绝可 UPDATE 重发
- 删除好友双向清除

### 🔄 消息撤回 2 分钟窗口
- 服务端校验：`ChronoUnit.MINUTES.between(createTime, now) > 2`
- 撤回仅软标记 `recalled=1`，不删除数据
- 实时推送撤回事件给所有会话参与者

### 📎 文件 MD5 去重上传
- 上传前计算文件 MD5 → 查数据库是否存在
- 存在则直接返回已有 URL（"秒传"效果）
- 避免重复占用磁盘空间

### 👮 RBAC 角色-菜单权限模型
- `sys_role → sys_role_menu → sys_menu` 三层关联
- 登录时根据用户角色动态返回菜单树
- 角色菜单分配使用 `@Transactional` 保障原子性，自动补全父级菜单

### 🛡️ 统一安全机制
- BCrypt 密码哈希（不可逆，内置盐值）
- 全局异常统一拦截（`@RestControllerAdvice`）
- 统一响应格式 `Result<T>`（code + msg + data）
- 公开接口敏感字段脱敏（password/token 置 null）
- 好友/群成员身份校验把关所有社交操作

---

## 效果预览

### TabBar 导航
微信聊天 | 通讯录 | 发现 | 我
四个一级 Tab，对应会话列表、好友通讯录、朋友圈 Feed、个人中心。

### 聊天详情页核心交互
- 消息气泡：己方绿色靠右，对方白色靠左
- 长按消息：弹出"引用"和"撤回"操作
- 输入框：支持文字输入、图片/视频/文件发送、@ 成员面板
- 引用回复：气泡下方展示被引用消息摘要
- 已撤回消息：显示"已撤回"灰色文字

---

## License

MIT License

---

<p align="center">
  <b>EzChat</b> — 从零构建一个完整的社交应用
</p>
