package com.yychat.fxview;

import javafx.animation.FadeTransition;
import javafx.util.Duration;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import com.yychat.control.YychatClientConnection;
import com.yychat.infra.Connection;
import com.yychat.model.*;
import com.yychat.util.YYChatLogger;

public class ChatView {
    // Static registry for message routing by ClientRecevierThread
    public static Map<String, ChatView> openViews = new HashMap<>();

    private String sender;
    private String recevier;
    private String title;
    private TextArea chatArea;
    private TextField inputField;
    private SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");

    public ChatView(String sender, String recevier, String title) {
        this.sender = sender;
        this.recevier = recevier;
        this.title = title;
        openViews.put(sender + "to" + recevier, this);
        YYChatLogger.info("创建聊天窗口 sender=" + sender + " recevier=" + recevier);
    }

    public Scene createScene(Stage stage) {
        stage.initStyle(StageStyle.UNDECORATED);

        // Header
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Noto Sans CJK SC", FontWeight.BOLD, 15));
        titleLabel.setTextFill(Color.web("#1a1a2e"));

        // Online indicator
        Circle onlineDot = new Circle(4, Color.web("#22c55e"));

        HBox headerContent = new HBox(8, onlineDot, titleLabel);
        headerContent.setAlignment(Pos.CENTER_LEFT);

        StackPane header = new StackPane(headerContent);
        header.getStyleClass().add("header");
        StackPane.setAlignment(headerContent, Pos.CENTER_LEFT);

        // Chat area
        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);
        chatArea.setFont(Font.font("Noto Sans CJK SC", 14));
        chatArea.setStyle("-fx-control-inner-background: #f0f2f5; -fx-border-color: transparent; -fx-background-radius: 0;");
        chatArea.setPadding(new Insets(12, 16, 12, 16));

        // Input area
        inputField = new TextField();
        inputField.setPromptText("输入消息...");
        inputField.setPrefHeight(42);
        HBox.setHgrow(inputField, Priority.ALWAYS);
        inputField.setStyle("-fx-background-radius: 20; -fx-border-radius: 20; -fx-padding: 8 16;");

        Button sendBtn = new Button("发送");
        sendBtn.getStyleClass().add("btn-primary");
        sendBtn.setPrefSize(80, 42);
        sendBtn.setStyle("-fx-background-radius: 20;");
        sendBtn.setOnAction(e -> sendMessage());

        // Enter to send
        inputField.setOnAction(e -> sendMessage());

        HBox inputBox = new HBox(10, inputField, sendBtn);
        inputBox.setAlignment(Pos.CENTER);
        inputBox.getStyleClass().add("bottom-bar");
        inputBox.setPadding(new Insets(10, 16, 10, 16));

        // Custom title bar
        CustomTitleBar titleBar = new CustomTitleBar(stage, title);

        // Layout
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc;");
        VBox topBox = new VBox(titleBar, header);
        root.setTop(topBox);
        root.setCenter(chatArea);
        root.setBottom(inputBox);

        return new Scene(root, 480, 600);
    }

    private void sendMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) {
            return;
        }

        Message mess = new Message();
        mess.setUser(null);
        mess.setSender(sender);
        mess.setRecevier(recevier);
        mess.setContent(text);
        mess.setSendTime();
        mess.setMessageType(MessageType.COMMON_CHAT_MESSAGE);

        // Show locally
        appendOutgoing(mess);
        inputField.clear();

        // Send to server
        try {
            Connection.getInstance().send(mess);
            YYChatLogger.info("发送消息 " + sender + " → " + recevier + ": " + text);
        } catch (IOException e) {
            YYChatLogger.error("发送消息失败", e);
            appendSystem("发送失败: " + e.getMessage());
        }
    }

    public void appendMessage(Message mess) {
        String time = sdf.format(mess.getSendTime());
        String line = "  " + mess.getContent() + "  [" + time + "]\n";
        chatArea.appendText(line);

        // Smooth scroll to bottom
        javafx.animation.Timeline scrollAnimation = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(Duration.millis(100), e -> {
                chatArea.setScrollTop(Double.MAX_VALUE);
            })
        );
        scrollAnimation.play();
    }

    private void appendOutgoing(Message mess) {
        String time = sdf.format(mess.getSendTime());
        // Right-align with spaces
        String content = mess.getContent() + "  [" + time + "]  ";
        int pad = Math.max(0, 50 - content.length());
        String padded = " ".repeat(pad) + content;
        chatArea.appendText(padded + "\n");
    }

    private void appendSystem(String text) {
        String centered = String.format("%" + (30 + text.length() / 2) + "s", "--- " + text + " ---");
        chatArea.appendText(centered + "\n\n");
    }
}
