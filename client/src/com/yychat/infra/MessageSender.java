package com.yychat.infra;

import java.io.IOException;
import com.yychat.model.*;
import com.yychat.service.AuthService;
import com.yychat.util.YYChatLogger;

public class MessageSender {
    private static Connection conn = Connection.getInstance();

    public static void sendChatMessage(String fromID, String toID, String content) throws IOException {
        Message mess = new Message();
        mess.setSender(fromID);
        mess.setRecevier(toID);
        mess.setContent(content);
        mess.setSendTime();
        mess.setMessageType(MessageType.COMMON_CHAT_MESSAGE);
        conn.send(mess);
        YYChatLogger.info("发送消息 " + fromID + " → " + toID + ": " + content);
    }

    public static void sendAddFriend(User user, String friendID) throws IOException {
        Message mess = new Message();
        mess.setUser(user);
        mess.setSender(String.valueOf(user.getUserID()));
        mess.setRecevier(friendID);
        mess.setContent(friendID);
        mess.setMessageType(MessageType.ADD_NEW_FRIEND);
        conn.send(mess);
    }

    public static void sendFriendRequest(User user) throws IOException {
        Message mess = new Message();
        mess.setUser(user);
        mess.setSender(String.valueOf(user.getUserID()));
        mess.setRecevier("Server");
        mess.setMessageType(MessageType.FRIEND_REQUEST);
        conn.send(mess);
    }

    public static void sendAcceptFriend(User user, String friendID) throws IOException {
        Message mess = new Message();
        mess.setUser(user);
        mess.setSender(String.valueOf(user.getUserID()));
        mess.setContent(friendID);
        mess.setMessageType(MessageType.FRIEND_REQUEST_ACCEPT);
        conn.send(mess);
    }

    public static void sendRejectFriend(User user, String friendID) throws IOException {
        Message mess = new Message();
        mess.setUser(user);
        mess.setSender(String.valueOf(user.getUserID()));
        mess.setContent(friendID);
        mess.setMessageType(MessageType.FRIEND_REQUEST_UNACCEPT);
        conn.send(mess);
    }

    public static void sendUpdateInfo(User user) throws IOException {
        Message mess = new Message();
        mess.setUser(user);
        mess.setSender(user.getUserName());
        mess.setRecevier("Server");
        mess.setMessageType(MessageType.USER_UPDATE_INFO);
        conn.send(mess);
    }

    public static void sendExit(User user) throws IOException {
        Message mess = new Message();
        mess.setUser(user);
        mess.setSender(user.getUserName());
        mess.setRecevier("Server");
        mess.setMessageType(MessageType.UESR_EXIT_SERVER_THREAD_CLOSE);
        conn.send(mess);
    }

    public static void sendOnlineNotification(String userName) throws IOException {
        Message mess = new Message();
        mess.setMessageType(MessageType.NEW_ONLINE_TO_ALL_FRIEND);
        mess.setSender(userName);
        conn.send(mess);
    }

    public static void sendMarkRead(User user, String fromUserID) throws IOException {
        Message mess = new Message();
        mess.setSender(String.valueOf(user.getUserID()));
        mess.setRecevier("Server");
        mess.setContent(fromUserID);
        mess.setMessageType(MessageType.MARK_READ);
        conn.send(mess);
    }

    public static void sendBlockUser(User user, String blockedID) throws IOException {
        Message mess = new Message();
        mess.setSender(String.valueOf(user.getUserID()));
        mess.setRecevier("Server");
        mess.setContent(blockedID);
        mess.setMessageType(MessageType.BLOCK_USER);
        conn.send(mess);
    }

    public static void sendUnblockUser(User user, String blockedID) throws IOException {
        Message mess = new Message();
        mess.setSender(String.valueOf(user.getUserID()));
        mess.setRecevier("Server");
        mess.setContent(blockedID);
        mess.setMessageType(MessageType.UNBLOCK_USER);
        conn.send(mess);
    }

    public static void sendBlockUser(int blockedID) throws IOException {
        Message mess = new Message();
        mess.setSender(String.valueOf(AuthService.getInstance().getCurrentUser().getUserID()));
        mess.setContent(String.valueOf(blockedID));
        mess.setMessageType(MessageType.BLOCK_USER);
        conn.send(mess);
    }

    public static void sendUnblockUser(int blockedID) throws IOException {
        Message mess = new Message();
        mess.setSender(String.valueOf(AuthService.getInstance().getCurrentUser().getUserID()));
        mess.setContent(String.valueOf(blockedID));
        mess.setMessageType(MessageType.UNBLOCK_USER);
        conn.send(mess);
    }

    public static void sendDeleteFriend(int friendID) throws IOException {
        Message mess = new Message();
        mess.setSender(String.valueOf(AuthService.getInstance().getCurrentUser().getUserID()));
        mess.setContent(String.valueOf(friendID));
        mess.setMessageType(MessageType.DELETE_FRIEND);
        conn.send(mess);
    }

    public static void sendStatus(String status) throws IOException {
        Message mess = new Message();
        mess.setSender(String.valueOf(AuthService.getInstance().getCurrentUser().getUserID()));
        mess.setContent(status);
        mess.setMessageType(MessageType.SET_STATUS);
        conn.send(mess);
    }
}
