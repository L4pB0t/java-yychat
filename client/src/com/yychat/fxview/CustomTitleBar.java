package com.yychat.fxview;

import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class CustomTitleBar extends HBox {
    private double dragOffsetX, dragOffsetY;

    public CustomTitleBar(Stage stage, String title) {
        this(stage, title, false);
    }

    public CustomTitleBar(Stage stage, String title, boolean lightText) {
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(10, 12, 10, 16));
        setSpacing(10);
        setStyle("-fx-background-color: transparent;");

        String textColor = lightText ? "#ffffff" : "#1a1a2e";
        String btnColor = lightText ? "rgba(255,255,255,0.7)" : "#6b7280";
        String btnHoverBg = lightText ? "rgba(255,255,255,0.2)" : "#f3f4f6";

        // Title
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Noto Sans CJK SC", FontWeight.BOLD, 13));
        titleLabel.setTextFill(Color.web(textColor));

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Minimize button
        Label minimizeBtn = new Label("—");
        minimizeBtn.setFont(Font.font(14));
        minimizeBtn.setTextFill(Color.web(btnColor));
        minimizeBtn.setCursor(Cursor.HAND);
        minimizeBtn.setPadding(new Insets(4, 10, 4, 10));
        minimizeBtn.setStyle("-fx-background-radius: 6;");
        minimizeBtn.setOnMouseClicked(e -> stage.setIconified(true));
        minimizeBtn.setOnMouseEntered(e -> {
            minimizeBtn.setStyle("-fx-background-color: " + btnHoverBg + "; -fx-background-radius: 6;");
            minimizeBtn.setTextFill(Color.web(textColor));
        });
        minimizeBtn.setOnMouseExited(e -> {
            minimizeBtn.setStyle("-fx-background-radius: 6;");
            minimizeBtn.setTextFill(Color.web(btnColor));
        });

        // Close button
        Label closeBtn = new Label("×");
        closeBtn.setFont(Font.font(18));
        closeBtn.setTextFill(Color.web(btnColor));
        closeBtn.setCursor(Cursor.HAND);
        closeBtn.setPadding(new Insets(4, 10, 4, 10));
        closeBtn.setStyle("-fx-background-radius: 6;");
        closeBtn.setOnMouseClicked(e -> stage.close());
        closeBtn.setOnMouseEntered(e -> {
            closeBtn.setStyle("-fx-background-color: #ef4444; -fx-background-radius: 6;");
            closeBtn.setTextFill(Color.WHITE);
        });
        closeBtn.setOnMouseExited(e -> {
            closeBtn.setStyle("-fx-background-radius: 6;");
            closeBtn.setTextFill(Color.web(btnColor));
        });

        getChildren().addAll(titleLabel, spacer, minimizeBtn, closeBtn);

        // Drag to move
        setOnMousePressed(e -> {
            dragOffsetX = e.getScreenX() - stage.getX();
            dragOffsetY = e.getScreenY() - stage.getY();
        });
        setOnMouseDragged(e -> {
            stage.setX(e.getScreenX() - dragOffsetX);
            stage.setY(e.getScreenY() - dragOffsetY);
        });
    }
}
