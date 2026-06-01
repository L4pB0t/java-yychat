package com.yychat.control;

import java.io.*;
import java.net.*;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import javafx.application.Platform;
import com.yychat.fxview.CustomDialog;
import com.yychat.fxview.FriendListView;
import com.yychat.fxview.ChatView;
import com.yychat.infra.Connection;
import com.yychat.model.*;
import com.yychat.util.YYChatLogger;

public class ClientRecevierThread extends Thread{
	public static Map<String, List<Message>> pendingMessages = new HashMap<>();
	private Connection conn;

	public ClientRecevierThread(Connection conn) {
		this.conn = conn;
	}

	public void run() {
		YYChatLogger.info("消息接收线程启动");
		while(true) {
			try {
				Message mess = conn.readMessage();

				if(mess.getMessageType().equals(MessageType.UESR_EXIT_CLIENT_THREAD_CLOSE)) {
					YYChatLogger.info("关闭用户接收线程");
					conn.disconnect();
					break;
				}
				if(mess.getMessageType().equals(MessageType.FRIEND_REQUEST)) {
					YYChatLogger.debug("收到消息 type=" + mess.getMessageType());
					int receiver = Integer.parseInt(mess.getRecevier());
					FriendListView flv = FriendListView.instances.get(receiver);
					String allFriendRequest=mess.getContent();
					if(flv != null) {
						Platform.runLater(() -> {
							flv.showAllRequest(allFriendRequest);
						});
					}
				}
				if(mess.getMessageType().equals(MessageType.USER_UPDATE_INFO_SUCCESS)) {
					YYChatLogger.debug("收到消息 type=" + mess.getMessageType());
					YYChatLogger.info("修改用户信息成功!");
					User sender=mess.getUser();
					FriendListView flv = FriendListView.instances.get(sender.getUserID());
					if(flv != null) {
						Platform.runLater(() -> {
							flv.refreshUserInfo(sender);
						});
					}
				}
				if(mess.getMessageType().equals(MessageType.FRIEND_REQUEST_UNACCEPT)) {
					YYChatLogger.debug("收到消息 type=" + mess.getMessageType());
					Platform.runLater(() -> {
						CustomDialog.showInfo("提示", "好友拒绝了你的申请！");
					});
				}
				if(mess.getMessageType().equals(MessageType.ADD_NEW_FRIEND_SUCCESS)) {
					YYChatLogger.debug("收到消息 type=" + mess.getMessageType());
					Platform.runLater(() -> {
						CustomDialog.showInfo("提示", "添加好友成功！");
					});
					int senderID = Integer.parseInt(mess.getSender());
					FriendListView flv = FriendListView.instances.get(senderID);
					if(flv != null) {
						flv.refreshFriendList(mess.getContent());
					}
				}

				if(mess.getMessageType().equals(MessageType.ADD_NEW_FRIEND_FAILURE_ALREADY_FRIEND)) {
					YYChatLogger.debug("收到消息 type=" + mess.getMessageType());
					Platform.runLater(() -> {
						CustomDialog.showInfo("提示", "你们已经是好友了，添加失败！");
					});
				}

				if(mess.getMessageType().equals(MessageType.ADD_NEW_FRIEND_FAILURE_NO_USER)) {
					YYChatLogger.debug("收到消息 type=" + mess.getMessageType());
					Platform.runLater(() -> {
						CustomDialog.showInfo("提示", "新好友名字不存在，添加失败！");
					});
				}

				if(mess.getMessageType().equals(MessageType.COMMON_CHAT_MESSAGE)) {
					String recevier=mess.getRecevier();
					String sender=mess.getSender();
					Platform.runLater(() -> {
						ChatView fc = ChatView.openViews.get(recevier+"to"+sender);
						if(fc!=null) {
							YYChatLogger.info("收到消息 " + sender + " → " + recevier + ": " + mess.getContent());
							fc.appendMessage(mess);
						} else {
							String key = recevier + "to" + sender;
							pendingMessages.computeIfAbsent(key, k -> new ArrayList<>()).add(mess);
							YYChatLogger.info("消息已缓存 key=" + key + " from " + sender);
							FriendListView fl2 = FriendListView.instances.get(Integer.parseInt(recevier));
							if(fl2 != null) {
								YYChatLogger.info("发送消息通知: " + sender + " → " + recevier);
								fl2.showNotification(sender, mess.getContent());
							}
						}
					});
				}

				if(mess.getMessageType().equals(MessageType.RESPONSE_ONLINE_FRIEND)) {
					YYChatLogger.debug("收到消息 type=" + mess.getMessageType());
					Platform.runLater(() -> {
						FriendListView fl = FriendListView.instances.get(Integer.parseInt(mess.getRecevier()));
						if(fl != null) fl.activeOnlineFriendIcon(mess);
					});
				}

				if(mess.getMessageType().equals(MessageType.NEW_ONLINE_FRIEND)) {
					YYChatLogger.debug("收到消息 type=" + mess.getMessageType());
					String recevier=mess.getRecevier();
					String sender=mess.getSender();
					Platform.runLater(() -> {
						FriendListView fl = FriendListView.instances.get(Integer.parseInt(recevier));
						if(fl != null) fl.activeNewOnlineFriendIcon(sender);
					});
				}
			}catch(IOException e) {
				YYChatLogger.error("接收消息异常: " + e.getClass().getSimpleName() + ": " + e.getMessage());
				break;
			}catch(ClassNotFoundException e) {
				YYChatLogger.error("接收消息异常: " + e.getMessage());
			}
		}
	}
}
