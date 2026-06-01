package com.yychat.service;

import com.yychat.infra.*;
import com.yychat.model.*;
import com.yychat.util.YYChatLogger;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;

public class ChatService {
    private static ChatService instance;
    private Connection conn = Connection.getInstance();
    private Map<String, List<Message>> pendingMessages = new HashMap<>();

    public interface ChatCallback {
        void onMessageReceived(Message mess);
        void onMessageSent(String toID);
        void onError(Exception e);
    }

    private ChatService() {}

    public static ChatService getInstance() {
        if (instance == null) instance = new ChatService();
        return instance;
    }

    public void sendMessage(String fromID, String toID, String content, ChatCallback callback) {
        try {
            MessageSender.sendChatMessage(fromID, toID, content);
            callback.onMessageSent(toID);
        } catch (Exception e) {
            YYChatLogger.error("发送消息失败", e);
            callback.onError(e);
        }
    }

    public void registerHandler(ChatCallback callback) {
        MessageRouter.getInstance().register(MessageType.COMMON_CHAT_MESSAGE, mess -> {
            callback.onMessageReceived(mess);
        });
        MessageRouter.getInstance().register(MessageType.LOAD_HISTORY, mess -> {
            String[] lines = mess.getContent().split("\n");
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|", 3);
                if (parts.length >= 2) {
                    Message historyMsg = new Message();
                    historyMsg.setSender(parts[0]);
                    historyMsg.setContent(parts[1]);
                    historyMsg.setMessageType(MessageType.COMMON_CHAT_MESSAGE);
                    callback.onMessageReceived(historyMsg);
                }
            }
        });
        MessageRouter.getInstance().register(MessageType.GROUP_CHAT_MESSAGE, mess -> {
            callback.onMessageReceived(mess);
        });
    }

    public void loadHistory(int myID, int friendID) {
        try {
            Message mess = new Message();
            mess.setSender(String.valueOf(myID));
            mess.setRecevier(String.valueOf(friendID));
            mess.setMessageType(MessageType.LOAD_HISTORY);
            Connection.getInstance().send(mess);
        } catch (Exception e) {
            YYChatLogger.error("请求消息历史失败", e);
        }
    }

    public void cacheMessage(String key, Message mess) {
        pendingMessages.computeIfAbsent(key, k -> new ArrayList<>()).add(mess);
    }

    public List<Message> getPendingMessages(String key) {
        List<Message> messages = pendingMessages.get(key);
        if (messages != null) {
            pendingMessages.remove(key);
            return messages;
        }
        return new ArrayList<>();
    }

    public boolean hasPendingMessages(String key) {
        return pendingMessages.containsKey(key) && !pendingMessages.get(key).isEmpty();
    }

    public void createGroup(String groupName) {
        try {
            Message mess = new Message();
            mess.setSender(String.valueOf(AuthService.getInstance().getCurrentUser().getUserID()));
            mess.setContent(groupName);
            mess.setMessageType(MessageType.CREATE_GROUP);
            Connection.getInstance().send(mess);
        } catch (Exception e) {
            YYChatLogger.error("创建群失败", e);
        }
    }

    public void joinGroup(int groupID) {
        try {
            Message mess = new Message();
            mess.setSender(String.valueOf(AuthService.getInstance().getCurrentUser().getUserID()));
            mess.setContent(String.valueOf(groupID));
            mess.setMessageType(MessageType.JOIN_GROUP);
            Connection.getInstance().send(mess);
        } catch (Exception e) {
            YYChatLogger.error("加入群失败", e);
        }
    }

    public void sendGroupMessage(int groupID, String content) {
        try {
            Message mess = new Message();
            mess.setSender(String.valueOf(AuthService.getInstance().getCurrentUser().getUserID()));
            mess.setRecevier(String.valueOf(groupID));
            mess.setContent(content);
            mess.setSendTime();
            mess.setMessageType(MessageType.GROUP_CHAT_MESSAGE);
            Connection.getInstance().send(mess);
        } catch (Exception e) {
            YYChatLogger.error("发送群消息失败", e);
        }
    }

    public void inviteToGroup(int groupID, int userID) {
        try {
            Message mess = new Message();
            mess.setSender(String.valueOf(AuthService.getInstance().getCurrentUser().getUserID()));
            mess.setContent(groupID + "," + userID);
            mess.setMessageType(MessageType.INVITE_TO_GROUP);
            Connection.getInstance().send(mess);
        } catch (Exception e) {
            YYChatLogger.error("邀请入群失败", e);
        }
    }
}
