package com.yychat.service;

import com.yychat.infra.*;
import com.yychat.model.*;
import com.yychat.util.YYChatLogger;

public class FriendService {
    private static FriendService instance;
    private Connection conn = Connection.getInstance();

    public interface FriendCallback {
        void onFriendListUpdated(String allFriend);
        void onFriendRequestReceived(String requests);
        void onSuccess(String message);
        void onFailure(String reason);
        void onError(Exception e);
    }

    private FriendService() {}

    public static FriendService getInstance() {
        if (instance == null) instance = new FriendService();
        return instance;
    }

    public void addFriend(User user, String friendID, FriendCallback callback) {
        try {
            MessageSender.sendAddFriend(user, friendID);
        } catch (Exception e) {
            YYChatLogger.error("添加好友失败", e);
            callback.onError(e);
        }
    }

    public void getFriendRequests(User user) {
        try {
            MessageSender.sendFriendRequest(user);
        } catch (Exception e) {
            YYChatLogger.error("查询好友请求失败", e);
        }
    }

    public void acceptFriend(User user, String friendID, FriendCallback callback) {
        try {
            MessageSender.sendAcceptFriend(user, friendID);
        } catch (Exception e) {
            YYChatLogger.error("接受好友失败", e);
            callback.onError(e);
        }
    }

    public void rejectFriend(User user, String friendID, FriendCallback callback) {
        try {
            MessageSender.sendRejectFriend(user, friendID);
        } catch (Exception e) {
            YYChatLogger.error("拒绝好友失败", e);
            callback.onError(e);
        }
    }

    public void updateUserInfo(User user, FriendCallback callback) {
        try {
            MessageSender.sendUpdateInfo(user);
        } catch (Exception e) {
            YYChatLogger.error("更新用户信息失败", e);
            callback.onError(e);
        }
    }

    public void searchUser(String username) {
        try {
            Message mess = new Message();
            mess.setContent(username);
            mess.setMessageType(MessageType.SEARCH_USER);
            Connection.getInstance().send(mess);
        } catch (Exception e) {
            YYChatLogger.error("搜索用户失败", e);
        }
    }

    public void deleteFriend(int friendID) {
        try {
            Message mess = new Message();
            mess.setSender(String.valueOf(AuthService.getInstance().getCurrentUser().getUserID()));
            mess.setContent(String.valueOf(friendID));
            mess.setMessageType(MessageType.DELETE_FRIEND);
            Connection.getInstance().send(mess);
        } catch (Exception e) {
            YYChatLogger.error("删除好友失败", e);
        }
    }

    public void registerHandlers(FriendCallback callback) {
        MessageRouter router = MessageRouter.getInstance();

        router.register(MessageType.ADD_NEW_FRIEND_SUCCESS, mess -> {
            callback.onFriendListUpdated(mess.getContent());
            callback.onSuccess("好友添加成功");
        });

        router.register(MessageType.ADD_NEW_FRIEND_FAILURE_ALREADY_FRIEND, mess -> {
            callback.onFailure("已经是好友");
        });

        router.register(MessageType.ADD_NEW_FRIEND_FAILURE_NO_USER, mess -> {
            callback.onFailure("用户不存在");
        });

        router.register(MessageType.FRIEND_REQUEST, mess -> {
            callback.onFriendRequestReceived(mess.getContent());
        });

        router.register(MessageType.FRIEND_REQUEST_UNACCEPT, mess -> {
            callback.onFailure("好友请求被拒绝");
        });

        router.register(MessageType.USER_UPDATE_INFO_SUCCESS, mess -> {
            callback.onSuccess("用户信息更新成功");
        });
    }
}
