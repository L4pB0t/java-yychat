# YYchat

Java 课程课设 — 基于 Socket 的 QQ 风格聊天应用。

## 技术栈

- Java 8 + JavaFX（GUI）+ FlatLaf（主题）
- TCP Socket + Java Object Serialization（通信协议）
- MySQL 5.x + HikariCP（数据库 + 连接池）
- 三层架构：基础设施层 / 业务层 / 表现层

## 项目结构

```
yychat/
├── CLAUDE.md                    AI 上下文文档
├── README.md                    本文件
├── .claude/skills/              AI 技能文件
├── tests/run_tests.sh           端到端测试框架（22 个测试用例）
│
├── server/                      服务端
│   ├── src/com/yychat/
│   │   ├── control/
│   │   │   ├── YychatServer.java         服务器主类（Socket 接受循环）
│   │   │   ├── ServerRecevierThread.java 消息路由 + 处理（48 种消息类型）
│   │   │   └── DBUtil.java               数据库操作（HikariCP 连接池）
│   │   ├── model/                        数据模型（Message, User, MessageType, UserType）
│   │   └── util/YYChatLogger.java        日志框架
│   └── src/com/yychatserver/view/
│       └── StartServer.java              服务器入口（Headless CLI）
│
├── client/                      客户端
│   ├── src/com/yychat/
│   │   ├── infra/                        基础架构层
│   │   │   ├── Connection.java           Socket 连接管理（单例）
│   │   │   ├── MessageRouter.java        消息路由分发
│   │   │   └── MessageSender.java        消息发送工具
│   │   ├── service/                      业务层
│   │   │   ├── AuthService.java          登录/注册
│   │   │   ├── ChatService.java          消息收发 + 群聊
│   │   │   └── FriendService.java        好友管理
│   │   ├── fxview/                       JavaFX GUI
│   │   │   ├── YYChatApp.java            GUI 入口
│   │   │   ├── LoginView.java            登录界面
│   │   │   ├── FriendListView.java       好友列表 + 群列表
│   │   │   ├── ChatView.java             1:1 聊天窗口
│   │   │   ├── GroupChatView.java        群聊窗口
│   │   │   ├── RegisterView.java         注册界面
│   │   │   ├── UserInfoView.java         个人信息
│   │   │   ├── CustomDialog.java         自定义弹窗
│   │   │   └── CustomTitleBar.java       自定义标题栏
│   │   ├── cli/CLIApp.java               CLI 前端（22+ 命令）
│   │   ├── model/                        数据模型（与服务端同步）
│   │   ├── manager/LoginManager.java     记住密码
│   │   └── util/
│   │       ├── YYChatLogger.java         日志框架
│   │       └── GUILogger.java            GUI 事件日志
│   ├── src/resources/style.css           JavaFX 样式表
│   └── flatlaf-3.4.jar                   FlatLaf 主题
│
└── tests/run_tests.sh           自动化测试脚本
```

## 功能清单

| 功能 | CLI 命令 | GUI |
|------|----------|-----|
| 登录/注册 | `login` / `register` | LoginView / RegisterView |
| 发送消息 | `send <id> <msg>` | ChatView |
| 好友管理 | `add` / `deletefriend` / `request` / `accept` / `reject` | FriendListView |
| 群聊 | `creategroup` / `joingroup` / `groupmsg` / `invite` | GroupChatView |
| 消息历史 | `history <id>` | 自动加载 |
| 离线消息 | 自动 | 自动 |
| 未读消息 | `unread` | 红点徽章 |
| 已读回执 | `markread <id>` | 自动 |
| 屏蔽用户 | `block` / `unblock` | 右键菜单 |
| 用户搜索 | `search <name>` | 搜索栏 |
| 修改密码 | `passwd <old> <new>` | 个人资料菜单 |
| 在线状态 | `setstatus <s>` | 下拉选择器 |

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
