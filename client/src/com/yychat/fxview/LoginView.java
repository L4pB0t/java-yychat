package com.yychat.fxview;

import javafx.animation.FadeTransition;
import javafx.util.Duration;
import javafx.scene.Node;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import com.yychat.control.YychatClientConnection;
import com.yychat.manager.LoginManager;
import com.yychat.service.AuthService;
import com.yychat.model.*;
import com.yychat.util.YYChatLogger;

public class LoginView {
    private TextField userIdField;
    private PasswordField passwordField;
    private CheckBox rememberCheck;

    public Scene createScene(Stage stage) {
        LoginManager lm = new LoginManager();

        // Title section
        Label title = new Label("YY聊天");
        title.getStyleClass().add("login-title");
        title.setAlignment(Pos.CENTER);
        title.setMaxWidth(Double.MAX_VALUE);

        Label subtitle = new Label("欢迎回来，请登录您的账号");
        subtitle.getStyleClass().add("login-subtitle");
        subtitle.setAlignment(Pos.CENTER);
        subtitle.setMaxWidth(Double.MAX_VALUE);

        // Input fields
        userIdField = new TextField();
        userIdField.setPromptText("请输入用户ID");
        userIdField.setPrefHeight(42);
        userIdField.setMaxWidth(Double.MAX_VALUE);
        if (!lm.getLocUserName().isEmpty()) {
            userIdField.setText(lm.getLocUserName());
        }

        passwordField = new PasswordField();
        passwordField.setPromptText("请输入密码");
        passwordField.setPrefHeight(42);
        passwordField.setMaxWidth(Double.MAX_VALUE);
        if (!lm.getLocUserPwd().isEmpty()) {
            passwordField.setText(lm.getLocUserPwd());
        }

        // Input sections with labels
        VBox userIdBox = new VBox(4);
        Label userIdLabel = new Label("用户ID");
        userIdLabel.getStyleClass().add("text-secondary");
        userIdBox.getChildren().addAll(userIdLabel, userIdField);
        userIdBox.setMaxWidth(Double.MAX_VALUE);

        VBox passwordBox = new VBox(4);
        Label passwordLabel = new Label("密码");
        passwordLabel.getStyleClass().add("text-secondary");
        passwordBox.getChildren().addAll(passwordLabel, passwordField);
        passwordBox.setMaxWidth(Double.MAX_VALUE);

        // Remember password
        rememberCheck = new CheckBox("记住密码");
        if (!lm.getLocUserName().isEmpty()) {
            rememberCheck.setSelected(true);
        }

        // Buttons
        Button loginBtn = new Button("登 录");
        loginBtn.setPrefHeight(44);
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setOnAction(e -> handleLogin());

        Button registerBtn = new Button("注 册");
        registerBtn.setPrefHeight(44);
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.getStyleClass().add("btn-secondary");
        registerBtn.setOnAction(e -> handleRegister());

        VBox buttonBox = new VBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(loginBtn, registerBtn);
        buttonBox.setMaxWidth(Double.MAX_VALUE);

        // Card content
        VBox cardContent = new VBox(16);
        cardContent.setAlignment(Pos.CENTER);
        cardContent.setPadding(new Insets(30, 40, 30, 40));
        cardContent.getChildren().addAll(
            title, subtitle,
            new Separator(),
            userIdBox, passwordBox,
            rememberCheck,
            buttonBox
        );
        cardContent.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(cardContent, Priority.ALWAYS);

        // White card
        VBox card = new VBox(12);
        card.getStyleClass().add("login-card");
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(360);
        card.setMaxWidth(360);
        card.getChildren().add(cardContent);

        // Gradient background root
        VBox root = new VBox();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #667eea, #764ba2);");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(0, 0, 20, 0));

        // Custom title bar
        CustomTitleBar titleBar = new CustomTitleBar(stage, "YY聊天", true);
        titleBar.setStyle("-fx-background-color: transparent;");
        titleBar.setPadding(new Insets(8, 12, 0, 16));

        root.getChildren().addAll(titleBar, card);

        // Fade-in animation for the card
        card.setOpacity(0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), card);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        Scene scene = new Scene(root, 420, 580);

        // Enter key to login
        passwordField.setOnAction(e -> handleLogin());
        userIdField.setOnAction(e -> passwordField.requestFocus());

        return scene;
    }

    private void handleLogin() {
        String userIdStr = userIdField.getText().trim();
        String password = passwordField.getText().trim();

        if (userIdStr.isEmpty()) {
            showAlert("请输入用户ID");
            return;
        }
        if (password.isEmpty()) {
            showAlert("请输入密码");
            return;
        }

        int userId;
        try {
            userId = Integer.parseInt(userIdStr);
        } catch (NumberFormatException e) {
            showAlert("用户ID必须是数字");
            return;
        }

        YYChatLogger.info("尝试登录 userID=" + userId);

        AuthService.getInstance().login(userId, password, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(User user, String allFriend) {
                YYChatLogger.info("登录成功 userID=" + userId);

                if (rememberCheck.isSelected()) {
                    LoginManager.saveToFile(userId, password);
                } else {
                    LoginManager.saveToFile();
                }

                // Open friend list
                FriendListView friendListView = new FriendListView(user, allFriend);
                Stage friendStage = new Stage();
                friendStage.setTitle(user.getUserName() + " - 好友列表");
                Scene scene = friendListView.createScene(friendStage);
                scene.getStylesheets().add(getClass().getResource("/resources/style.css").toExternalForm());
                friendStage.setScene(scene);
                friendStage.setResizable(false);
                friendStage.show();

                // Close login window
                ((Stage) userIdField.getScene().getWindow()).close();
            }

            @Override
            public void onFailure(String reason) {
                YYChatLogger.warn("登录失败: " + reason);
                showAlert("密码错误，请重试");
            }

            @Override
            public void onError(Exception e) {
                YYChatLogger.error("登录异常", e);
                showAlert("连接服务器失败: " + e.getMessage());
            }
        });
    }

    private void handleRegister() {
        RegisterView registerView = new RegisterView();
        Stage regStage = new Stage();
        regStage.setTitle("用户注册");
        Scene scene = registerView.createScene(regStage);
        scene.getStylesheets().add(getClass().getResource("/resources/style.css").toExternalForm());
        regStage.setScene(scene);
        regStage.setResizable(false);
        regStage.show();

        ((Stage) userIdField.getScene().getWindow()).close();
    }

    private void showAlert(String message) {
        CustomDialog.showWarning("提示", message);
    }
}
