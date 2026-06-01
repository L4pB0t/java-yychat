# YYchat

Java 课程课设 — QQ 风格聊天应用。客户端 JavaFX GUI + 服务端 Headless CLI。

## Tech Stack

Java 11 + JavaFX + FlatLaf | TCP Socket + Object Serialization | MySQL + HikariCP | 三层架构

## 目录结构

```
server/src/com/yychat/
  control/    YychatServer, ServerRecevierThread, DBUtil
  model/      Message, MessageType, User, UserType
  util/       YYChatLogger
server/src/com/yychatserver/view/
  StartServer.java           服务端入口（Headless CLI）

client/src/com/yychat/
  infra/     Connection, MessageRouter, MessageSender    基础架构层
  service/   AuthService, ChatService, FriendService     业务层
  fxview/    YYChatApp, LoginView, FriendListView, ChatView, GroupChatView,
             RegisterView, UserInfoView, CustomDialog, CustomTitleBar
  cli/       CLIApp                                      CLI 前端
  model/     Message, MessageType, User, UserType         与服务端同步
  manager/   LoginManager
  util/      YYChatLogger, GUILogger
client/src/resources/style.css
client/flatlaf-3.4.jar

tests/run_tests.sh         端到端测试（22 用例）
```

## 关键规则

- 模型类在 client/ 和 server/ 两份，必须同步修改
- MessageType 常量名和值不能改（拼写错误是协议的一部分：UESR_EXIT_*, FLIE_MESSAGE, recevier, getTelNubmer）
- serialVersionUID = 1L 不能改
- 所有 UI 通信通过 `Connection.getInstance().send()` — 不能用 `YychatClientConnection.oos`
- Swing UI 代码在 `view/` 包（旧），JavaFX 在 `fxview/` 包（新）
- GUI 日志通过 `GUILogger`（DEV_MODE=true 时输出按钮点击等事件）

## 运行

```bash
# 服务端
cd server && java -cp bin:mysql-connector-java-5.1.49.jar:HikariCP-5.1.0.jar:slf4j-api-2.0.9.jar:slf4j-simple-2.0.9.jar com.yychatserver.view.StartServer

# 客户端 (JavaFX)
cd client && java --module-path /usr/share/openjfx/lib --add-modules javafx.controls -cp bin:flatlaf-3.4.jar com.yychat.fxview.YYChatApp

# CLI
cd client && java -cp bin com.yychat.cli.CLIApp

# 测试
bash tests/run_tests.sh
```

## 数据库

MySQL `yychat2022s` @ `127.0.0.1:3306`，root/123456

表：user, userrelation, message, request, usergroup, groupmember, groupmessage, userblock

## 已知问题

- 群聊功能有 bug（群消息路由不完整）
- 服务器日志中 "消息处理异常" 是客户端断开时的正常 IOException
