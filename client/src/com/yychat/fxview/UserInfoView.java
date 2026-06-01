package com.yychat.fxview;

import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import java.io.*;
import java.util.regex.Pattern;
import com.yychat.control.YychatClientConnection;
import com.yychat.infra.Connection;
import com.yychat.model.*;
import com.yychat.util.YYChatLogger;

public class UserInfoView {
    private User user;
    private Label nicknameLabel, emailLabel, phoneLabel;
    private TextField nicknameField, emailField, phoneField, pwdField;
    private VBox viewCard, editCard;
    private StackPane cards;

    public UserInfoView(User user) {
        this.user = user;
    }

    public Scene createScene(Stage stage) {
        stage.initStyle(StageStyle.UNDECORATED);

        // View mode
        viewCard = createViewCard();
        editCard = createEditCard();

        cards = new StackPane(viewCard);

        CustomTitleBar titleBar = new CustomTitleBar(stage, "个人信息");

        VBox contentBox = new VBox();
        contentBox.setPadding(new Insets(20));
        contentBox.getChildren().add(cards);

        VBox root = new VBox();
        root.setStyle("-fx-background-color: #f8fafc;");
        root.setPadding(new Insets(0));
        root.getChildren().addAll(titleBar, contentBox);

        return new Scene(root, 400, 350);
    }

    private VBox createViewCard() {
        // Avatar
        ImageView avatar;
        try {
            Image img = new Image(new File("images/0.jpg").toURI().toString(), 64, 64, true, true);
            avatar = new ImageView(img);
            avatar.setClip(new javafx.scene.shape.Circle(32, 32, 32));
        } catch (Exception e) {
            avatar = new ImageView();
        }

        Label idLabel = new Label("  ID: " + user.getUserID());
        idLabel.setFont(Font.font("Noto Sans CJK SC", 14));

        nicknameLabel = new Label("  昵称: " + user.getUserName());
        nicknameLabel.setFont(Font.font("Noto Sans CJK SC", 14));

        emailLabel = new Label("  邮箱: " + (user.getEmail() != null ? user.getEmail() : "未设置"));
        emailLabel.setFont(Font.font("Noto Sans CJK SC", 14));

        phoneLabel = new Label("  电话: " + (user.getTelNubmer() != null ? user.getTelNubmer() : "未设置"));
        phoneLabel.setFont(Font.font("Noto Sans CJK SC", 14));

        Button editBtn = new Button("编辑资料");
        editBtn.getStyleClass().add("btn-primary");
        editBtn.setOnAction(e -> {
            cards.getChildren().clear();
            cards.getChildren().add(editCard);
        });

        VBox card = new VBox(15, avatar, idLabel, nicknameLabel, emailLabel, phoneLabel, editBtn);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20, 30, 20, 30));
        card.getStyleClass().add("card");

        return card;
    }

    private VBox createEditCard() {
        Label idLabel = new Label("ID: " + user.getUserID());
        idLabel.setFont(Font.font("Noto Sans CJK SC", 14));
        idLabel.setTextFill(Color.web("#64748b"));

        pwdField = new TextField(user.getPassword());
        pwdField.setPromptText("请输入密码");

        nicknameField = new TextField(user.getUserName());
        nicknameField.setPromptText("请输入昵称");

        emailField = new TextField(user.getEmail() != null ? user.getEmail() : "");
        emailField.setPromptText("请输入邮箱");

        phoneField = new TextField(user.getTelNubmer() != null ? user.getTelNubmer() : "");
        phoneField.setPromptText("请输入电话");

        Button saveBtn = new Button("保存修改");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> handleSave());

        Button cancelBtn = new Button("取消");
        cancelBtn.getStyleClass().add("btn-text");
        cancelBtn.setOnAction(e -> {
            cards.getChildren().clear();
            cards.getChildren().add(viewCard);
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("密码:"), pwdField);
        grid.addRow(1, new Label("昵称:"), nicknameField);
        grid.addRow(2, new Label("邮箱:"), emailField);
        grid.addRow(3, new Label("电话:"), phoneField);

        HBox buttons = new HBox(10, saveBtn, cancelBtn);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(15, idLabel, new Separator(), grid, buttons);
        card.setPadding(new Insets(20, 30, 20, 30));
        card.getStyleClass().add("card");

        return card;
    }

    private void handleSave() {
        String nickname = nicknameField.getText().trim();
        String password = pwdField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (nickname.isEmpty() || password.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            showAlert("请填写所有信息");
            return;
        }

        Pattern emailPattern = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
        if (!emailPattern.matcher(email).matches()) {
            showAlert("邮箱格式不正确");
            return;
        }

        Pattern phonePattern = Pattern.compile("^\\d{11}$");
        if (!phonePattern.matcher(phone).matches()) {
            showAlert("电话号码格式不正确");
            return;
        }

        user.setUserName(nickname);
        user.setPassword(password);
        user.setEmail(email);
        user.setTelNumber(phone);

        try {
            Message mess = new Message();
            mess.setUser(user);
            mess.setSender(user.getUserName());
            mess.setRecevier("Server");
            mess.setMessageType(MessageType.USER_UPDATE_INFO);

            Connection.getInstance().send(mess);
            YYChatLogger.info("更新用户信息 userID=" + user.getUserID());

            // Update view
            nicknameLabel.setText("  昵称: " + nickname);
            emailLabel.setText("  邮箱: " + email);
            phoneLabel.setText("  电话: " + phone);

            cards.getChildren().clear();
            cards.getChildren().add(viewCard);

            showAlert("修改成功！");
        } catch (IOException e) {
            YYChatLogger.error("更新用户信息失败", e);
            showAlert("保存失败");
        }
    }

    private void showAlert(String message) {
        CustomDialog.showInfo("提示", message);
    }
}
