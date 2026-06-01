package com.yychat.cli;

import java.util.*;
import com.yychat.infra.*;
import com.yychat.service.*;
import com.yychat.model.*;
import com.yychat.util.YYChatLogger;

public class CLIApp {
    private AuthService authService = AuthService.getInstance();
    private ChatService chatService = ChatService.getInstance();
    private FriendService friendService = FriendService.getInstance();
    private Connection conn = Connection.getInstance();
    private boolean running = true;

    public static void main(String[] args) {
        YYChatLogger.init("yychat-cli.log");
        new CLIApp().start();
    }

    public void start() {
        printHelp();
        setupMessageHandlers();

        Scanner scanner = new Scanner(System.in);
        while (running) {
            User user = authService.getCurrentUser();
            System.out.print("[" + (user != null ? user.getUserName() : "未登录") + "]> ");
            if (!scanner.hasNextLine()) break;

            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\s+", 3);
            String cmd = parts[0].toLowerCase();

            try {
                switch (cmd) {
                    case "login": handleLogin(parts); break;
                    case "register": handleRegister(parts); break;
                    case "send": handleSend(parts); break;
                    case "add": handleAdd(parts); break;
                    case "request": handleRequest(); break;
                    case "accept": handleAccept(parts); break;
                    case "reject": handleReject(parts); break;
                    case "info": handleInfo(); break;
                    case "pending": handlePending(); break;
                    case "passwd": handlePasswd(parts); break;
                    case "search": handleSearch(parts); break;
                    case "history": handleHistory(parts); break;
                    case "unread": handleUnread(); break;
                    case "setstatus": handleSetStatus(parts); break;
                    case "markread": handleMarkRead(parts); break;
                    case "block": handleBlock(parts); break;
                    case "unblock": handleUnblock(parts); break;
                    case "deletefriend": handleDeleteFriend(parts); break;
                    case "creategroup": handleCreateGroup(parts); break;
                    case "joingroup": handleJoinGroup(parts); break;
                    case "groupmsg": handleGroupMsg(parts); break;
                    case "invite": handleInvite(parts); break;
                    case "status": handleStatus(); break;
                    case "disconnect": handleDisconnect(); break;
                    case "help": printHelp(); break;
                    default: System.out.println("[ERROR] 未知命令: " + cmd);
                }
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
        scanner.close();
    }

    private void setupMessageHandlers() {
        // Chat messages
        chatService.registerHandler(new ChatService.ChatCallback() {
            @Override
            public void onMessageReceived(Message mess) {
                System.out.println("\n[MSG] " + mess.getSender() + ": " + mess.getContent());
                prompt();
            }
            @Override
            public void onMessageSent(String toID) {}
            @Override
            public void onError(Exception e) {
                System.out.println("\n[ERROR] " + e.getMessage());
                prompt();
            }
        });

        // Friend events
        friendService.registerHandlers(new FriendService.FriendCallback() {
            @Override
            public void onFriendListUpdated(String allFriend) {
                System.out.println("\n[EVENT] 好友列表已更新");
                prompt();
            }
            @Override
            public void onFriendRequestReceived(String requests) {
                System.out.println("\n[EVENT] 好友请求: " + requests);
                prompt();
            }
            @Override
            public void onSuccess(String message) {
                System.out.println("\n[OK] " + message);
                prompt();
            }
            @Override
            public void onFailure(String reason) {
                System.out.println("\n[FAIL] " + reason);
                prompt();
            }
            @Override
            public void onError(Exception e) {
                System.out.println("\n[ERROR] " + e.getMessage());
                prompt();
            }
        });

        // Unread count response handler
        MessageRouter.getInstance().register(MessageType.UNREAD_COUNT_RESPONSE, mess -> {
            System.out.println("\n[INFO] 未读消息: " + mess.getContent());
            prompt();
        });

        // Read receipt handler
        MessageRouter.getInstance().register(MessageType.READ_RECEIPT, mess -> {
            System.out.println("\n[RECEIPT] 用户" + mess.getSender() + " 已读消息");
            prompt();
        });

        // Block/unblock success handlers
        MessageRouter.getInstance().register(MessageType.BLOCK_USER_SUCCESS, mess -> {
            System.out.println("\n[OK] 已屏蔽用户 " + mess.getContent());
            prompt();
        });
        MessageRouter.getInstance().register(MessageType.UNBLOCK_USER_SUCCESS, mess -> {
            System.out.println("\n[OK] 已取消屏蔽用户 " + mess.getContent());
            prompt();
        });

        // Connection listener
        conn.setMessageListener(new Connection.MessageListener() {
            @Override
            public void onMessage(Message mess) {
                MessageRouter.getInstance().route(mess);
            }
            @Override
            public void onDisconnect() {
                System.out.println("\n[EVENT] 连接断开");
                authService.setCurrentUser(null);
                prompt();
            }
            @Override
            public void onError(Exception e) {
                System.out.println("\n[ERROR] " + e.getMessage());
                prompt();
            }
        });
    }

    private void handleLogin(String[] parts) {
        if (parts.length < 3) { System.out.println("用法: login <id> <password>"); return; }
        int userID = Integer.parseInt(parts[1]);
        String password = parts[2];

        authService.login(userID, password, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(User user, String allFriend) {
                System.out.println("[OK] 登录成功: " + user.getUserName() + "#" + user.getUserID());
                conn.startListening();
                try {
                    MessageSender.sendOnlineNotification(user.getUserName());
                } catch (Exception e) {
                    System.out.println("[WARN] 上线通知失败");
                }
            }
            @Override
            public void onFailure(String reason) {
                System.out.println("[FAIL] 登录失败: " + reason);
            }
            @Override
            public void onError(Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        });
    }

    private void handleRegister(String[] parts) {
        if (parts.length < 3) { System.out.println("用法: register <name> <password>"); return; }
        authService.register(parts[1], parts[2], new AuthService.AuthCallback() {
            @Override
            public void onSuccess(User user, String allFriend) {
                System.out.println("[OK] 注册成功");
            }
            @Override
            public void onFailure(String reason) {
                System.out.println("[FAIL] 注册失败: " + reason);
            }
            @Override
            public void onError(Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        });
    }

    private void handleSend(String[] parts) {
        if (parts.length < 3) { System.out.println("用法: send <toID> <message>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        chatService.sendMessage(String.valueOf(user.getUserID()), parts[1], parts[2], new ChatService.ChatCallback() {
            @Override public void onMessageReceived(Message m) {}
            @Override public void onMessageSent(String toID) {
                System.out.println("[OK] 消息已发送 → " + toID);
            }
            @Override public void onError(Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        });
    }

    private void handleAdd(String[] parts) {
        if (parts.length < 2) { System.out.println("用法: add <friendID>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        friendService.addFriend(user, parts[1], new FriendService.FriendCallback() {
            @Override public void onFriendListUpdated(String f) {}
            @Override public void onFriendRequestReceived(String r) {}
            @Override public void onSuccess(String m) {}
            @Override public void onFailure(String r) { System.out.println("[FAIL] " + r); }
            @Override public void onError(Exception e) { System.out.println("[ERROR] " + e.getMessage()); }
        });
        System.out.println("[OK] 好友请求已发送 → " + parts[1]);
    }

    private void handleRequest() {
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        friendService.getFriendRequests(user);
    }

    private void handleAccept(String[] parts) {
        if (parts.length < 2) { System.out.println("用法: accept <friendID>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        friendService.acceptFriend(user, parts[1], new FriendService.FriendCallback() {
            @Override public void onFriendListUpdated(String f) {}
            @Override public void onFriendRequestReceived(String r) {}
            @Override public void onSuccess(String m) {}
            @Override public void onFailure(String r) {}
            @Override public void onError(Exception e) { System.out.println("[ERROR] " + e.getMessage()); }
        });
        System.out.println("[OK] 已接受好友请求: " + parts[1]);
    }

    private void handleReject(String[] parts) {
        if (parts.length < 2) { System.out.println("用法: reject <friendID>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        friendService.rejectFriend(user, parts[1], new FriendService.FriendCallback() {
            @Override public void onFriendListUpdated(String f) {}
            @Override public void onFriendRequestReceived(String r) {}
            @Override public void onSuccess(String m) {}
            @Override public void onFailure(String r) {}
            @Override public void onError(Exception e) { System.out.println("[ERROR] " + e.getMessage()); }
        });
        System.out.println("[OK] 已拒绝好友请求: " + parts[1]);
    }

    private void handlePasswd(String[] parts) {
        if (parts.length < 3) { System.out.println("用法: passwd <旧密码> <新密码>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        authService.changePassword(user.getUserID(), parts[1], parts[2], new AuthService.AuthCallback() {
            @Override public void onSuccess(User u, String f) { System.out.println("[OK] 密码修改成功"); }
            @Override public void onFailure(String r) { System.out.println("[FAIL] 密码修改失败: " + r); }
            @Override public void onError(Exception e) { System.out.println("[ERROR] " + e.getMessage()); }
        });
    }

    private void handleSearch(String[] parts) {
        if (parts.length < 2) { System.out.println("用法: search <用户名>"); return; }
        friendService.searchUser(parts[1]);
        System.out.println("[INFO] 搜索中...");
    }

    private void handleHistory(String[] parts) {
        if (parts.length < 2) { System.out.println("用法: history <friendID>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        chatService.loadHistory(user.getUserID(), Integer.parseInt(parts[1]));
        System.out.println("[INFO] 请求消息历史...");
    }

    private void handleMarkRead(String[] parts) {
        if (parts.length < 2) { System.out.println("用法: markread <userID>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        try {
            MessageSender.sendMarkRead(user, parts[1]);
            System.out.println("[OK] 标记已读请求已发送 → " + parts[1]);
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private void handleBlock(String[] parts) {
        if (parts.length < 2) { System.out.println("用法: block <userID>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        try {
            MessageSender.sendBlockUser(user, parts[1]);
            System.out.println("[OK] 屏蔽请求已发送 → " + parts[1]);
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private void handleUnblock(String[] parts) {
        if (parts.length < 2) { System.out.println("用法: unblock <userID>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        try {
            MessageSender.sendUnblockUser(user, parts[1]);
            System.out.println("[OK] 取消屏蔽请求已发送 → " + parts[1]);
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private void handleDeleteFriend(String[] parts) {
        if (parts.length < 2) { System.out.println("用法: deletefriend <friendID>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        try {
            MessageSender.sendDeleteFriend(Integer.parseInt(parts[1]));
            System.out.println("[OK] 删除好友请求已发送 → " + parts[1]);
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private void handleCreateGroup(String[] parts) {
        if (parts.length < 2) { System.out.println("用法: creategroup <name>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        chatService.createGroup(parts[1]);
        System.out.println("[OK] 创建群请求已发送: " + parts[1]);
    }

    private void handleJoinGroup(String[] parts) {
        if (parts.length < 2) { System.out.println("用法: joingroup <groupID>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        chatService.joinGroup(Integer.parseInt(parts[1]));
        System.out.println("[OK] 加入群请求已发送: " + parts[1]);
    }

    private void handleGroupMsg(String[] parts) {
        if (parts.length < 3) { System.out.println("用法: groupmsg <groupID> <message>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        chatService.sendGroupMessage(Integer.parseInt(parts[1]), parts[2]);
        System.out.println("[OK] 群消息已发送 → 群" + parts[1]);
    }

    private void handleInvite(String[] parts) {
        if (parts.length < 3) { System.out.println("用法: invite <groupID> <userID>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        chatService.inviteToGroup(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        System.out.println("[OK] 邀请已发送 → 用户" + parts[2] + " 加入群" + parts[1]);
    }

    private void handleUnread() {
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        try {
            Message mess = new Message();
            mess.setSender(String.valueOf(user.getUserID()));
            mess.setMessageType(MessageType.GET_UNREAD_COUNT);
            Connection.getInstance().send(mess);
            System.out.println("[INFO] 查询未读消息数...");
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private void handleSetStatus(String[] parts) {
        if (parts.length < 2) { System.out.println("用法: setstatus <online|busy|away>"); return; }
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        try {
            Message mess = new Message();
            mess.setSender(String.valueOf(user.getUserID()));
            mess.setContent(parts[1]);
            mess.setMessageType(MessageType.SET_STATUS);
            Connection.getInstance().send(mess);
            System.out.println("[OK] 状态已设置为: " + parts[1]);
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private void handleInfo() {
        User user = authService.getCurrentUser();
        if (user == null) { System.out.println("[ERROR] 未登录"); return; }
        System.out.println("[INFO] 用户信息:");
        System.out.println("  ID: " + user.getUserID());
        System.out.println("  昵称: " + user.getUserName());
        System.out.println("  邮箱: " + user.getEmail());
        System.out.println("  电话: " + user.getTelNubmer());
    }

    private void handlePending() {
        // Check all pending messages
        boolean hasPending = false;
        // This is a simplified check - in real usage, the chat key format is "myIDtoSenderID"
        System.out.println("[INFO] 未读消息通过 [MSG] 通知实时推送");
    }

    private void handleStatus() {
        if (conn.isConnected()) {
            User user = authService.getCurrentUser();
            System.out.println("[OK] 已连接");
            if (user != null) {
                System.out.println("  当前用户: " + user.getUserName() + "#" + user.getUserID());
            }
        } else {
            System.out.println("[INFO] 未连接");
        }
    }

    private void handleDisconnect() {
        User user = authService.getCurrentUser();
        if (user != null && conn.isConnected()) {
            try {
                MessageSender.sendExit(user);
            } catch (Exception e) {
                // ignore
            }
        }
        conn.disconnect();
        authService.setCurrentUser(null);
        running = false;
        System.out.println("[OK] 已断开");
    }

    private void prompt() {
        User user = authService.getCurrentUser();
        System.out.print("[" + (user != null ? user.getUserName() : "未登录") + "]> ");
    }

    private void printHelp() {
        System.out.println("=== YYchat CLI ===");
        System.out.println("  login <id> <password>   - 登录");
        System.out.println("  register <name> <pwd>   - 注册");
        System.out.println("  send <toID> <message>   - 发送消息");
        System.out.println("  add <friendID>          - 添加好友");
        System.out.println("  request                 - 查看好友请求");
        System.out.println("  accept <friendID>       - 接受好友请求");
        System.out.println("  reject <friendID>       - 拒绝好友请求");
        System.out.println("  info                    - 查看个人信息");
        System.out.println("  pending                 - 查看未读消息");
        System.out.println("  status                  - 连接状态");
        System.out.println("  passwd <old> <new>      - 修改密码");
        System.out.println("  search <username>       - 搜索用户");
        System.out.println("  history <friendID>      - 查看消息历史");
        System.out.println("  unread                  - 查看未读消息数");
        System.out.println("  setstatus <online|busy|away> - 设置在线状态");
        System.out.println("  markread <userID>       - 标记消息已读");
        System.out.println("  block <userID>          - 屏蔽用户");
        System.out.println("  unblock <userID>        - 取消屏蔽");
        System.out.println("  deletefriend <friendID> - 删除好友");
        System.out.println("  creategroup <name>      - 创建群");
        System.out.println("  joingroup <groupID>     - 加入群");
        System.out.println("  groupmsg <groupID> <msg> - 发送群消息");
        System.out.println("  invite <groupID> <userID> - 邀请入群");
        System.out.println("  disconnect              - 断开连接");
        System.out.println("  help                    - 显示帮助");
    }
}
