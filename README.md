# YYchat

Java 课程课设 — 基于 Socket 的 QQ 风格聊天应用。

原本是一个用 Swing 写的简陋课设，通过 AI Harness（Claude Code）进行了全面重构：UI 从 Swing 迁移到 JavaFX，架构从单层拆分为三层，数据库从裸 Connection 升级为 HikariCP 连接池，并建立了完整的测试框架。

## 功能

### 核心通信
- **1:1 聊天** — 实时消息收发，消息持久化到 MySQL
- **离线消息** — 用户上线时自动接收离线期间的消息
- **消息历史** — 打开聊天窗口时从数据库加载历史记录
- **已读回执** — 标记消息已读，通知发送方

### 好友系统
- **添加/删除好友** — 发送好友请求，对方接受或拒绝
- **好友请求通知** — 底部栏红点徽章提示
- **屏蔽/取消屏蔽** — 右键菜单操作，被屏蔽后消息不送达
- **用户搜索** — 搜索栏统一搜索好友和全站用户

### 群聊
- **创建群** — 输入群名即可创建
- **群消息** — 群内广播消息
- **邀请入群** — 邀请其他用户加入

### 用户管理
- **注册/登录** — 账号密码认证
- **个人信息** — 查看/编辑昵称、邮箱、电话
- **修改密码** — 验证旧密码后修改
- **在线状态** — 在线/忙碌/离开切换
- **记住密码** — 本地文件存储凭据

### 多端支持
- **JavaFX GUI** — 现代化图形界面（FlatLaf 主题 + CSS 样式）
- **CLI 前端** — 22+ 命令行命令，方便调试和自动化
- **Headless 模式** — 无头客户端，AI 友好的结构化输出

## 运行截图

### 登录界面
![登录界面](docs/screenshots/01-login.png)

渐变背景 + 白色卡片设计，支持记住密码。两个客户端可同时登录不同账号。

### 好友列表
![好友列表](docs/screenshots/02-friend-list-empty.png)

左侧显示好友列表（带头像和在线状态），底部三个 Tab：好友请求、群聊、个人资料。搜索栏支持实时过滤好友和搜索全站用户。

### 好友请求
![好友请求](docs/screenshots/03-friend-request.png)

收到好友请求后弹窗显示，输入 `accept` 接受或 `reject` 拒绝。

### 添加好友成功
![添加好友成功](docs/screenshots/04-friend-added.png)

双方同时看到"添加好友成功"确认弹窗，好友列表实时更新。

### 消息通知
![消息通知](docs/screenshots/05-chat-notification.png)

收到新消息时弹出通知弹窗，显示发送者和消息内容。标题栏显示 `[新消息!]` 提示。

### 聊天对话
![聊天对话](docs/screenshots/06-chat-conversation.png)

双方聊天窗口实时同步，消息带时间戳。输入框支持回车发送。

## 项目结构

```
yychat/
├── CLAUDE.md                    AI 上下文文档
├── .claude/skills/              AI 技能文件（6 个）
├── tests/run_tests.sh           端到端测试框架（22 个用例）
│
├── server/                      服务端
│   ├── src/com/yychat/
│   │   ├── control/
│   │   │   ├── YychatServer.java         Socket 接受循环 + 线程池
│   │   │   ├── ServerRecevierThread.java 消息路由（48 种消息类型）
│   │   │   └── DBUtil.java               数据库操作（HikariCP）
│   │   ├── model/                        数据模型
│   │   └── util/YYChatLogger.java        日志框架
│   └── src/com/yychatserver/view/
│       └── StartServer.java              服务端入口（Headless CLI）
│
├── client/                      客户端
│   ├── src/com/yychat/
│   │   ├── infra/                        基础架构层
│   │   │   ├── Connection.java           Socket 连接管理
│   │   │   ├── MessageRouter.java        消息路由分发
│   │   │   └── MessageSender.java        消息发送工具
│   │   ├── service/                      业务层
│   │   │   ├── AuthService.java          登录/注册
│   │   │   ├── ChatService.java          消息收发 + 群聊
│   │   │   └── FriendService.java        好友管理
│   │   ├── fxview/                       JavaFX GUI
│   │   │   ├── YYChatApp.java            GUI 入口
│   │   │   ├── LoginView.java            登录界面
│   │   │   ├── FriendListView.java       好友列表
│   │   │   ├── ChatView.java             聊天窗口
│   │   │   ├── GroupChatView.java        群聊窗口
│   │   │   ├── RegisterView.java         注册界面
│   │   │   ├── UserInfoView.java         个人信息
│   │   │   ├── CustomDialog.java         自定义弹窗
│   │   │   └── CustomTitleBar.java       自定义标题栏
│   │   ├── cli/CLIApp.java               CLI 前端
│   │   ├── model/                        数据模型（与服务端同步）
│   │   └── util/
│   │       ├── YYChatLogger.java         日志框架
│   │       └── GUILogger.java            GUI 事件日志
│   ├── src/resources/style.css           JavaFX 样式表
│   └── flatlaf-3.4.jar                   FlatLaf 主题
│
└── docs/screenshots/            运行截图
```

