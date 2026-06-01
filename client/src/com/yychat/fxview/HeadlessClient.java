package com.yychat.fxview;

import java.io.*;
import java.net.Socket;
import java.util.*;
import com.yychat.control.*;
import com.yychat.model.*;
import com.yychat.util.YYChatLogger;

public class HeadlessClient {
    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;
    private User currentUser;
    private boolean running = true;
    private Map<String, List<Message>> pendingMessages = new HashMap<>();

    public static void main(String[] args) {
        YYChatLogger.init("yychat-headless.log");
        HeadlessClient client = new HeadlessClient();
        client.start();
    }

    public void start() {
        System.out.println("=== YYchat Headless Client ===");
        System.out.println("命令:");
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
        System.out.println("  disconnect              - 断开连接");
        System.out.println("  help                    - 显示帮助");
        System.out.println();

        Scanner scanner = new Scanner(System.in);
        while (running) {
            System.out.print("[" + (currentUser != null ? currentUser.getUserName() : "未登录") + "]> ");
            if (!scanner.hasNextLine()) break;

            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\s+", 3);
            String cmd = parts[0].toLowerCase();

            try {
                switch (cmd) {
                    case "login":
                        if (parts.length < 3) { System.out.println("用法: login <id> <password>"); break; }
                        handleLogin(Integer.parseInt(parts[1]), parts[2]);
                        break;

                    case "register":
                        if (parts.length < 3) { System.out.println("用法: register <name> <password>"); break; }
                        handleRegister(parts[1], parts[2]);
                        break;

                    case "send":
                        if (parts.length < 3) { System.out.println("用法: send <toID> <message>"); break; }
                        handleSendMessage(parts[1], parts[2]);
                        break;

                    case "add":
                        if (parts.length < 2) { System.out.println("用法: add <friendID>"); break; }
                        handleAddFriend(parts[1]);
                        break;

                    case "request":
                        handleFriendRequest();
                        break;

                    case "accept":
                        if (parts.length < 2) { System.out.println("用法: accept <friendID>"); break; }
                        handleAcceptReject(parts[1], true);
                        break;

                    case "reject":
                        if (parts.length < 2) { System.out.println("用法: reject <friendID>"); break; }
                        handleAcceptReject(parts[1], false);
                        break;

                    case "info":
                        handleUserInfo();
                        break;

                    case "pending":
                        handlePendingMessages();
                        break;

                    case "status":
                        handleStatus();
                        break;

                    case "disconnect":
                        handleDisconnect();
                        break;

                    case "help":
                        System.out.println("=== 命令列表 ===");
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
                        System.out.println("  disconnect              - 断开连接");
                        break;

                    default:
                        System.out.println("[ERROR] 未知命令: " + cmd);
                }
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
                YYChatLogger.error("命令执行异常: " + line, e);
            }
        }
        scanner.close();
    }

    private void handleLogin(int userID, String password) throws Exception {
        if (socket != null && !socket.isClosed()) {
            System.out.println("[WARN] 已连接，先断开");
            socket.close();
        }

        socket = new Socket("127.0.0.1", 3456);
        oos = new ObjectOutputStream(socket.getOutputStream());
        oos.flush();
        ois = new ObjectInputStream(socket.getInputStream());

        User user = new User();
        user.setUserID(userID);
        user.setPassword(password);
        user.setUserType(UserType.USER_LOGIN_VALIDATE);

        oos.writeObject(user);
        oos.flush();

        Message mess = (Message) ois.readObject();
        if (mess.getMessageType().equals(MessageType.LOGIN_VALIDATE_SUCCESS)) {
            currentUser = (User) ois.readObject();
            System.out.println("[OK] 登录成功: " + currentUser.getUserName() + "#" + currentUser.getUserID());

            // Start receiver thread
            startReceiver();

            // Send online notification
            Message onlineMsg = new Message();
            onlineMsg.setMessageType(MessageType.NEW_ONLINE_TO_ALL_FRIEND);
            onlineMsg.setSender(currentUser.getUserName());
            oos.writeObject(onlineMsg);
            oos.flush();
        } else {
            System.out.println("[FAIL] 登录失败: 密码错误");
            socket.close();
        }
    }

    private void handleRegister(String name, String password) throws Exception {
        Socket regSocket = new Socket("127.0.0.1", 3456);
        ObjectOutputStream regOos = new ObjectOutputStream(regSocket.getOutputStream());
        regOos.flush();
        ObjectInputStream regOis = new ObjectInputStream(regSocket.getInputStream());

        User user = new User();
        user.setUserName(name);
        user.setPassword(password);
        user.setUserType(UserType.USER_REGISTER);

        regOos.writeObject(user);
        regOos.flush();

        Message mess = (Message) regOis.readObject();
        if (mess.getMessageType().equals(MessageType.USER_REGISTER_SUCCESS)) {
            System.out.println("[OK] 注册成功: " + name + " (ID: " + mess.getUser().getUserID() + ")");
        } else {
            System.out.println("[FAIL] 注册失败: 用户名已存在");
        }
        regSocket.close();
    }

    private void handleSendMessage(String toID, String content) throws Exception {
        if (currentUser == null) { System.out.println("[ERROR] 未登录"); return; }

        Message mess = new Message();
        mess.setSender(String.valueOf(currentUser.getUserID()));
        mess.setRecevier(toID);
        mess.setContent(content);
        mess.setSendTime();
        mess.setMessageType(MessageType.COMMON_CHAT_MESSAGE);

        oos.writeObject(mess);
        oos.flush();
        System.out.println("[OK] 消息已发送 → " + toID);
    }

