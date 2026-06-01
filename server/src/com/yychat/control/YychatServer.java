package com.yychat.control;

import java.io.*;
import java.net.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.yychat.model.*;
import com.yychat.util.YYChatLogger;

public class YychatServer implements Runnable {
    private ServerSocket ss;
    private boolean running = false;
    private ExecutorService executorService;
    public static ConcurrentHashMap<User, Socket> hmSocket = new ConcurrentHashMap<>();
    public static ConcurrentHashMap<Integer, Socket> hmSocketByID = new ConcurrentHashMap<>();
    public YychatServer() {
        this.executorService = Executors.newCachedThreadPool(); // 线程池
    }

    @Override
    public void run() {
        try {
            ss = new ServerSocket(3456);
            YYChatLogger.info("服务器线程已启动，正在监听3456端口...");

            while (running) {
                try {
                    Socket s = ss.accept();
                    YYChatLogger.info("连接成功: " + s);
                    handleClient(s);
                } catch (IOException e) {
                    if (running) {
                        YYChatLogger.error("接受连接异常", e);
                    }
                }
            }
            ss.close();
        } catch (IOException e) {
            if (running) {
                YYChatLogger.error("服务器运行异常", e);
            }
        }
    }
    
    private void handleClient(Socket s) {
        try {
            ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
            ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());

            User user = (User) ois.readObject();
            int userID = user.getUserID();
            String password = user.getPassword();
            YYChatLogger.debug("收到登录信息 userID=" + userID);

            Message mess = new Message();

            if (user.getUserType().equals(UserType.USER_REGISTER)) {
                if (DBUtil.seekUser(user)) {
                    mess.setMessageType(MessageType.USER_REGISTER_FAILURE);
                    oos.writeObject(mess);
                    s.close();
                    return;
                } else {
                    DBUtil.insertIntoUser(user);
                    mess.setUser(user);
                    mess.setMessageType(MessageType.USER_REGISTER_SUCCESS);
                    oos.writeObject(mess);
                    s.close();
                    return;
                }
            }

            if (user.getUserType().equals(UserType.USER_LOGIN_VALIDATE)) {
                boolean loginSuccess = DBUtil.loginValidate(user);
                if (loginSuccess) {
                    YYChatLogger.info("密码验证通过 userID=" + userID);

                    String allFriend = DBUtil.seekAllFriend(userID, 1);
                    mess.setContent(allFriend);
                    mess.setMessageType(MessageType.LOGIN_VALIDATE_SUCCESS);
                    oos.writeObject(mess);
                    user = DBUtil.setUserInfo(userID);
                    hmSocket.put(user, s);
                    hmSocketByID.put(user.getUserID(), s);

                    oos.writeObject(user);
                    ServerRecevierThread receiverThread = new ServerRecevierThread(s, ois, oos);
                    receiverThread.setCurrentUser(user);
                    executorService.execute(receiverThread);//线程池
                    YYChatLogger.info("为用户 " + userID + " 启动消息处理线程");
                } else {
                    YYChatLogger.warn("密码验证失败 userID=" + userID);
                    mess.setMessageType(MessageType.LOGIN_VALIDATE_FAILURE);
                    oos.writeObject(mess);
                    s.close();
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            YYChatLogger.error("客户端处理异常", e);
        }
    }
    public void startServer() {
        if (!running) {
            running = true;
            new Thread(this).start();
        }
    }

    public void closeServer() {
        running = false;
        try {
            if (ss != null && !ss.isClosed()) {
                ss.close();
            }
        } catch (IOException e) {
            YYChatLogger.error("关闭服务器异常", e);
        }
        executorService.shutdown(); // 线程池
        YYChatLogger.info("服务器已停止");
    }
}
