package com.yychat.fxview;

import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import com.yychat.control.YychatClientConnection;
import com.yychat.model.*;
import com.yychat.service.AuthService;
import com.yychat.util.YYChatLogger;

public class RegisterView {
    private TextField usernameField;
    private PasswordField passwordField;
    private PasswordField confirmField;

    public Scene createScene(Stage stage) {
        stage.initStyle(StageStyle.UNDECORATED);

        Label title = new Label("用户注册");
        title.setFont(Font.font("Noto Sans CJK SC", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#3b82f6"));

        Label usernameLabel = new Label("用户名");
        usernameField = new TextField();
        usernameField.setPromptText("请输入用户名");
        usernameField.setPrefWidth(260);

        Label passwordLabel = new Label("密码");
        passwordField = new PasswordField();
        passwordField.setPromptText("请输入密码 (6-20位)");
        passwordField.setPrefWidth(260);

        Label confirmLabel = new Label("确认密码");
        confirmField = new PasswordField();
        confirmField.setPromptText("请再次输入密码");
        confirmField.setPrefWidth(260);

        Label hint = new Label("密码长度6-20位");
        hint.setTextFill(Color.web("#64748b"));
        hint.setFont(Font.font(11));

        Button registerBtn = new Button("注 册");
        registerBtn.setPrefSize(260, 44);
        registerBtn.getStyleClass().add("btn-primary");
        registerBtn.setOnAction(e -> handleRegister(stage));

        Button backBtn = new Button("返回登录");
        backBtn.getStyleClass().add("btn-text");
        backBtn.setOnAction(e -> {
            LoginView loginView = new LoginView();
            Scene scene = loginView.createScene(stage);
            scene.getStylesheets().add(getClass().getResource("/resources/style.css").toExternalForm());
            stage.setScene(scene);
        });

        VBox formBox = new VBox(10);
        formBox.setAlignment(Pos.CENTER);
        formBox.setPadding(new Insets(30, 50, 30, 50));
        formBox.getChildren().addAll(
            title,
            new Separator(),
            usernameLabel, usernameField,
            passwordLabel, passwordField, hint,
            confirmLabel, confirmField,
            registerBtn, backBtn
        );

        CustomTitleBar titleBar = new CustomTitleBar(stage, "用户注册");

        VBox root = new VBox();
        root.setStyle("-fx-background-color: #f8fafc;");
        root.getChildren().addAll(titleBar, formBox);

        return new Scene(root, 380, 520);
    }

    private void handleRegister(Stage stage) {
        String name = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String confirm = confirmField.getText().trim();

        if (name.isEmpty()) { showAlert("请输入用户名"); return; }
        if (password.isEmpty()) { showAlert("请输入密码"); return; }
        if (confirm.isEmpty()) { showAlert("请确认密码"); return; }
        if (password.length() < 6 || password.length() > 20) { showAlert("密码长度需6-20位"); return; }
        if (!password.equals(confirm)) { showAlert("两次密码不一致"); return; }

        User user = new User();
        user.setUserName(name);
        user.setPassword(password);
        user.setUserType(UserType.USER_REGISTER);

        YYChatLogger.info("尝试注册 userName=" + name);

        AuthService.getInstance().register(name, password, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(User u, String f) {
                YYChatLogger.info("注册成功 userName=" + name);
                showAlert("注册成功！请登录");
                LoginView loginView = new LoginView();
                Scene scene = loginView.createScene(stage);
                scene.getStylesheets().add(getClass().getResource("/resources/style.css").toExternalForm());
                stage.setScene(scene);
            }

            @Override
            public void onFailure(String reason) {
                YYChatLogger.warn("注册失败: " + reason);
                showAlert("用户名已存在");
            }

            @Override
            public void onError(Exception e) {
                YYChatLogger.error("注册异常", e);
                showAlert("连接服务器失败");
            }
        });
    }

    private void showAlert(String message) {
        CustomDialog.showInfo("提示", message);
    }
}
