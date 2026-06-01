package com.yychat.control;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.yychat.model.*;
import com.yychat.util.YYChatLogger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class DBUtil {
	private static HikariDataSource dataSource;

	static {
		HikariConfig config = new HikariConfig();
		config.setJdbcUrl("jdbc:mysql://127.0.0.1:3306/yychat2022s?useUnicode=true&characterEncoding=utf-8&useSSL=false");
		config.setUsername("root");
		config.setPassword("123456");
		config.setDriverClassName("com.mysql.jdbc.Driver");
		config.setMaximumPoolSize(10);
		config.setConnectionTimeout(30000);
		config.setIdleTimeout(600000);
		config.setMaxLifetime(1800000);
		config.setConnectionTestQuery("SELECT 1");
		dataSource = new HikariDataSource(config);
	}

	public static void deleteFriendRequest(int userID, int requestID) {
		String str = "DELETE FROM request WHERE userid = ? AND requestid = ?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(str)) {
			psmt.setInt(1, userID);
			psmt.setInt(2, requestID);
			int rowsUpdated = psmt.executeUpdate();
			if (rowsUpdated > 0) {
				YYChatLogger.info("删除好友请求成功");
			} else {
				YYChatLogger.warn("删除好友请求失败 - 没有任何行受影响");
			}
		} catch (SQLException e) {
			YYChatLogger.error("数据库操作异常", e);
		}
	}

	public static String seekFriendRequest(int userID) {
		String allFriendRequest = "";
		String str = "select * from request where userid=?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(str)) {
			psmt.setInt(1, userID);
			try (ResultSet rs = psmt.executeQuery()) {
				while (rs.next())
					allFriendRequest = allFriendRequest + " " + searchUser(rs.getInt("requestid")) + "#" + rs.getInt("requestid");
			}
			YYChatLogger.debug(userID + " 全部好友请求" + allFriendRequest);
		} catch (SQLException e) {
			YYChatLogger.error("数据库操作异常", e);
		}
		return allFriendRequest;
	}

	public static void saveFriendRequest(int userid, int requestid) {
		String str = "insert into request(userid,requestid) value(?,?)";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(str)) {
			psmt.setInt(1, userid);
			psmt.setInt(2, requestid);
			int rowsUpdated = psmt.executeUpdate();
			if (rowsUpdated > 0) {
				YYChatLogger.info("存储好友请求成功");
			} else {
				YYChatLogger.warn("存储好友请求失败 - 没有任何行受影响");
			}
		} catch (SQLException e) {
			YYChatLogger.error("数据库操作异常", e);
		}
	}

	public static void userUpdateInfo(User user) {
		if (seekUser(user)) {
			String userUpdateInfo_str =
				"UPDATE user \r\n"
				+ "SET username = ?, password = ?, email = ?, telnumber = ? \r\n"
				+ "WHERE id = ?";
			try (Connection conn = dataSource.getConnection();
			     PreparedStatement psmt = conn.prepareStatement(userUpdateInfo_str)) {
				YYChatLogger.info("正在准备更新用户信息 - " + user.getUserName());

				psmt.setString(1, user.getUserName());
				psmt.setString(2, user.getPassword());
				psmt.setString(3, user.getEmail());
				psmt.setString(4, user.getTelNubmer());
				psmt.setInt(5, user.getUserID());
				int rowsUpdated = psmt.executeUpdate();

				if (rowsUpdated > 0) {
					YYChatLogger.info("用户信息更新成功 - " + user.getUserName());
				} else {
					YYChatLogger.warn("用户信息更新失败 - " + user.getUserName() + "。没有任何行受影响");
				}
			} catch (SQLException e) {
				YYChatLogger.error("数据库操作异常", e);
			}
		} else {
			YYChatLogger.warn("用户不存在 - " + user.getUserName());
		}
	}

	public static void saveMessage(Message mess) {
		String message_insertInto_str = "insert into message(sender,receiver,content,sendtime) values(?,?,?,?)";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(message_insertInto_str)) {
			psmt.setString(1, mess.getSender());
			psmt.setString(2, mess.getRecevier());
			psmt.setString(3, mess.getContent());
			Date sendTime = mess.getSendTime();
			psmt.setTimestamp(4, new java.sql.Timestamp(sendTime.getTime()));
			psmt.execute();
		} catch (SQLException e) {
			YYChatLogger.error("数据库操作异常", e);
		}
	}

	public static int insertIntoFriend(int senderID, int newFriendID, int friendType) {
		int count = 0;
		String userrelation_insertInto_str = "insert into userrelation(masteruserid,slaveuserid,relation) values(?,?,?)";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(userrelation_insertInto_str)) {
			psmt.setInt(1, senderID);
			psmt.setInt(2, newFriendID);
			psmt.setInt(3, friendType);
			count = psmt.executeUpdate();
		} catch (SQLException e) {
			YYChatLogger.error("数据库操作异常", e);
		}
		return count;
	}

	public static boolean seekFriend(int senderID, int newFriendID, int friendType) {
		boolean seekSuccess = false;
		String userrelation_query_str = "select * from userrelation where masteruserid=? and slaveuserid=? and relation=?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(userrelation_query_str)) {
			psmt.setInt(1, senderID);
			psmt.setInt(2, newFriendID);
			psmt.setInt(3, friendType);
			try (ResultSet rs = psmt.executeQuery()) {
				seekSuccess = rs.next();
			}
		} catch (SQLException e) {
			YYChatLogger.error("数据库操作异常", e);
		}
		return seekSuccess;
	}

	public static String seekAllFriend(int userID, int FriendType) {
		String allFriend = "";
		String userrelation_query_str = "select slaveuserID from userrelation where masteruserID=? and relation=?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(userrelation_query_str)) {
			psmt.setInt(1, userID);
			psmt.setInt(2, FriendType);
			try (ResultSet rs = psmt.executeQuery()) {
				while (rs.next())
					allFriend = allFriend + " " + searchUser(rs.getInt(1)) + "#" + rs.getInt(1);
			}
			YYChatLogger.debug(userID + " 全部好友" + allFriend);
		} catch (SQLException e) {
			YYChatLogger.error("数据库操作异常", e);
		}
		return allFriend;
	}

	public static int insertIntoUser(User user) {
		int count = 0;
		String user_insert_into_str = "insert into user(username,password) values(?,?)";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(user_insert_into_str)) {
			psmt.setString(1, user.getUserName());
			psmt.setString(2, user.getPassword());
			count = psmt.executeUpdate();
		} catch (SQLException e) {
			YYChatLogger.error("数据库操作异常", e);
		}
		return count;
	}

	public static boolean loginValidate(User user) {
		boolean loginSuccess = false;
		String user_query_str = "select * from user where id=? and password=?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(user_query_str)) {
			psmt.setInt(1, user.getUserID());
			psmt.setString(2, user.getPassword());
			try (ResultSet rs = psmt.executeQuery()) {
				loginSuccess = rs.next();
			}
		} catch (SQLException e) {
			YYChatLogger.error("数据库操作异常", e);
		}
		return loginSuccess;
	}

	public static boolean seekUser(User user) {
		boolean seekSuccess = false;
		String user_query_str = "select * from user where id=?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(user_query_str)) {
			psmt.setInt(1, user.getUserID());
			try (ResultSet rs = psmt.executeQuery()) {
				seekSuccess = rs.next();
			}
		} catch (SQLException e) {
			YYChatLogger.error("数据库操作异常", e);
		}
		if (seekSuccess) {
			YYChatLogger.debug("查找用户 - 用户" + user.getUserID() + "成功！");
		} else {
			YYChatLogger.debug("查找用户出现问题！");
		}
		return seekSuccess;
	}

	public static User setUserInfo(int userID) {
		User user = new User();
		user.setUserID(userID);
		user.setUserType(UserType.USER_LOGIN_VALIDATE);
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement("SELECT * FROM user WHERE id = ?")) {
			psmt.setInt(1, userID);
			try (ResultSet rs = psmt.executeQuery()) {
				if (rs.next()) {
					user.setUserName(rs.getString("username"));
					user.setPassword(rs.getString("password"));
					user.setEmail(rs.getString("email"));
					user.setTelNumber(rs.getString("telnumber"));
					YYChatLogger.debug(user.toString());
				}
			}
		} catch (SQLException e) {
			YYChatLogger.error("数据库操作异常", e);
		}
		return user;
	}

	public static User setUserInfo(String userName) {
		User user = new User();
		user.setUserName(userName);
		user.setUserType(UserType.USER_LOGIN_VALIDATE);
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement("SELECT * FROM user WHERE username = ?")) {
			psmt.setString(1, userName);
			try (ResultSet rs = psmt.executeQuery()) {
				if (rs.next()) {
					user.setUserID(rs.getInt("id"));
					user.setPassword(rs.getString("password"));
					user.setEmail(rs.getString("email"));
					user.setTelNumber(rs.getString("telnumber"));
					YYChatLogger.debug(user.toString());
				}
			}
		} catch (SQLException e) {
			YYChatLogger.error("数据库操作异常", e);
		}
		return user;
	}

	public static List<Message> getUndeliveredMessages(int receiverID) {
		List<Message> messages = new ArrayList<>();
		String sql = "SELECT * FROM message WHERE receiver=? ORDER BY sendtime ASC";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(sql)) {
			psmt.setString(1, String.valueOf(receiverID));
			try (ResultSet rs = psmt.executeQuery()) {
				while (rs.next()) {
					Message mess = new Message();
					mess.setSender(rs.getString("sender"));
					mess.setRecevier(rs.getString("receiver"));
					mess.setContent(rs.getString("content"));
					mess.setSendTime(rs.getTimestamp("sendtime"));
					mess.setMessageType(MessageType.COMMON_CHAT_MESSAGE);
					messages.add(mess);
				}
			}
		} catch (SQLException e) {
			YYChatLogger.error("获取离线消息失败", e);
		}
		return messages;
	}

	public static List<Message> loadMessageHistory(int userID1, int userID2, int limit) {
		List<Message> messages = new ArrayList<>();
		String sql = "SELECT * FROM message WHERE (sender=? AND receiver=?) OR (sender=? AND receiver=?) ORDER BY sendtime DESC LIMIT ?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(sql)) {
			psmt.setInt(1, userID1);
			psmt.setString(2, String.valueOf(userID2));
			psmt.setString(3, String.valueOf(userID2));
			psmt.setString(4, String.valueOf(userID1));
			psmt.setInt(5, limit);
			try (ResultSet rs = psmt.executeQuery()) {
				while (rs.next()) {
					Message mess = new Message();
					mess.setSender(rs.getString("sender"));
					mess.setRecevier(rs.getString("receiver"));
					mess.setContent(rs.getString("content"));
					mess.setSendTime(rs.getTimestamp("sendtime"));
					mess.setMessageType(MessageType.COMMON_CHAT_MESSAGE);
					messages.add(mess);
				}
			}
		} catch (SQLException e) {
			YYChatLogger.error("加载消息历史失败", e);
		}
		Collections.reverse(messages);
		return messages;
	}

	public static boolean changePassword(int userID, String oldPassword, String newPassword) {
		String sql = "UPDATE user SET password=? WHERE id=? AND password=?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(sql)) {
			psmt.setString(1, newPassword);
			psmt.setInt(2, userID);
			psmt.setString(3, oldPassword);
			int rows = psmt.executeUpdate();
			return rows > 0;
		} catch (SQLException e) {
			YYChatLogger.error("修改密码失败", e);
			return false;
		}
	}

	public static User searchUserByName(String username) {
		String sql = "SELECT * FROM user WHERE username=?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(sql)) {
			psmt.setString(1, username);
			try (ResultSet rs = psmt.executeQuery()) {
				if (rs.next()) {
					User user = new User();
					user.setUserID(rs.getInt("id"));
					user.setUserName(rs.getString("username"));
					return user;
				}
			}
		} catch (SQLException e) {
			YYChatLogger.error("搜索用户失败", e);
		}
		return null;
	}

	public static int getUnreadCount(int receiverID) {
		String sql = "SELECT COUNT(*) FROM message WHERE receiver=?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(sql)) {
			psmt.setString(1, String.valueOf(receiverID));
			try (ResultSet rs = psmt.executeQuery()) {
				if (rs.next()) return rs.getInt(1);
			}
		} catch (SQLException e) {
			YYChatLogger.error("获取未读消息数失败", e);
		}
		return 0;
	}

	public static void markMessagesRead(int senderID, int receiverID) {
		String sql = "DELETE FROM message WHERE sender=? AND receiver=?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(sql)) {
			psmt.setString(1, String.valueOf(senderID));
			psmt.setString(2, String.valueOf(receiverID));
			psmt.executeUpdate();
		} catch (SQLException e) {
			YYChatLogger.error("标记已读失败", e);
		}
	}

	public static boolean blockUser(int blockerID, int blockedID) {
		String sql = "INSERT INTO userblock(blockerid, blockedid) VALUES(?,?)";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(sql)) {
			psmt.setInt(1, blockerID);
			psmt.setInt(2, blockedID);
			return psmt.executeUpdate() > 0;
		} catch (SQLException e) {
			YYChatLogger.error("屏蔽用户失败", e);
			return false;
		}
	}

	public static boolean unblockUser(int blockerID, int blockedID) {
		String sql = "DELETE FROM userblock WHERE blockerid=? AND blockedid=?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(sql)) {
			psmt.setInt(1, blockerID);
			psmt.setInt(2, blockedID);
			return psmt.executeUpdate() > 0;
		} catch (SQLException e) {
			YYChatLogger.error("取消屏蔽失败", e);
			return false;
		}
	}

	public static boolean isBlocked(int blockerID, int blockedID) {
		String sql = "SELECT 1 FROM userblock WHERE blockerid=? AND blockedid=?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(sql)) {
			psmt.setInt(1, blockerID);
			psmt.setInt(2, blockedID);
			try (ResultSet rs = psmt.executeQuery()) {
				return rs.next();
			}
		} catch (SQLException e) {
			YYChatLogger.error("检查屏蔽状态失败", e);
			return false;
		}
	}

	public static boolean deleteFriend(int userID1, int userID2) {
		String sql = "DELETE FROM userrelation WHERE (masteruserid=? AND slaveuserid=? AND relation=1) OR (masteruserid=? AND slaveuserid=? AND relation=1)";
		try (Connection conn = dataSource.getConnection();
			 PreparedStatement psmt = conn.prepareStatement(sql)) {
			psmt.setInt(1, userID1);
			psmt.setInt(2, userID2);
			psmt.setInt(3, userID2);
			psmt.setInt(4, userID1);
			return psmt.executeUpdate() > 0;
		} catch (SQLException e) {
			YYChatLogger.error("删除好友失败", e);
			return false;
		}
	}

	public static String searchUser(int userID) {
		String userName = "";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement("SELECT username FROM user WHERE id = ?")) {
			psmt.setInt(1, userID);
			try (ResultSet rs = psmt.executeQuery()) {
				if (rs.next()) {
					userName = rs.getString("username");
					YYChatLogger.debug("Found username: " + userName + " for userID: " + userID);
				}
			}
		} catch (SQLException e) {
			YYChatLogger.error("数据库操作异常", e);
		}
		return userName;
	}

	public static int createGroup(String groupName, int creatorID) {
		String sql = "INSERT INTO usergroup(groupname, creatorid) VALUES(?,?)";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			psmt.setString(1, groupName);
			psmt.setInt(2, creatorID);
			psmt.executeUpdate();
			try (ResultSet rs = psmt.getGeneratedKeys()) {
				if (rs.next()) return rs.getInt(1);
			}
		} catch (SQLException e) {
			YYChatLogger.error("创建群失败", e);
		}
		return -1;
	}

	public static boolean joinGroup(int groupID, int userID) {
		String sql = "INSERT INTO groupmember(groupid, userid) VALUES(?,?)";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(sql)) {
			psmt.setInt(1, groupID);
			psmt.setInt(2, userID);
			return psmt.executeUpdate() > 0;
		} catch (SQLException e) {
			YYChatLogger.error("加入群失败", e);
			return false;
		}
	}

	public static List<Integer> getGroupMembers(int groupID) {
		List<Integer> members = new ArrayList<>();
		String sql = "SELECT userid FROM groupmember WHERE groupid=?";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(sql)) {
			psmt.setInt(1, groupID);
			try (ResultSet rs = psmt.executeQuery()) {
				while (rs.next()) members.add(rs.getInt("userid"));
			}
		} catch (SQLException e) {
			YYChatLogger.error("获取群成员失败", e);
		}
		return members;
	}

	public static void saveGroupMessage(int groupID, int senderID, String content) {
		String sql = "INSERT INTO groupmessage(groupid, senderid, content, sendtime) VALUES(?,?,?,?)";
		try (Connection conn = dataSource.getConnection();
		     PreparedStatement psmt = conn.prepareStatement(sql)) {
			psmt.setInt(1, groupID);
			psmt.setInt(2, senderID);
			psmt.setString(3, content);
			psmt.setTimestamp(4, new java.sql.Timestamp(System.currentTimeMillis()));
			psmt.execute();
		} catch (SQLException e) {
			YYChatLogger.error("保存群消息失败", e);
		}
	}
}
