package com.yychat.control;

import com.yychat.model.*;
import com.yychat.util.YYChatLogger;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.net.Socket;
import java.io.ObjectOutputStream;
import java.util.List;
import java.util.Set;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServerRecevierThread extends Thread {
	Socket s;
	ObjectInputStream ois;
	ObjectOutputStream oos;
	User currentUser;
	public static Map<Integer, ObjectOutputStream> userStreams = new ConcurrentHashMap<>();

	public ServerRecevierThread(Socket s, ObjectInputStream ois, ObjectOutputStream oos) {
		this.s = s;
		this.ois = ois;
		this.oos = oos;
	}

	public void setCurrentUser(User user) {
		this.currentUser = user;
	}
	public void run() {
		YYChatLogger.debug("消息处理线程启动");
		if (currentUser != null) {
			userStreams.put(currentUser.getUserID(), oos);
			// Send offline messages
			try {
				List<Message> offlineMessages = DBUtil.getUndeliveredMessages(currentUser.getUserID());
				for (Message offlineMsg : offlineMessages) {
					offlineMsg.setMessageType(MessageType.COMMON_CHAT_MESSAGE);
					oos.writeObject(offlineMsg);
					oos.flush();
					YYChatLogger.info("投递离线消息: " + offlineMsg.getSender() + " → " + offlineMsg.getRecevier());
				}
			} catch (Exception e) {
				YYChatLogger.error("投递离线消息失败", e);
			}
		}
		while(true) {
			try {
				Message mess = (Message) ois.readObject();

				if(mess.getMessageType().equals(MessageType.UESR_EXIT_SERVER_THREAD_CLOSE)) {
					String sender = mess.getSender();
					YYChatLogger.info(sender + " 用户退出");
					// Remove user from tracking maps
					Iterator<Map.Entry<User, Socket>> iterator = YychatServer.hmSocket.entrySet().iterator();
					while (iterator.hasNext()) {
					    Map.Entry<User, Socket> entry = iterator.next();
					    User user = entry.getKey();
					    if (user.isEqual(mess.getUser())) {
					        iterator.remove();
					    }
					}
					YychatServer.hmSocketByID.remove(mess.getUser().getUserID());
					userStreams.remove(mess.getUser().getUserID());
					// Send close signal to client then close socket
					mess.setMessageType(MessageType.UESR_EXIT_CLIENT_THREAD_CLOSE);
					oos.writeObject(mess);
					oos.flush();
					s.close();
					break;
				}
				if (mess.getMessageType().equals(MessageType.FRIEND_REQUEST_ACCEPT)) {
					int sender = mess.getUser().getUserID();
					int newFriend = Integer.parseInt(mess.getContent());
					YYChatLogger.info("好友请求已接受 sender=" + sender + " newFriend=" + newFriend);
					DBUtil.insertIntoFriend(sender,newFriend,1);
					DBUtil.insertIntoFriend(newFriend,sender,1);
					DBUtil.deleteFriendRequest(sender, newFriend);
					DBUtil.deleteFriendRequest(newFriend, sender);

					String allFriend1 = DBUtil.seekAllFriend(sender, 1);
					mess.setSender(String.valueOf(sender));
					mess.setContent(allFriend1);
					mess.setMessageType(MessageType.ADD_NEW_FRIEND_SUCCESS);
					sendMessage(sender, mess);

					String allFriend2 = DBUtil.seekAllFriend(newFriend, 1);
					mess.setSender(String.valueOf(newFriend));
					mess.setContent(allFriend2);
					mess.setMessageType(MessageType.ADD_NEW_FRIEND_SUCCESS);
					sendMessage(newFriend, mess);
				}
				if (mess.getMessageType().equals(MessageType.FRIEND_REQUEST_UNACCEPT)) {
					int sender = mess.getUser().getUserID();
					int newFriend = Integer.parseInt(mess.getContent());
					YYChatLogger.info("好友请求已拒绝");
					DBUtil.deleteFriendRequest(sender, newFriend);
					DBUtil.deleteFriendRequest(newFriend, sender);

					mess.setSender(String.valueOf(sender));
					mess.setMessageType(MessageType.FRIEND_REQUEST_UNACCEPT);
					sendMessage(sender, mess);

					mess.setSender(String.valueOf(newFriend));
					mess.setMessageType(MessageType.FRIEND_REQUEST_UNACCEPT);
					sendMessage(newFriend, mess);
				}
				if (mess.getMessageType().equals(MessageType.USER_UPDATE_INFO)) {
				    User user = mess.getUser();
				    YYChatLogger.info("更新用户信息 userID=" + user.getUserID());
				    try {
				        DBUtil.userUpdateInfo(user);
				        mess.setMessageType(MessageType.USER_UPDATE_INFO_SUCCESS);
				        user = DBUtil.setUserInfo(user.getUserID());
				        mess.setUser(user);
				        oos.writeObject(mess);
				        oos.flush();
				    } catch (Exception e) {
				        YYChatLogger.error("用户信息更新失败 userID=" + user.getUserID(), e);
				    }
				}
				if(mess.getMessageType().equals(MessageType.FRIEND_REQUEST)) {
					int sender = Integer.parseInt(mess.getSender());
					YYChatLogger.debug("查询好友请求 userID=" + sender);
					mess.setRecevier(mess.getSender());
					mess.setMessageType(MessageType.FRIEND_REQUEST);
					mess.setContent(DBUtil.seekFriendRequest(sender));
					oos.writeObject(mess);
					oos.flush();
				}
				if(mess.getMessageType().equals(MessageType.ADD_NEW_FRIEND)) {
					int sender = Integer.parseInt(mess.getSender());
					int newFriend = Integer.parseInt(mess.getContent());
					YYChatLogger.info("添加好友请求 sender=" + sender + " target=" + newFriend);
					if(DBUtil.seekUser(mess.getUser())) {
						if(DBUtil.seekFriend(sender,newFriend,1)) {
							mess.setMessageType(MessageType.ADD_NEW_FRIEND_FAILURE_ALREADY_FRIEND);
							sendMessage(sender, mess);
						}else {
							DBUtil.saveFriendRequest(newFriend,sender);
							mess.setMessageType(MessageType.FRIEND_REQUEST);
							mess.setContent(DBUtil.seekFriendRequest(newFriend));
							sendMessage(newFriend, mess);
						}
					}else {
						mess.setMessageType(MessageType.ADD_NEW_FRIEND_FAILURE_NO_USER);
						sendMessage(sender, mess);
					}
				}
				if(mess.getMessageType().equals(MessageType.COMMON_CHAT_MESSAGE)) {
					YYChatLogger.info(mess.getSender() + " → " + mess.getRecevier() + ": " + mess.getContent());
					int senderID = Integer.parseInt(mess.getSender());
					int receiverID = Integer.parseInt(mess.getRecevier());
					if (DBUtil.isBlocked(receiverID, senderID)) {
						YYChatLogger.info("消息被屏蔽: " + senderID + " → " + receiverID);
					} else {
						mess.setSendTime();
						DBUtil.saveMessage(mess);
						sendMessage(receiverID, mess);
					}
				}
				if(mess.getMessageType().equals(MessageType.MARK_READ)) {
					int senderID = Integer.parseInt(mess.getContent());
					int receiverID = Integer.parseInt(mess.getSender());
					DBUtil.markMessagesRead(senderID, receiverID);
					ObjectOutputStream senderOos = userStreams.get(senderID);
					if (senderOos != null) {
						Message receipt = new Message();
						receipt.setMessageType(MessageType.READ_RECEIPT);
						receipt.setSender(String.valueOf(receiverID));
						receipt.setContent(String.valueOf(receiverID));
						senderOos.writeObject(receipt);
						senderOos.flush();
					}
				}
				if(mess.getMessageType().equals(MessageType.BLOCK_USER)) {
					int blockerID = Integer.parseInt(mess.getSender());
					int blockedID = Integer.parseInt(mess.getContent());
					boolean success = DBUtil.blockUser(blockerID, blockedID);
					Message response = new Message();
					response.setMessageType(MessageType.BLOCK_USER_SUCCESS);
					response.setContent(String.valueOf(blockedID));
					response.setSender("Server");
					oos.writeObject(response);
					oos.flush();
				}
				if(mess.getMessageType().equals(MessageType.UNBLOCK_USER)) {
					int blockerID = Integer.parseInt(mess.getSender());
					int blockedID = Integer.parseInt(mess.getContent());
					boolean success = DBUtil.unblockUser(blockerID, blockedID);
					Message response = new Message();
					response.setMessageType(MessageType.UNBLOCK_USER_SUCCESS);
					response.setContent(String.valueOf(blockedID));
					response.setSender("Server");
					oos.writeObject(response);
					oos.flush();
				}
				if(mess.getMessageType().equals(MessageType.DELETE_FRIEND)) {
					int senderID = Integer.parseInt(mess.getSender());
					int friendID = Integer.parseInt(mess.getContent());
					boolean success = DBUtil.deleteFriend(senderID, friendID);
					Message response = new Message();
					if (success) {
						response.setMessageType(MessageType.DELETE_FRIEND_SUCCESS);
						response.setContent(String.valueOf(friendID));
						// Send updated friend list to both users
						String allFriend1 = DBUtil.seekAllFriend(senderID, 1);
						sendMessage(senderID, createFriendListResponse(senderID, allFriend1));
						String allFriend2 = DBUtil.seekAllFriend(friendID, 1);
						sendMessage(friendID, createFriendListResponse(friendID, allFriend2));
					} else {
						response.setMessageType(MessageType.DELETE_FRIEND_FAILURE);
					}
					response.setSender("Server");
					oos.writeObject(response);
					oos.flush();
				}
				if(mess.getMessageType().equals(MessageType.LOAD_HISTORY)) {
					int userID1 = Integer.parseInt(mess.getSender());
					int userID2 = Integer.parseInt(mess.getRecevier());
					List<Message> history = DBUtil.loadMessageHistory(userID1, userID2, 50);
					Message response = new Message();
					response.setMessageType(MessageType.LOAD_HISTORY);
					response.setSender(mess.getRecevier());
					response.setRecevier(mess.getSender());
					StringBuilder sb = new StringBuilder();
					for (Message m : history) {
						sb.append(m.getSender()).append("|").append(m.getContent()).append("|").append(m.getSendTime()).append("\n");
					}
					response.setContent(sb.toString());
					oos.writeObject(response);
					oos.flush();
				}
				if(mess.getMessageType().equals(MessageType.CHANGE_PASSWORD)) {
					int userID = Integer.parseInt(mess.getSender());
					String[] parts = mess.getContent().split("\\|", 2);
					String oldPwd = parts[0];
					String newPwd = parts[1];
					boolean success = DBUtil.changePassword(userID, oldPwd, newPwd);
					Message response = new Message();
					response.setMessageType(success ? MessageType.CHANGE_PASSWORD_SUCCESS : MessageType.CHANGE_PASSWORD_FAILURE);
					response.setSender("Server");
					oos.writeObject(response);
					oos.flush();
				}
				if(mess.getMessageType().equals(MessageType.SEARCH_USER)) {
					String username = mess.getContent();
					User found = DBUtil.searchUserByName(username);
					Message response = new Message();
					if (found != null) {
						response.setMessageType(MessageType.SEARCH_USER_RESULT);
						response.setContent(found.getUserName() + "#" + found.getUserID());
					} else {
						response.setMessageType(MessageType.SEARCH_USER_RESULT);
						response.setContent("NOT_FOUND");
					}
					response.setSender("Server");
					oos.writeObject(response);
					oos.flush();
				}
				if(mess.getMessageType().equals(MessageType.CREATE_GROUP)) {
					String groupName = mess.getContent();
					int creatorID = Integer.parseInt(mess.getSender());
					int groupID = DBUtil.createGroup(groupName, creatorID);
					if (groupID > 0) {
						DBUtil.joinGroup(groupID, creatorID);
						Message response = new Message();
						response.setMessageType(MessageType.CREATE_GROUP_SUCCESS);
						response.setContent(String.valueOf(groupID));
						response.setSender("Server");
						oos.writeObject(response);
						oos.flush();
						YYChatLogger.info("创建群成功: " + groupName + " (ID:" + groupID + ")");
					}
				}
				if(mess.getMessageType().equals(MessageType.JOIN_GROUP)) {
					int groupID = Integer.parseInt(mess.getContent());
					int userID = Integer.parseInt(mess.getSender());
					boolean success = DBUtil.joinGroup(groupID, userID);
					Message response = new Message();
					response.setMessageType(success ? MessageType.JOIN_GROUP_SUCCESS : MessageType.JOIN_GROUP_SUCCESS);
					response.setContent(String.valueOf(groupID));
					response.setSender("Server");
					oos.writeObject(response);
					oos.flush();
				}
				if(mess.getMessageType().equals(MessageType.GROUP_CHAT_MESSAGE)) {
					int groupID = Integer.parseInt(mess.getRecevier());
					int senderID = Integer.parseInt(mess.getSender());
					DBUtil.saveGroupMessage(groupID, senderID, mess.getContent());
					List<Integer> members = DBUtil.getGroupMembers(groupID);
					for (int memberID : members) {
						if (memberID != senderID) {
							ObjectOutputStream targetOos = userStreams.get(memberID);
							if (targetOos != null) {
								try {
									targetOos.writeObject(mess);
									targetOos.flush();
								} catch (IOException e) {
									YYChatLogger.error("转发群消息失败: " + memberID, e);
								}
							}
						}
					}
					YYChatLogger.info("群消息: 群" + groupID + " 用户" + senderID + ": " + mess.getContent());
				}
				if(mess.getMessageType().equals(MessageType.INVITE_TO_GROUP)) {
					String[] parts = mess.getContent().split(",");
					int groupID = Integer.parseInt(parts[0]);
					int inviteeID = Integer.parseInt(parts[1]);
					boolean success = DBUtil.joinGroup(groupID, inviteeID);
					Message response = new Message();
					response.setMessageType(MessageType.INVITE_TO_GROUP_SUCCESS);
					response.setContent(String.valueOf(groupID));
					response.setSender("Server");
					oos.writeObject(response);
					oos.flush();
				}
				if(mess.getMessageType().equals(MessageType.GET_UNREAD_COUNT)) {
					int userID = Integer.parseInt(mess.getSender());
					int count = DBUtil.getUnreadCount(userID);
					Message response = new Message();
					response.setMessageType(MessageType.UNREAD_COUNT_RESPONSE);
					response.setContent(String.valueOf(count));
					response.setSender("Server");
					oos.writeObject(response);
					oos.flush();
				}
				if(mess.getMessageType().equals(MessageType.SET_STATUS)) {
					String status = mess.getContent(); // "online", "busy", "away"
					YYChatLogger.info("用户" + mess.getSender() + " 状态变更: " + status);
				}
				if(mess.getMessageType().equals(MessageType.REQUEST_ONLINE_FRIEND)) {
					YYChatLogger.debug("查询在线好友");
					Set<User> onlineFriendSet = YychatServer.hmSocket.keySet();
					Iterator<User> it = onlineFriendSet.iterator();
					String onlineFriend = " ";
					while(it.hasNext()){
						onlineFriend = " " + it.next().getUserName() + onlineFriend;
					}
					mess.setRecevier(mess.getSender());
					mess.setSender("Server");
					mess.setMessageType(MessageType.RESPONSE_ONLINE_FRIEND);
					mess.setContent(onlineFriend);
					oos.writeObject(mess);
					oos.flush();
				}
				if(mess.getMessageType().equals(MessageType.NEW_ONLINE_TO_ALL_FRIEND)) {
					YYChatLogger.info("广播上线通知: " + mess.getSender());
					mess.setMessageType(MessageType.NEW_ONLINE_FRIEND);
					Set<User> onlineFriendSet = YychatServer.hmSocket.keySet();
					Iterator<User> it = onlineFriendSet.iterator();
					while(it.hasNext()) {
						User recevier = it.next();
						mess.setRecevier(recevier.getUserName());
						ObjectOutputStream targetOos = userStreams.get(recevier.getUserID());
						if (targetOos != null) {
							targetOos.writeObject(mess);
							targetOos.flush();
						}
					}
				}
			}catch(ClassNotFoundException|IOException e) {
				YYChatLogger.error("消息处理异常", e);
			}
		}
	}

	private Message createFriendListResponse(int userID, String allFriend) {
		Message msg = new Message();
		msg.setMessageType(MessageType.ADD_NEW_FRIEND_SUCCESS);
		msg.setSender(String.valueOf(userID));
		msg.setContent(allFriend);
		return msg;
	}

	public void sendMessage(int userID, Message mess) {
		ObjectOutputStream targetOos = userStreams.get(userID);
		if (targetOos == null) {
			YYChatLogger.warn(userID + " 不在线，消息未送达 (sendMessage)");
			return;
		}
		try {
			targetOos.writeObject(mess);
			targetOos.flush();
		} catch(IOException e) {
			YYChatLogger.error("发送消息失败 userID=" + userID, e);
		}
	}
}
