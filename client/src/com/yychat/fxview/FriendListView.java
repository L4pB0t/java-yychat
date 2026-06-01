package com.yychat.fxview;

import javafx.animation.ScaleTransition;
import javafx.util.Duration;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import java.io.*;
import java.util.*;
import com.yychat.control.*;
import com.yychat.infra.Connection;
import com.yychat.infra.MessageRouter;
import com.yychat.infra.MessageSender;
import com.yychat.model.*;
import com.yychat.service.AuthService;
import com.yychat.service.ChatService;
import com.yychat.service.FriendService;
import com.yychat.util.GUILogger;
import com.yychat.util.YYChatLogger;

public class FriendListView {
    private User user;
    private String allFriend;
    private VBox friendListBox;
    private VBox groupBox;
    private Label titleLabel;
    private Map<String, Stage> openChatWindows = new HashMap<>();
    private Map<String, Label> badgeLabels = new HashMap<>();
    private Map<String, Circle> statusDots = new HashMap<>();
    private Map<String, Integer> unreadCounts = new HashMap<>();
    private Set<String> onlineFriends = new HashSet<>();
    private boolean showingGroups = false;
    private VBox centerContent;
    private VBox addFriendBtnBox;
    private Label requestBadge;

    // Static registry for message routing
    public static Map<Integer, FriendListView> instances = new HashMap<>();

    public FriendListView(User user, String allFriend) {
        this.user = user;
        this.allFriend = allFriend;
        instances.put(user.getUserID(), this);
        YYChatLogger.info("创建好友列表 userID=" + user.getUserID());
    }

