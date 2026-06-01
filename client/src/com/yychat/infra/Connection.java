package com.yychat.infra;

import java.io.*;
import java.net.Socket;
import com.yychat.model.*;
import com.yychat.util.YYChatLogger;

public class Connection {
    private static Connection instance;
    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;
    private boolean connected = false;
    private MessageListener listener;

    public interface MessageListener {
        void onMessage(Message mess);
        void onDisconnect();
        void onError(Exception e);
    }

    private Connection() {}

    public static Connection getInstance() {
        if (instance == null) instance = new Connection();
        return instance;
    }

    public boolean connect(String host, int port) {
        try {
            socket = new Socket(host, port);
            oos = new ObjectOutputStream(socket.getOutputStream());
            oos.flush();
            ois = new ObjectInputStream(socket.getInputStream());
            connected = true;
            YYChatLogger.info("连接服务器 " + host + ":" + port);
            return true;
        } catch (IOException e) {
            YYChatLogger.error("连接服务器失败", e);
            return false;
        }
    }

    public void setMessageListener(MessageListener listener) {
        this.listener = listener;
    }

    public void startListening() {
        Thread receiver = new Thread(() -> {
            while (connected && socket != null && !socket.isClosed()) {
                try {
                    Message mess = (Message) ois.readObject();
                    if (listener != null) listener.onMessage(mess);
                } catch (IOException e) {
                    if (connected) {
                        if (listener != null) listener.onDisconnect();
                    }
                    break;
                } catch (ClassNotFoundException e) {
                    if (listener != null) listener.onError(e);
                }
            }
        });
        receiver.setDaemon(true);
        receiver.start();
    }

    public void send(Message mess) throws IOException {
        if (oos == null) throw new IOException("未连接");
        oos.writeObject(mess);
        oos.flush();
    }

    public void sendUser(User user) throws IOException {
        if (oos == null) throw new IOException("未连接");
        oos.writeObject(user);
        oos.flush();
    }

    public Message readMessage() throws IOException, ClassNotFoundException {
        if (ois == null) {
            YYChatLogger.error("readMessage失败: ois=null, connected=" + connected);
            throw new IOException("未连接: ois is null");
        }
        return (Message) ois.readObject();
    }

    public User readUser() throws IOException, ClassNotFoundException {
        if (ois == null) throw new IOException("未连接");
        return (User) ois.readObject();
    }

    public void disconnect() {
        connected = false;
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            YYChatLogger.error("断开连接异常", e);
        }
        YYChatLogger.info("已断开连接");
    }

    public boolean isConnected() { return connected && socket != null && !socket.isClosed(); }
    public Socket getSocket() { return socket; }

    /**
     * Adopt an already-connected socket (from login handshake).
     * The OOS/OIS are reused for ongoing communication.
     */
    public void adoptSocket(Socket socket, ObjectOutputStream oos, ObjectInputStream ois) {
        this.socket = socket;
        this.oos = oos;
        this.ois = ois;
        this.connected = true;
        YYChatLogger.info("接管连接: socket=" + socket + ", oos=" + (oos != null) + ", ois=" + (ois != null) + ", connected=" + connected);
    }
}
