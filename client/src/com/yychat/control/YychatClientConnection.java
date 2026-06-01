package com.yychat.control;
import java.io.*;
import java.net.Socket;
import com.yychat.model.*;
import com.yychat.view.*;
import com.yychat.util.YYChatLogger;
public class YychatClientConnection {
	public static Socket s;
	public static ObjectOutputStream oos;
	public YychatClientConnection () {
		try {
			s=new Socket ("127.0.0.1",3456);
			YYChatLogger.info("连接服务器 127.0.0.1:3456");
			}
		catch (IOException e){
			YYChatLogger.error("连接服务器失败", e);
		}
		}
	public Message loginValidate1 (User user) {
		Message mess=null;
		try {
			YYChatLogger.debug("发送登录请求 userID=" + user.getUserID());
			OutputStream os=s.getOutputStream();
			oos=new ObjectOutputStream(os);
			oos.writeObject(user);

			ObjectInputStream ois=new ObjectInputStream(s.getInputStream());
			mess=(Message)ois.readObject();
			if(mess.getMessageType().equals(MessageType.LOGIN_VALIDATE_SUCCESS)) {
				YYChatLogger.info("登录成功 userID=" + user.getUserID());
				ClientLogin.user=(User)ois.readObject();
				// NOTE: ClientRecevierThread is now started by FriendListView via Connection singleton
			}else{
				YYChatLogger.warn("登录失败 userID=" + user.getUserID());
				s.close();
			}
		}catch(IOException e) {
			YYChatLogger.error("登录异常", e);
		}catch(ClassNotFoundException e) {
			YYChatLogger.error("登录异常", e);
		}
		return mess;
	}
		public	static boolean registerUser(User user) {
			boolean registerSuccess=false;
			try {
				YYChatLogger.debug("发送注册请求 userName=" + user.getUserName());
				OutputStream os=s.getOutputStream();
				ObjectOutputStream oos=new ObjectOutputStream(os);
				oos.writeObject(user);

				ObjectInputStream ois=new ObjectInputStream(s.getInputStream());
				Message mess=(Message)ois.readObject();

				if(mess.getMessageType().equals(MessageType.USER_REGISTER_SUCCESS)) {
					YYChatLogger.info("注册成功 userName=" + user.getUserName());
					registerSuccess=true;
				}else{
					YYChatLogger.warn("注册失败 userName=" + user.getUserName());
				}
				s.close();

			}catch(IOException e) {
				YYChatLogger.error("注册异常", e);
			}catch(ClassNotFoundException e) {
				YYChatLogger.error("注册异常", e);
			}
			return registerSuccess;
		}
	}