    private void handleAddFriend(String friendID) throws Exception {
        if (currentUser == null) { System.out.println("[ERROR] 未登录"); return; }

        Message mess = new Message();
        mess.setUser(currentUser);
        mess.setSender(String.valueOf(currentUser.getUserID()));
        mess.setRecevier(friendID);
        mess.setContent(friendID);
        mess.setMessageType(MessageType.ADD_NEW_FRIEND);

        oos.writeObject(mess);
        oos.flush();
        System.out.println("[OK] 好友请求已发送 → " + friendID);
    }

    private void handleFriendRequest() throws Exception {
        if (currentUser == null) { System.out.println("[ERROR] 未登录"); return; }

        Message mess = new Message();
        mess.setUser(currentUser);
        mess.setSender(String.valueOf(currentUser.getUserID()));
        mess.setRecevier("Server");
        mess.setMessageType(MessageType.FRIEND_REQUEST);

        oos.writeObject(mess);
        oos.flush();
    }

    private void handleAcceptReject(String friendID, boolean accept) throws Exception {
        if (currentUser == null) { System.out.println("[ERROR] 未登录"); return; }

        Message mess = new Message();
        mess.setUser(currentUser);
        mess.setSender(String.valueOf(currentUser.getUserID()));
        mess.setContent(friendID);
        mess.setMessageType(accept ? MessageType.FRIEND_REQUEST_ACCEPT : MessageType.FRIEND_REQUEST_UNACCEPT);

        oos.writeObject(mess);
        oos.flush();
        System.out.println("[OK] 已" + (accept ? "接受" : "拒绝") + "好友请求: " + friendID);
    }

    private void handleUserInfo() {
        if (currentUser == null) { System.out.println("[ERROR] 未登录"); return; }
        System.out.println("[INFO] 用户信息:");
        System.out.println("  ID: " + currentUser.getUserID());
        System.out.println("  昵称: " + currentUser.getUserName());
        System.out.println("  邮箱: " + currentUser.getEmail());
        System.out.println("  电话: " + currentUser.getTelNubmer());
    }

    private void handlePendingMessages() {
        if (pendingMessages.isEmpty()) {
            System.out.println("[INFO] 无未读消息");
        } else {
            for (Map.Entry<String, List<Message>> entry : pendingMessages.entrySet()) {
                System.out.println("[PENDING] " + entry.getKey() + ": " + entry.getValue().size() + " 条");
                for (Message msg : entry.getValue()) {
                    System.out.println("  " + msg.getSender() + ": " + msg.getContent());
                }
            }
        }
    }

    private void handleStatus() {
        if (socket != null && !socket.isClosed()) {
            System.out.println("[OK] 已连接到 " + socket.getRemoteSocketAddress());
            if (currentUser != null) {
                System.out.println("  当前用户: " + currentUser.getUserName() + "#" + currentUser.getUserID());
            }
        } else {
            System.out.println("[INFO] 未连接");
        }
    }

    private void handleDisconnect() throws Exception {
        if (currentUser != null && socket != null && !socket.isClosed()) {
            Message mess = new Message();
            mess.setUser(currentUser);
            mess.setSender(currentUser.getUserName());
            mess.setRecevier("Server");
            mess.setMessageType(MessageType.UESR_EXIT_SERVER_THREAD_CLOSE);
            oos.writeObject(mess);
            oos.flush();
        }
        if (socket != null) socket.close();
        currentUser = null;
        running = false;
        System.out.println("[OK] 已断开");
    }

    private void startReceiver() {
        Thread receiver = new Thread(() -> {
            while (running && socket != null && !socket.isClosed()) {
                try {
                    Message mess = (Message) ois.readObject();
                    handleMessage(mess);
                } catch (Exception e) {
                    if (running) {
                        System.out.println("[ERROR] 接收消息异常: " + e.getMessage());
                    }
                    break;
                }
            }
        });
        receiver.setDaemon(true);
        receiver.start();
    }

    private void handleMessage(Message mess) {
        String type = mess.getMessageType();

        switch (type) {
            case MessageType.COMMON_CHAT_MESSAGE:
                String sender = mess.getSender();
                String content = mess.getContent();
                System.out.println("\n[MSG] " + sender + ": " + content);
                break;

            case MessageType.ADD_NEW_FRIEND_SUCCESS:
                System.out.println("\n[EVENT] 好友添加成功");
                break;

            case MessageType.ADD_NEW_FRIEND_FAILURE_ALREADY_FRIEND:
                System.out.println("\n[EVENT] 已经是好友");
                break;

            case MessageType.ADD_NEW_FRIEND_FAILURE_NO_USER:
                System.out.println("\n[EVENT] 用户不存在");
                break;

            case MessageType.FRIEND_REQUEST:
                System.out.println("\n[EVENT] 收到好友请求: " + mess.getContent());
                break;

            case MessageType.FRIEND_REQUEST_UNACCEPT:
                System.out.println("\n[EVENT] 好友请求被拒绝");
                break;

            case MessageType.USER_UPDATE_INFO_SUCCESS:
                System.out.println("\n[EVENT] 用户信息更新成功");
                break;

            case MessageType.RESPONSE_ONLINE_FRIEND:
                System.out.println("\n[EVENT] 在线好友: " + mess.getContent());
                break;

            case MessageType.NEW_ONLINE_FRIEND:
                System.out.println("\n[EVENT] 好友上线: " + mess.getSender());
                break;

            default:
                System.out.println("\n[UNKNOWN] type=" + type + " content=" + mess.getContent());
        }
        System.out.print("[" + (currentUser != null ? currentUser.getUserName() : "未登录") + "]> ");
    }
}
