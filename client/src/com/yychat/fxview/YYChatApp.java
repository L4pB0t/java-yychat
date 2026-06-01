package com.yychat.fxview;

import javafx.application.Application;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import com.yychat.util.YYChatLogger;

public class YYChatApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        YYChatLogger.init("yychat-client.log");
        YYChatLogger.info("客户端启动");

        primaryStage.initStyle(StageStyle.UNDECORATED);

        LoginView loginView = new LoginView();
        Scene scene = loginView.createScene(primaryStage);
        scene.getStylesheets().add(getClass().getResource("/resources/style.css").toExternalForm());

        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        // Window open animation
        javafx.scene.Node root = primaryStage.getScene().getRoot();
        root.setOpacity(0);
        FadeTransition windowFade = new FadeTransition(Duration.millis(300), root);
        windowFade.setFromValue(0);
        windowFade.setToValue(1);
        windowFade.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