## 如何用 AI Harness 改造课设

这个项目原本是一个典型的 Java 课程设计：Swing UI、单层架构、裸 JDBC、无测试。通过 Claude Code 的多 Agent 工作流，完成了以下改造：

### 第一阶段：知识梳理
- 并行派出 3 个 Agent 分析服务端架构、客户端架构、数据模型
- 生成 `CLAUDE.md` 和 `.claude/skills/` 开发技能文件
- 建立项目上下文，让后续 AI 能准确理解代码

### 第二阶段：基础设施优化
- **线程安全**：`HashMap` → `ConcurrentHashMap`，单 Connection → HikariCP 连接池
- **ObjectStream**：每消息创建 → 每连接创建一次
- **用户索引**：O(n) 线性扫描 → O(1) HashMap 查找
- **日志框架**：`System.out.println` → `YYChatLogger`（文件 + 控制台双输出）

### 第三阶段：UI 重写
- **Swing → JavaFX**：所有视图重写，支持 CSS 样式、动画、自定义弹窗
- **FlatLaf 主题**：现代化扁平设计
- **无边框窗口**：自定义标题栏，拖拽移动
- **消息通知**：弹窗 + 标题栏提示

### 第四阶段：业务扩展
- 并行派出 Agent 实现新功能：群聊、离线消息、消息历史、已读回执、屏蔽用户、密码修改
- 每个功能同步更新 CLI 命令和测试用例
- 最终 22 个端到端测试全部通过

### 第五阶段：架构重构
- 三层解耦：`infra/` → `service/` → `fxview/` + `cli/`
- CLI 和 GUI 共用同一套 Service 层
- 测试业务逻辑不需要 GUI

### 工具链
- **多 Agent 并行**：同时 3-4 个 Agent 处理不同模块
- **Worktree 隔离**：每个 Agent 在独立 worktree 工作，避免冲突
- **自动测试**：每次改动后运行 `tests/run_tests.sh` 验证无回归
- **Haiku 截图分析**：用轻量模型分析 UI 截图

## 已知缺陷

| 缺陷 | 说明 |
|------|------|
| 群聊消息路由不完整 | 群消息转发到成员的逻辑有 bug |
| 好友请求交互粗糙 | 用文本输入 accept/reject 而非按钮 |
| 消息无分页 | 聊天窗口加载全部历史消息，大量消息时性能差 |
| 密码明文存储 | 数据库中密码未加密 |
| 单 Connection 池 | 服务端 HikariCP 最大 10 连接，高并发下可能不够 |
| ObjectStream 协议脆弱 | Java 原生序列化，无版本兼容机制 |
| 无心跳检测 | 客户端崩溃后服务端无法感知连接断开 |

## 运行

```bash
# 1. 启动 MySQL，创建数据库 yychat2022s

# 2. 编译并启动服务端
cd server
javac -cp .:mysql-connector-java-5.1.49.jar:HikariCP-5.1.0.jar:slf4j-api-2.0.9.jar:slf4j-simple-2.0.9.jar -d bin $(find src -name "*.java")
java -cp bin:mysql-connector-java-5.1.49.jar:HikariCP-5.1.0.jar:slf4j-api-2.0.9.jar:slf4j-simple-2.0.9.jar com.yychatserver.view.StartServer

# 3. 编译并启动客户端
cd client
javac -cp .:flatlaf-3.4.jar:/usr/share/openjfx/lib/javafx.base.jar:/usr/share/openjfx/lib/javafx.controls.jar:/usr/share/openjfx/lib/javafx.graphics.jar -d bin $(find src -name "*.java")
java --module-path /usr/share/openjfx/lib --add-modules javafx.controls -cp bin:flatlaf-3.4.jar com.yychat.fxview.YYChatApp

# 4. CLI 模式
java -cp bin com.yychat.cli.CLIApp

# 5. 运行测试
bash tests/run_tests.sh
```

## 关于 Swing

> Swing 是 Java 历史上最丑陋的 UI 框架，没有之一。
>
> 它的默认外观像是 Windows 95 时代的遗物，按钮像灰色的砖块，
> 文本框像是从 DOS 终端直接搬过来的。即使加上 FlatLaf 这类皮肤，
> 底层依然是那个充满 bug 的 JComponent 体系 ——
> setOpacity 会崩溃、toFront 会被窗口管理器忽略、
> EDT 线程安全问题至今无人修复。
>
> 我们尝试了 FlatLaf、自定义颜色、手动重绘，
> 最终得出结论：给一匹马装上法拉利的外壳，它依然跑不过法拉利。
>
> 所以我们用 JavaFX 重写了 UI。
> 至少 JavaFX 支持 CSS、动画、矢量图标，
> 不用再和 GridBagLayout 搏斗，不用再写 `setOpaque(true)`。
>
> Swing，再见。不，再也不见。

## 测试账号

| ID | 密码 | 昵称 |
|----|------|------|
| 1001 | 123456 | 测试用户A |
| 1002 | 123456 | 测试用户B |
