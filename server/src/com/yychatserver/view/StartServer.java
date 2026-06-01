package com.yychatserver.view;

import java.util.Scanner;
import com.yychat.control.DBUtil;
import com.yychat.control.YychatServer;
import com.yychat.model.*;
import com.yychat.util.YYChatLogger;

public class StartServer {
    private static YychatServer ys;

    public static void main(String[] args) {
        YYChatLogger.init("yychat-server.log");
        YYChatLogger.info("服务器启动");

        // Start server
        ys = new YychatServer();
        ys.startServer();

        // Shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            YYChatLogger.info("收到关闭信号，正在停止服务器...");
            if (ys != null) {
                ys.closeServer();
            }
        }));

        // Command loop
        System.out.println("=== YYchat 服务器 ===");
        System.out.println("命令: status | search <id> | stop | help");
        System.out.println();

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) break;

            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\s+", 2);
            String cmd = parts[0].toLowerCase();

            switch (cmd) {
                case "status":
                    YYChatLogger.info("在线用户数: " + YychatServer.hmSocketByID.size());
                    System.out.println("在线用户: " + YychatServer.hmSocketByID.size());
                    break;

                case "search":
                    if (parts.length < 2) {
                        System.out.println("用法: search <用户ID>");
                        break;
                    }
                    try {
                        int userID = Integer.parseInt(parts[1].trim());
                        String user = DBUtil.searchUser(userID);
                        if (user != null && !user.isEmpty()) {
                            System.out.println("找到用户: " + user + "#" + userID);
                        } else {
                            System.out.println("未找到用户: " + userID);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("用户ID必须是数字");
                    }
                    break;

                case "stop":
                    YYChatLogger.info("正在停止服务器...");
                    ys.closeServer();
                    System.out.println("服务器已停止");
                    scanner.close();
                    System.exit(0);
                    break;

                case "help":
                    System.out.println("=== 命令列表 ===");
                    System.out.println("  status       - 显示在线用户数");
                    System.out.println("  search <id>  - 查找用户");
                    System.out.println("  stop         - 停止服务器");
                    System.out.println("  help         - 显示帮助");
                    break;

                default:
                    System.out.println("未知命令: " + cmd + "，输入 help 查看帮助");
            }
        }
        scanner.close();
    }
}
