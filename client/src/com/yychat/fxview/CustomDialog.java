package com.yychat.fxview;

import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class CustomDialog {

    public static void showInfo(String title, String message) {
        showDialog(title, message, "#3b82f6", false, null);
    }

    public static void showWarning(String title, String message) {
        showDialog(title, message, "#f59e0b", false, null);
    }

    public static void showError(String title, String message) {
        showDialog(title, message, "#ef4444", false, null);
    }

    public static String showInput(String title, String message, String promptText) {
        return showDialog(title, message, "#3b82f6", true, promptText);
    }

    private static String showDialog(String title, String message, String accentColor, boolean hasInput, String promptText) {
        Stage dialog = new Stage();
        dialog.initStyle(StageStyle.UNDECORATED);
        dialog.initModality(Modality.APPLICATION_MODAL);

        // Title bar
        CustomTitleBar titleBar = new CustomTitleBar(dialog, title);

        // Icon
        Label icon = new Label(accentColor.equals("#f59e0b") ? "⚠" : accentColor.equals("#ef4444") ? "✕" : "✓");
        icon.setFont(Font.font(28));
        icon.setTextFill(Color.web(accentColor));
        icon.setAlignment(Pos.CENTER);
        icon.setMaxWidth(Double.MAX_VALUE);

        // Message
        Label msgLabel = new Label(message);
        msgLabel.setFont(Font.font("Noto Sans CJK SC", 14));
        msgLabel.setTextFill(Color.web("#1a1a2e"));
        msgLabel.setWrapText(true);
        msgLabel.setAlignment(Pos.CENTER);
        msgLabel.setMaxWidth(Double.MAX_VALUE);

        VBox contentBox = new VBox(12, icon, msgLabel);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(20, 30, 10, 30));

        // Input field (optional)
        TextField inputField = null;
        if (hasInput) {
            inputField = new TextField();
            inputField.setPromptText(promptText);
            inputField.setPrefHeight(38);
            inputField.setMaxWidth(Double.MAX_VALUE);
            contentBox.getChildren().add(inputField);
        }

        // OK button
        Button okBtn = new Button("确定");
        okBtn.getStyleClass().add("btn-primary");
        okBtn.setPrefHeight(38);
        okBtn.setPrefWidth(120);
        okBtn.setDefaultButton(true);

        final String[] result = {null};
        final TextField finalInput = inputField;
        okBtn.setOnAction(e -> {
            if (hasInput && finalInput != null) {
                result[0] = finalInput.getText();
            }
            dialog.close();
        });

        // Cancel button for input dialogs
        Button cancelBtn = null;
        if (hasInput) {
            cancelBtn = new Button("取消");
            cancelBtn.getStyleClass().add("btn-secondary");
            cancelBtn.setPrefHeight(38);
            cancelBtn.setPrefWidth(120);
            cancelBtn.setCancelButton(true);
            cancelBtn.setOnAction(e -> dialog.close());
        }

        HBox buttonBox;
        if (cancelBtn != null) {
            buttonBox = new HBox(10, okBtn, cancelBtn);
        } else {
            buttonBox = new HBox(okBtn);
        }
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10, 30, 20, 30));

        // Root
        VBox root = new VBox(titleBar, contentBox, buttonBox);
        root.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 20, 0, 0, 4); -fx-font-family: 'Noto Sans CJK SC';");
        root.setPrefWidth(340);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(CustomDialog.class.getResource("/resources/style.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();

        return result[0];
    }
}
