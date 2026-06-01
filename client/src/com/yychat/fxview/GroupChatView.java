package com.yychat.fxview;

import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import com.yychat.model.*;
import com.yychat.service.ChatService;
import com.yychat.util.YYChatLogger;

public class GroupChatView {
    public static java.util.Map<String, GroupChatView> openViews = new java.util.HashMap<>();

    private int groupID;
    private String groupName;
    private TextArea chatArea;
    private TextField inputField;
    private SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");

    public GroupChatView(int groupID, String groupName) {
        this.groupID = groupID;
        this.groupName = groupName;
        openViews.put("group_" + groupID, this);
        YYChatLogger.info("创建群聊窗口 groupID=" + groupID + " groupName=" + groupName);
    }

    public Scene createScene(Stage stage) {
        stage.initStyle(StageStyle.UNDECORATED);

        // Header
        Label titleLabel = new Label(groupName + " (群聊)");
        titleLabel.setFont(Font.font("Noto Sans CJK SC", FontWeight.BOLD, 15));
        titleLabel.setTextFill(Color.web("#1a1a2e"));

        // Member count
        Label memberLabel = new Label("群成员");
        memberLabel.setTextFill(Color.web("#64748b"));
        memberLabel.setFont(Font.font("Noto Sans CJK SC", 12));

        HBox headerContent = new HBox(10, titleLabel, memberLabel);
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
        inputField.setPromptText("发送群消息...");
        inputField.setPrefHeight(42);
        HBox.setHgrow(inputField, Priority.ALWAYS);
        inputField.setStyle("-fx-background-radius: 20; -fx-border-radius: 20; -fx-padding: 8 16;");

        Button sendBtn = new Button("发送");
        sendBtn.getStyleClass().add("btn-primary");
        sendBtn.setPrefSize(80, 42);
        sendBtn.setStyle("-fx-background-radius: 20;");
        sendBtn.setOnAction(e -> sendMessage());

        inputField.setOnAction(e -> sendMessage());

        HBox inputBox = new HBox(10, inputField, sendBtn);
        inputBox.setAlignment(Pos.CENTER);
        inputBox.getStyleClass().add("bottom-bar");
        inputBox.setPadding(new Insets(10, 16, 10, 16));

        // Custom title bar
        CustomTitleBar titleBar = new CustomTitleBar(stage, groupName + " - 群聊");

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
        if (text.isEmpty()) return;

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        String time = sdf.format(new Date());
        // Right-align with spaces for outgoing messages
        String content = text + "  [" + time + "]  ";
        int pad = Math.max(0, 50 - content.length());
        String padded = " ".repeat(pad) + content;
        chatArea.appendText(padded + "\n");
        inputField.clear();

        ChatService.getInstance().sendGroupMessage(groupID, text);
    }

    public void appendMessage(Message mess) {
        String time = sdf.format(mess.getSendTime());
        String line = "  " + mess.getSender() + ": " + mess.getContent() + "  [" + time + "]\n";
        chatArea.appendText(line);

        // Smooth scroll to bottom
        javafx.animation.Timeline scrollAnimation = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(javafx.util.Duration.millis(100), e -> {
                chatArea.setScrollTop(Double.MAX_VALUE);
            })
        );
        scrollAnimation.play();
    }

    public int getGroupID() { return groupID; }
    public String getGroupName() { return groupName; }
}
