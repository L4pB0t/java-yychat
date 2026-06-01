package com.yychat.infra;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.yychat.model.*;
import com.yychat.util.YYChatLogger;

public class MessageRouter {
    private static MessageRouter instance;
    private Map<String, MessageHandler> handlers = new ConcurrentHashMap<>();

    public interface MessageHandler {
        void handle(Message mess);
    }

    private MessageRouter() {}

    public static MessageRouter getInstance() {
        if (instance == null) instance = new MessageRouter();
        return instance;
    }

    public void register(String messageType, MessageHandler handler) {
        handlers.put(messageType, handler);
    }

    public void route(Message mess) {
        String type = mess.getMessageType();
        MessageHandler handler = handlers.get(type);
        if (handler != null) {
            handler.handle(mess);
        } else {
            YYChatLogger.debug("未处理的消息类型: " + type);
        }
    }
}