    public Scene createScene(Stage stage) {
        stage.initStyle(StageStyle.UNDECORATED);

        // Header with accent line and drag-to-move
        titleLabel = new Label(user.getUserName() + " 的好友列表");
        titleLabel.setFont(Font.font("Noto Sans CJK SC", FontWeight.BOLD, 15));
        titleLabel.setTextFill(Color.web("#1a1a2e"));

        Label statusLabel = new Label("在线");
        statusLabel.getStyleClass().add("status-online");

        // Status selector - uses Connection singleton
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("在线", "忙碌", "离开");
        statusCombo.setValue("在线");
        statusCombo.setPrefWidth(80);
        statusCombo.setStyle("-fx-font-size: 12px;");
        statusCombo.setOnAction(e -> {
            String status = statusCombo.getValue();
            try {
                String serverStatus = status.equals("在线") ? "online" : status.equals("忙碌") ? "busy" : "away";
                MessageSender.sendStatus(serverStatus);
                YYChatLogger.info("发送状态变更: " + serverStatus);
            } catch (Exception ex) {
                YYChatLogger.error("发送状态失败", ex);
            }
        });

        // Window controls (minimize + close)
        Label minimizeBtn = new Label("—");
        minimizeBtn.setFont(Font.font(14));
        minimizeBtn.setTextFill(Color.web("#6b7280"));
        minimizeBtn.setCursor(javafx.scene.Cursor.HAND);
        minimizeBtn.setPadding(new Insets(4, 8, 4, 8));
        minimizeBtn.setOnMouseClicked(e -> stage.setIconified(true));
        minimizeBtn.setOnMouseEntered(e -> minimizeBtn.setTextFill(Color.web("#1a1a2e")));
        minimizeBtn.setOnMouseExited(e -> minimizeBtn.setTextFill(Color.web("#6b7280")));

        Label closeBtn = new Label("×");
        closeBtn.setFont(Font.font(18));
        closeBtn.setTextFill(Color.web("#6b7280"));
        closeBtn.setCursor(javafx.scene.Cursor.HAND);
        closeBtn.setPadding(new Insets(4, 8, 4, 8));
        closeBtn.setOnMouseClicked(e -> { handleExit(); stage.close(); });
        closeBtn.setOnMouseEntered(e -> closeBtn.setTextFill(Color.web("#ef4444")));
        closeBtn.setOnMouseExited(e -> closeBtn.setTextFill(Color.web("#6b7280")));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox headerContent = new HBox(10, titleLabel, statusLabel, spacer, minimizeBtn, closeBtn);
        headerContent.setAlignment(Pos.CENTER_LEFT);
        headerContent.setPadding(new Insets(8, 12, 8, 16));

        // Drag-to-move on header
        final double[] dragOffset = {0, 0};
        headerContent.setOnMousePressed(e -> {
            dragOffset[0] = e.getScreenX() - stage.getX();
            dragOffset[1] = e.getScreenY() - stage.getY();
        });
        headerContent.setOnMouseDragged(e -> {
            stage.setX(e.getScreenX() - dragOffset[0]);
            stage.setY(e.getScreenY() - dragOffset[1]);
        });

        // Accent line at top
        Rectangle accent = new Rectangle(340, 3);
        accent.setFill(Color.web("#667eea"));

        VBox headerBox = new VBox(accent, headerContent);
        headerBox.setStyle("-fx-background-color: white;");

        // Search field with smart user search
        TextField searchField = new TextField();
        searchField.setPromptText("搜索好友...");
        searchField.setPrefHeight(32);
        searchField.getStyleClass().add("text-field");

        Button userSearchBtn = new Button();
        userSearchBtn.getStyleClass().add("btn-text");
        userSearchBtn.setVisible(false);
        userSearchBtn.setManaged(false);
        userSearchBtn.setOnAction(e -> {
            String query = searchField.getText().trim();
            if (!query.isEmpty()) {
                FriendService.getInstance().searchUser(query);
            }
        });

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            String query = newVal.trim();
            if (query.isEmpty()) {
                filterFriends("");
                userSearchBtn.setVisible(false);
                userSearchBtn.setManaged(false);
            } else {
                int matchCount = filterFriends(query);
                if (matchCount == 0 && !query.isEmpty()) {
                    userSearchBtn.setText("搜索用户: " + query);
                    userSearchBtn.setVisible(true);
                    userSearchBtn.setManaged(true);
                } else {
                    userSearchBtn.setVisible(false);
                    userSearchBtn.setManaged(false);
                }
            }
        });

        VBox searchBarBox = new VBox(4);
        searchBarBox.getChildren().addAll(searchField, userSearchBtn);

        // Add friend button
        Button addFriendBtn = new Button("+ 添加好友");
        addFriendBtn.getStyleClass().add("btn-primary");
        addFriendBtn.setMaxWidth(Double.MAX_VALUE);
        addFriendBtn.setStyle("-fx-background-radius: 0; -fx-padding: 14 16;");
        addFriendBtn.setOnAction(e -> { GUILogger.buttonClick("添加好友"); handleAddFriend(); });
        addFriendBtnBox = new VBox(addFriendBtn);

        // Friend list
        friendListBox = new VBox(0);
        showAllFriend(allFriend);

        ScrollPane scrollPane = new ScrollPane(friendListBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: white; -fx-border-color: transparent;");

        // Center content (switchable between friend list and group list)
        centerContent = new VBox(addFriendBtnBox, searchBarBox, scrollPane);

        // Bottom: 好友请求 + 群聊 + 个人资料
        Button requestBtn = new Button("好友请求");
        requestBtn.getStyleClass().add("btn-text");
        requestBtn.setMaxWidth(Double.MAX_VALUE);
        requestBtn.setStyle("-fx-padding: 14 12; -fx-font-size: 13px;");
        requestBtn.setOnAction(e -> { GUILogger.buttonClick("好友请求"); handleFriendRequest(); });

        requestBadge = new Label("0");
        requestBadge.getStyleClass().add("badge");
        requestBadge.setVisible(false);

        StackPane requestBtnWrapper = new StackPane();
        requestBtnWrapper.getChildren().addAll(requestBtn, requestBadge);
        StackPane.setAlignment(requestBadge, Pos.TOP_RIGHT);
        StackPane.setMargin(requestBadge, new Insets(2, 8, 0, 0));
        HBox.setHgrow(requestBtnWrapper, Priority.ALWAYS);

        Button groupBtn = new Button("群聊");
        groupBtn.getStyleClass().add("btn-text");
        groupBtn.setMaxWidth(Double.MAX_VALUE);
        groupBtn.setStyle("-fx-padding: 14 12; -fx-font-size: 13px;");
        groupBtn.setOnAction(e -> { GUILogger.buttonClick("群聊"); showGroupPanel(); });
        HBox.setHgrow(groupBtn, Priority.ALWAYS);

        Button profileBtn = new Button("个人资料");
        profileBtn.getStyleClass().add("btn-text");
        profileBtn.setMaxWidth(Double.MAX_VALUE);
        profileBtn.setStyle("-fx-padding: 14 12; -fx-font-size: 13px;");
        profileBtn.setOnAction(e -> { GUILogger.buttonClick("个人资料"); handleUserInfo(); });
        HBox.setHgrow(profileBtn, Priority.ALWAYS);

        HBox bottomBar = new HBox(0, requestBtnWrapper, groupBtn, profileBtn);
        bottomBar.setStyle("-fx-border-color: #f0f0f0 transparent transparent transparent;");

        // Main layout (no separate title bar - header has window controls)
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc;");
        root.setTop(headerBox);
        root.setCenter(centerContent);
        root.setBottom(bottomBar);

        Scene scene = new Scene(root, 360, 560);

        // Start message receiver
        startMessageReceiver();

        // Handle window close
        stage.setOnCloseRequest(e -> {
            handleExit();
            instances.remove(user.getUserID());
        });

        return scene;
    }

    private void showAllFriend(String allFriend) {
        friendListBox.getChildren().clear();
        badgeLabels.clear();
        statusDots.clear();

        if (allFriend == null || allFriend.trim().isEmpty()) {
            VBox emptyBox = new VBox(10);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(60, 0, 0, 0));

            Label emptyIcon = new Label("🙏");
            emptyIcon.setFont(Font.font(36));

            Label emptyText = new Label("暂无好友");
            emptyText.setTextFill(Color.web("#9ca3af"));
            emptyText.setFont(Font.font("Noto Sans CJK SC", 14));

            Label emptyHint = new Label("点击上方按钮添加好友");
            emptyHint.setTextFill(Color.web("#d1d5db"));
            emptyHint.setFont(Font.font("Noto Sans CJK SC", 12));

            emptyBox.getChildren().addAll(emptyIcon, emptyText, emptyHint);
            friendListBox.getChildren().add(emptyBox);
            return;
        }

        String[] friends = allFriend.split(" ");
        for (int i = 1; i < friends.length; i++) {
            String friendName = friends[i];
            HBox item = createFriendItem(friendName, i);
            friendListBox.getChildren().add(item);
        }
    }

    private HBox createFriendItem(String friendInfo, int index) {
        // Extract friend ID from "Name#ID" format
        String friendID = "";
        int hashIdx = friendInfo.indexOf("#");
        if (hashIdx != -1) {
            friendID = friendInfo.substring(hashIdx + 1);
        }

        // Avatar with circle clip
        StackPane avatarPane = new StackPane();
        ImageView avatar;
        try {
            String imagePath = "images/" + (index % 6) + ".jpg";
            Image img = new Image(new File(imagePath).toURI().toString(), 36, 36, true, true);
            avatar = new ImageView(img);
            avatar.setClip(new Circle(18, 18, 18));
        } catch (Exception e) {
            avatar = new ImageView();
        }

        // Online status dot (bottom-right of avatar)
        Circle statusDot = new Circle(4);
        statusDot.setFill(Color.web("#22c55e"));
        statusDot.setStroke(Color.WHITE);
        statusDot.setStrokeWidth(1.5);
        statusDot.setVisible(onlineFriends.contains(friendID));
        StackPane.setAlignment(statusDot, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(statusDot, new Insets(0, -2, -2, 0));
        avatarPane.getChildren().addAll(avatar, statusDot);
        if (!friendID.isEmpty()) {
            statusDots.put(friendID, statusDot);
        }

        Label nameLabel = new Label(friendInfo);
        nameLabel.setFont(Font.font("Noto Sans CJK SC", 14));
        nameLabel.setTextFill(Color.web("#1a1a2e"));

        // Unread count badge
        Label badge = new Label("");
        badge.getStyleClass().add("badge");
        badge.setVisible(false);
        badge.setManaged(false);
        if (!friendID.isEmpty()) {
            int count = unreadCounts.getOrDefault(friendID, 0);
            if (count > 0) {
                badge.setText(String.valueOf(count));
                badge.setVisible(true);
                badge.setManaged(true);
            }
            badgeLabels.put(friendID, badge);
        }

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Arrow indicator
        Label arrow = new Label("›");
        arrow.setTextFill(Color.web("#cbd5e1"));
        arrow.setFont(Font.font(18));

        HBox item = new HBox(12, avatarPane, nameLabel, spacer, badge, arrow);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(12, 16, 12, 16));
        item.getStyleClass().add("friend-item");

        // Hover animation
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(100), item);
        scaleIn.setToX(1.02);
        scaleIn.setToY(1.02);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(100), item);
        scaleOut.setToX(1.0);
        scaleOut.setToY(1.0);

        item.setOnMouseEntered(e -> {
            item.setStyle("-fx-background-color: #f0f4ff;");
            scaleIn.play();
        });
        item.setOnMouseExited(e -> {
            item.setStyle("-fx-background-color: white;");
            scaleOut.play();
        });

        item.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) openChatWindow(friendInfo);
        });

        // Context menu for block/unblock
        String finalFriendID = friendID;
        ContextMenu contextMenu = new ContextMenu();
        MenuItem blockItem = new MenuItem("屏蔽用户");
        blockItem.setOnAction(e -> {
            try {
                MessageSender.sendBlockUser(Integer.parseInt(finalFriendID));
                CustomDialog.showInfo("提示", "已屏蔽用户");
            } catch (Exception ex) {
                CustomDialog.showError("错误", "屏蔽失败");
            }
        });

        MenuItem unblockItem = new MenuItem("取消屏蔽");
        unblockItem.setOnAction(e -> {
            try {
                MessageSender.sendUnblockUser(Integer.parseInt(finalFriendID));
                CustomDialog.showInfo("提示", "已取消屏蔽");
            } catch (Exception ex) {
                CustomDialog.showError("错误", "取消屏蔽失败");
            }
        });

        contextMenu.getItems().addAll(blockItem, unblockItem);
        item.setOnContextMenuRequested(e -> {
            contextMenu.show(item, e.getScreenX(), e.getScreenY());
        });

        return item;
    }

    private void openChatWindow(String friendInfo) {
        // Extract friend ID from "Name#ID" format
        String toName = friendInfo;
        int index = friendInfo.indexOf("#");
        if (index != -1) {
            toName = friendInfo.substring(index + 1);
        }

        String chatKey = user.getUserID() + "to" + toName;

        if (openChatWindows.containsKey(chatKey) && openChatWindows.get(chatKey).isShowing()) {
            openChatWindows.get(chatKey).toFront();
            return;
        }

        YYChatLogger.info("打开聊天窗口 with=" + friendInfo);

        ChatView chatView = new ChatView(String.valueOf(user.getUserID()), toName, "与 " + friendInfo + " 聊天");
        Stage chatStage = new Stage();
        chatStage.setTitle("与 " + friendInfo + " 聊天");
        Scene scene = chatView.createScene(chatStage);
        scene.getStylesheets().add(getClass().getResource("/resources/style.css").toExternalForm());
        chatStage.setScene(scene);
        chatStage.show();

        openChatWindows.put(chatKey, chatStage);

        // Load pending messages
        List<Message> pending = ClientRecevierThread.pendingMessages.get(chatKey);
        if (pending != null) {
            for (Message msg : pending) {
                chatView.appendMessage(msg);
            }
            pending.clear();
        }

        // Clear notification in title
        titleLabel.setText(titleLabel.getText().replace("[新消息!] ", ""));
    }

    private void handleAddFriend() {
        GUILogger.dialogShow("INPUT", "添加好友");
        String id = CustomDialog.showInput("添加好友", "请输入好友的用户ID：", "用户ID");
        if (id != null && !id.trim().isEmpty()) {
            if (id.equals(String.valueOf(user.getUserID()))) {
                showAlert("不能添加自己为好友！");
                return;
            }

            try {
                Message mess = new Message();
                mess.setUser(user);
                mess.setSender(String.valueOf(user.getUserID()));
                mess.setRecevier(id);
                mess.setContent(id);
                mess.setMessageType(MessageType.ADD_NEW_FRIEND);

                Connection.getInstance().send(mess);
                YYChatLogger.info("发送添加好友请求 targetID=" + id);
            } catch (IOException e) {
                YYChatLogger.error("发送添加好友请求失败", e);
            }
        }
    }

    private void handleFriendRequest() {
        GUILogger.buttonClick("好友请求");
        try {
            Connection conn = Connection.getInstance();
            YYChatLogger.debug("好友请求: connected=" + conn.isConnected());
            Message mess = new Message();
            mess.setUser(user);
            mess.setSender(String.valueOf(user.getUserID()));
            mess.setRecevier("Server");
            mess.setMessageType(MessageType.FRIEND_REQUEST);
            conn.send(mess);
            YYChatLogger.debug("查询好友请求已发送");
        } catch (Exception e) {
            YYChatLogger.error("查询好友请求失败: " + e.getMessage(), e);
        }
    }

    private void handleUserInfo() {
        UserInfoView userInfoView = new UserInfoView(user);
        Stage infoStage = new Stage();
        infoStage.setTitle("个人信息");
        Scene scene = userInfoView.createScene(infoStage);
        scene.getStylesheets().add(getClass().getResource("/resources/style.css").toExternalForm());
        infoStage.setScene(scene);
        infoStage.show();
    }

    private void handleExit() {
        try {
            Message mess = new Message();
            mess.setUser(user);
            mess.setSender(user.getUserName());
            mess.setRecevier("Server");
            mess.setMessageType(MessageType.UESR_EXIT_SERVER_THREAD_CLOSE);

            Connection.getInstance().send(mess);
            YYChatLogger.info("用户退出: " + user.getUserName());
        } catch (IOException e) {
            YYChatLogger.error("退出异常", e);
        }
    }

    // Called by ClientRecevierThread to update friend list
    public void refreshFriendList(String newAllFriend) {
        this.allFriend = newAllFriend;
        Platform.runLater(() -> showAllFriend(newAllFriend));
    }

    public void showNotification(String sender, String content) {
        Platform.runLater(() -> {
            titleLabel.setText("[新消息!] " + titleLabel.getText().replace("[新消息!] ", ""));
            CustomDialog.showInfo("新消息 from " + sender, content);
        });
    }

    private void startMessageReceiver() {
        // Register handler for user search results
        MessageRouter.getInstance().register(MessageType.SEARCH_USER_RESULT, mess -> {
            Platform.runLater(() -> {
                String result = mess.getContent();
                if ("NOT_FOUND".equals(result)) {
                    CustomDialog.showInfo("搜索结果", "未找到该用户");
                } else {
                    CustomDialog.showInfo("搜索结果", "找到用户: " + result);
                }
            });
        });

        // Register handler for group chat messages
        MessageRouter.getInstance().register(MessageType.GROUP_CHAT_MESSAGE, mess -> {
            Platform.runLater(() -> {
                String groupID = mess.getRecevier();
                String chatKey = "group_" + groupID;

                // Try to find open group chat window
                Stage chatStage = openChatWindows.get(chatKey);
                if (chatStage != null && chatStage.isShowing()) {
                    GroupChatView groupChatView = GroupChatView.openViews.get(chatKey);
                    if (groupChatView != null) {
                        groupChatView.appendMessage(mess);
                        return;
                    }
                }

                // Cache for later
                ChatService.getInstance().cacheMessage(chatKey, mess);
                // Show notification
                showNotification("群消息", mess.getSender() + ": " + mess.getContent());
            });
        });

        // Register handler for group creation success
        MessageRouter.getInstance().register(MessageType.CREATE_GROUP_SUCCESS, mess -> {
            Platform.runLater(() -> {
                String content = mess.getContent();
                // Content format: "groupID groupName"
                String[] parts = content.split(" ", 2);
                int groupID = Integer.parseInt(parts[0]);
                String groupName = parts.length > 1 ? parts[1] : "新群";
                CustomDialog.showInfo("创建成功", "群 \"" + groupName + "\" 创建成功！\n群ID: " + groupID);
                YYChatLogger.info("群创建成功 groupID=" + groupID + " groupName=" + groupName);
            });
        });

        // Register handler for join group success
        MessageRouter.getInstance().register(MessageType.JOIN_GROUP_SUCCESS, mess -> {
            Platform.runLater(() -> {
                CustomDialog.showInfo("加入成功", "成功加入群聊！");
            });
        });

        // Register handler for change password success
        MessageRouter.getInstance().register(MessageType.CHANGE_PASSWORD_SUCCESS, mess -> {
            Platform.runLater(() -> {
                CustomDialog.showInfo("修改密码", "密码修改成功！");
            });
        });

        // Register handler for change password failure
        MessageRouter.getInstance().register(MessageType.CHANGE_PASSWORD_FAILURE, mess -> {
            Platform.runLater(() -> {
                CustomDialog.showError("修改密码", "密码修改失败：" + mess.getContent());
            });
        });

        YYChatLogger.info("消息路由已注册 userID=" + user.getUserID());

        // Start the message receiver thread
        ClientRecevierThread receiver = new ClientRecevierThread(Connection.getInstance());
        receiver.start();
    }

    // Show group panel (switch from friend list to group list)
    private void showGroupPanel() {
        if (showingGroups) return;
        showingGroups = true;

        // Create group panel
        groupBox = new VBox(0);

        // Create group button
        Button createGroupBtn = new Button("+ 创建群");
        createGroupBtn.getStyleClass().add("btn-primary");
        createGroupBtn.setMaxWidth(Double.MAX_VALUE);
        createGroupBtn.setStyle("-fx-background-radius: 0; -fx-padding: 14 16;");
        createGroupBtn.setOnAction(e -> handleCreateGroup());

        // Back button
        Button backBtn = new Button("← 返回好友列表");
        backBtn.getStyleClass().add("btn-text");
        backBtn.setMaxWidth(Double.MAX_VALUE);
        backBtn.setStyle("-fx-padding: 14 16; -fx-font-size: 14px;");
        backBtn.setOnAction(e -> showFriendPanel());

        // Group list placeholder
        VBox emptyBox = new VBox(10);
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setPadding(new Insets(60, 0, 0, 0));

        Label emptyIcon = new Label("👥");
        emptyIcon.setFont(Font.font(36));

        Label emptyText = new Label("暂无群聊");
        emptyText.setTextFill(Color.web("#9ca3af"));
        emptyText.setFont(Font.font("Noto Sans CJK SC", 14));

        Label emptyHint = new Label("点击上方按钮创建群聊");
        emptyHint.setTextFill(Color.web("#d1d5db"));
        emptyHint.setFont(Font.font("Noto Sans CJK SC", 12));

        emptyBox.getChildren().addAll(emptyIcon, emptyText, emptyHint);
        groupBox.getChildren().add(emptyBox);

        ScrollPane groupScrollPane = new ScrollPane(groupBox);
        groupScrollPane.setFitToWidth(true);
        groupScrollPane.setStyle("-fx-background-color: white; -fx-border-color: transparent;");

        // Switch center content
        centerContent.getChildren().clear();
        centerContent.getChildren().addAll(createGroupBtn, groupScrollPane, backBtn);

        titleLabel.setText(user.getUserName() + " 的群聊");
        YYChatLogger.info("切换到群聊面板");
    }

    // Show friend panel (switch back from group list)
    private void showFriendPanel() {
        if (!showingGroups) return;
        showingGroups = false;

        // Rebuild friend panel
        addFriendBtnBox.getChildren().clear();
        Button addFriendBtn = new Button("+ 添加好友");
        addFriendBtn.getStyleClass().add("btn-primary");
        addFriendBtn.setMaxWidth(Double.MAX_VALUE);
        addFriendBtn.setStyle("-fx-background-radius: 0; -fx-padding: 14 16;");
        addFriendBtn.setOnAction(e -> handleAddFriend());
        addFriendBtnBox.getChildren().add(addFriendBtn);

        // Rebuild search field with smart user search
        TextField searchField = new TextField();
        searchField.setPromptText("搜索好友...");
        searchField.setPrefHeight(32);
        searchField.getStyleClass().add("text-field");

        Button userSearchBtn = new Button();
        userSearchBtn.getStyleClass().add("btn-text");
        userSearchBtn.setVisible(false);
        userSearchBtn.setManaged(false);
        userSearchBtn.setOnAction(e -> {
            String query = searchField.getText().trim();
            if (!query.isEmpty()) {
                FriendService.getInstance().searchUser(query);
            }
        });

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            String query = newVal.trim();
            if (query.isEmpty()) {
                filterFriends("");
                userSearchBtn.setVisible(false);
                userSearchBtn.setManaged(false);
            } else {
                int matchCount = filterFriends(query);
                if (matchCount == 0 && !query.isEmpty()) {
                    userSearchBtn.setText("搜索用户: " + query);
                    userSearchBtn.setVisible(true);
                    userSearchBtn.setManaged(true);
                } else {
                    userSearchBtn.setVisible(false);
                    userSearchBtn.setManaged(false);
                }
            }
        });

        VBox searchBarBox = new VBox(4);
        searchBarBox.getChildren().addAll(searchField, userSearchBtn);

        ScrollPane scrollPane = new ScrollPane(friendListBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: white; -fx-border-color: transparent;");

        centerContent.getChildren().clear();
        centerContent.getChildren().addAll(addFriendBtnBox, searchBarBox, scrollPane);

        titleLabel.setText(user.getUserName() + " 的好友列表");
        YYChatLogger.info("切换回好友列表面板");
    }

    // Open group chat window
    private void openGroupChatWindow(int groupID, String groupName) {
        String chatKey = "group_" + groupID;

        if (openChatWindows.containsKey(chatKey) && openChatWindows.get(chatKey).isShowing()) {
            openChatWindows.get(chatKey).toFront();
            return;
        }

        YYChatLogger.info("打开群聊窗口 groupID=" + groupID + " groupName=" + groupName);

        GroupChatView groupChatView = new GroupChatView(groupID, groupName);
        Stage chatStage = new Stage();
        chatStage.setTitle(groupName + " - 群聊");
        Scene scene = groupChatView.createScene(chatStage);
        scene.getStylesheets().add(getClass().getResource("/resources/style.css").toExternalForm());
        chatStage.setScene(scene);
        chatStage.show();

        openChatWindows.put(chatKey, chatStage);

        // Load pending group messages
        List<Message> pending = ChatService.getInstance().getPendingMessages(chatKey);
        if (pending != null) {
            for (Message msg : pending) {
                groupChatView.appendMessage(msg);
            }
        }
    }

    // Handle create group
    private void handleCreateGroup() {
        String groupName = CustomDialog.showInput("创建群", "请输入群名称：", "群名称");
        if (groupName != null && !groupName.trim().isEmpty()) {
            ChatService.getInstance().createGroup(groupName);
            YYChatLogger.info("发送创建群请求: " + groupName);
        }
    }

    // Called by ClientRecevierThread to add a group item to the group list
    public void addGroupToList(int groupID, String groupName) {
        Platform.runLater(() -> {
            if (groupBox != null) {
                // Clear empty placeholder if present
                groupBox.getChildren().clear();

                HBox item = createGroupItem(groupID, groupName);
                groupBox.getChildren().add(item);
            }
        });
    }

    private HBox createGroupItem(int groupID, String groupName) {
        // Avatar with group icon
        StackPane avatarPane = new StackPane();
        Label groupIcon = new Label("👥");
        groupIcon.setFont(Font.font(20));
        groupIcon.setAlignment(Pos.CENTER);
        groupIcon.setPrefSize(36, 36);
        groupIcon.setStyle("-fx-background-color: #e0e7ff; -fx-background-radius: 18;");
        avatarPane.getChildren().add(groupIcon);

        Label nameLabel = new Label(groupName);
        nameLabel.setFont(Font.font("Noto Sans CJK SC", 14));
        nameLabel.setTextFill(Color.web("#1a1a2e"));

        Label idLabel = new Label("#" + groupID);
        idLabel.setTextFill(Color.web("#9ca3af"));
        idLabel.setFont(Font.font("Noto Sans CJK SC", 12));

        VBox nameBox = new VBox(2, nameLabel, idLabel);

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Arrow indicator
        Label arrow = new Label("›");
        arrow.setTextFill(Color.web("#cbd5e1"));
        arrow.setFont(Font.font(18));

        HBox item = new HBox(12, avatarPane, nameBox, spacer, arrow);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(12, 16, 12, 16));
        item.getStyleClass().add("friend-item");

        // Hover animation
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(100), item);
        scaleIn.setToX(1.02);
        scaleIn.setToY(1.02);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(100), item);
        scaleOut.setToX(1.0);
        scaleOut.setToY(1.0);

        item.setOnMouseEntered(e -> {
            item.setStyle("-fx-background-color: #f0f4ff;");
            scaleIn.play();
        });
        item.setOnMouseExited(e -> {
            item.setStyle("-fx-background-color: white;");
            scaleOut.play();
        });

        item.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) openGroupChatWindow(groupID, groupName);
        });

        return item;
    }

    private void showAlert(String message) {
        CustomDialog.showWarning("提示", message);
    }

    // Called by ClientRecevierThread to show friend requests
    public void showAllRequest(String allFriendRequest) {
        Platform.runLater(() -> {
            updateRequestBadge(0);
            if (allFriendRequest == null || allFriendRequest.trim().isEmpty()) {
                CustomDialog.showInfo("好友请求", "暂无好友请求");
                return;
            }
            // Parse requests: format is " Name1#id1 Name2#id2"
            String[] requests = allFriendRequest.trim().split(" ");
            for (String req : requests) {
                if (req.isEmpty()) continue;
                // Each request is "Name#id"
                int sep = req.indexOf("#");
                if (sep == -1) continue;
                String name = req.substring(0, sep);
                String id = req.substring(sep + 1);

                // Show accept/reject dialog for each request
                String result = CustomDialog.showInput("好友请求",
                        name + " 请求添加你为好友\n输入 accept 接受，reject 拒绝：",
                        "accept / reject");
                if (result != null && result.trim().equalsIgnoreCase("accept")) {
                    // Accept
                    try {
                        Message mess = new Message();
                        mess.setUser(user);
                        mess.setSender(String.valueOf(user.getUserID()));
                        mess.setContent(id);
                        mess.setMessageType(MessageType.FRIEND_REQUEST_ACCEPT);
                        Connection.getInstance().send(mess);
                        YYChatLogger.info("接受好友请求: " + name + "#" + id);
                    } catch (Exception e) {
                        YYChatLogger.error("接受好友请求失败", e);
                    }
                } else if (result != null && result.trim().equalsIgnoreCase("reject")) {
                    // Reject
                    try {
                        Message mess = new Message();
                        mess.setUser(user);
                        mess.setSender(String.valueOf(user.getUserID()));
                        mess.setContent(id);
                        mess.setMessageType(MessageType.FRIEND_REQUEST_UNACCEPT);
                        Connection.getInstance().send(mess);
                        YYChatLogger.info("拒绝好友请求: " + name + "#" + id);
                    } catch (Exception e) {
                        YYChatLogger.error("拒绝好友请求失败", e);
                    }
                }
            }
        });
    }

    // Update the friend request badge count
    public void updateRequestBadge(int count) {
        Platform.runLater(() -> {
            if (count > 0) {
                requestBadge.setText(String.valueOf(count));
                requestBadge.setVisible(true);
            } else {
                requestBadge.setVisible(false);
            }
        });
    }

    // Called by ClientRecevierThread to refresh user info after update
    public void refreshUserInfo(User updatedUser) {
        this.user = updatedUser;
        titleLabel.setText(updatedUser.getUserName() + " 的好友列表");
        YYChatLogger.info("用户信息已刷新 userID=" + updatedUser.getUserID());
    }

    // Called by ClientRecevierThread to update online friend icon
    public void activeOnlineFriendIcon(Message mess) {
        String content = mess.getContent();
        YYChatLogger.info("更新在线好友状态: " + content);
        if (content != null) {
            String[] onlineIDs = content.split(" ");
            onlineFriends.clear();
            for (String id : onlineIDs) {
                id = id.trim();
                if (!id.isEmpty()) {
                    onlineFriends.add(id);
                    Circle dot = statusDots.get(id);
                    if (dot != null) {
                        dot.setVisible(true);
                    }
                }
            }
        }
    }

    // Called by ClientRecevierThread when a new friend comes online
    public void activeNewOnlineFriendIcon(String sender) {
        YYChatLogger.info("好友上线: " + sender);
        onlineFriends.add(sender);
        Circle dot = statusDots.get(sender);
        if (dot != null) {
            dot.setVisible(true);
        }
    }

    // Update unread badge for a friend
    public void updateUnreadBadge(String friendID, int count) {
        Platform.runLater(() -> {
            unreadCounts.put(friendID, count);
            Label badge = badgeLabels.get(friendID);
            if (badge != null) {
                if (count > 0) {
                    badge.setText(String.valueOf(count));
                    badge.setVisible(true);
                    badge.setManaged(true);
                } else {
                    badge.setVisible(false);
                    badge.setManaged(false);
                }
            }
        });
    }

    // Filter friends by search query, returns match count
    private int filterFriends(String query) {
        int count = 0;
        for (javafx.scene.Node node : friendListBox.getChildren()) {
            if (node instanceof HBox) {
                HBox item = (HBox) node;
                boolean match = query.isEmpty();
                if (!match) {
                    for (javafx.scene.Node child : item.getChildren()) {
                        if (child instanceof Label) {
                            if (((Label) child).getText().toLowerCase().contains(query.toLowerCase())) {
                                match = true;
                                break;
                            }
                        }
                    }
                }
                item.setVisible(match);
                item.setManaged(match);
                if (match) count++;
            }
        }
        return count;
    }

    public User getUser() { return user; }
}
