package com.yychat.service;

import java.io.*;
import java.net.Socket;
import com.yychat.infra.Connection;
import com.yychat.model.*;
import com.yychat.util.YYChatLogger;

public class AuthService {
    private static AuthService instance;
    private User currentUser;

    public interface AuthCallback {
        void onSuccess(User user, String allFriend);
        void onFailure(String reason);
        void onError(Exception e);
    }

    private AuthService() {}

    public static AuthService getInstance() {
        if (instance == null) instance = new AuthService();
        return instance;
    }

    public void login(int userID, String password, AuthCallback callback) {
        try {
            // Use a temporary socket for login handshake
            Socket tempSocket = new Socket("127.0.0.1", 3456);
            ObjectOutputStream tempOos = new ObjectOutputStream(tempSocket.getOutputStream());
            tempOos.flush();
            ObjectInputStream tempOis = new ObjectInputStream(tempSocket.getInputStream());

            User user = new User();
            user.setUserID(userID);
            user.setPassword(password);
            user.setUserType(UserType.USER_LOGIN_VALIDATE);

            tempOos.writeObject(user);
            tempOos.flush();

            Message mess = (Message) tempOis.readObject();

            if (mess.getMessageType().equals(MessageType.LOGIN_VALIDATE_SUCCESS)) {
                currentUser = (User) tempOis.readObject();
                String allFriend = mess.getContent();
                YYChatLogger.info("登录成功 userID=" + userID);

                // Hand off socket to Connection singleton for ongoing communication
                Connection conn = Connection.getInstance();
                conn.adoptSocket(tempSocket, tempOos, tempOis);

                callback.onSuccess(currentUser, allFriend);
            } else {
                YYChatLogger.warn("登录失败 userID=" + userID);
                tempSocket.close();
                callback.onFailure("密码错误");
            }
        } catch (Exception e) {
            YYChatLogger.error("登录异常", e);
            callback.onError(e);
        }
    }

    public void register(String name, String password, AuthCallback callback) {
        try {
            Socket tempSocket = new Socket("127.0.0.1", 3456);
            ObjectOutputStream tempOos = new ObjectOutputStream(tempSocket.getOutputStream());
            tempOos.flush();
            ObjectInputStream tempOis = new ObjectInputStream(tempSocket.getInputStream());

            User user = new User();
            user.setUserName(name);
            user.setPassword(password);
            user.setUserType(UserType.USER_REGISTER);

            tempOos.writeObject(user);
            tempOos.flush();

            Message mess = (Message) tempOis.readObject();

            if (mess.getMessageType().equals(MessageType.USER_REGISTER_SUCCESS)) {
                YYChatLogger.info("注册成功 userName=" + name);
                callback.onSuccess(null, null);
            } else {
                YYChatLogger.warn("注册失败 userName=" + name);
                callback.onFailure("用户名已存在");
            }
            tempSocket.close();
        } catch (Exception e) {
            YYChatLogger.error("注册异常", e);
            callback.onError(e);
        }
    }

    public void changePassword(int userID, String oldPassword, String newPassword, AuthCallback callback) {
        try {
            Message mess = new Message();
            mess.setSender(String.valueOf(userID));
            mess.setContent(oldPassword + "|" + newPassword);
            mess.setMessageType(MessageType.CHANGE_PASSWORD);
            Connection.getInstance().send(mess);
        } catch (Exception e) {
            callback.onError(e);
        }
    }

    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User user) { this.currentUser = user; }
}
