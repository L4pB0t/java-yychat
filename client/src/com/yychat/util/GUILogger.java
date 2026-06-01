package com.yychat.util;

import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

/**
 * GUI Event Logger - logs UI interactions for debugging.
 * Only active in dev mode (DEV_MODE = true).
 */
public class GUILogger {
    private static final boolean DEV_MODE = true;

    public static void buttonClick(String name) {
        if (DEV_MODE) YYChatLogger.debug("[GUI] 按钮点击: " + name);
    }

    public static void buttonClick(Button btn) {
        if (DEV_MODE) YYChatLogger.debug("[GUI] 按钮点击: " + btn.getText());
    }

    public static void menuClick(String menuName, String itemName) {
        if (DEV_MODE) YYChatLogger.debug("[GUI] 菜单点击: " + menuName + " > " + itemName);
    }

    public static void textFieldAction(String name, String value) {
        if (DEV_MODE) YYChatLogger.debug("[GUI] 输入框提交: " + name + " = " + value);
    }

    public static void listItemClick(String listName, String itemText) {
        if (DEV_MODE) YYChatLogger.debug("[GUI] 列表点击: " + listName + " > " + itemText);
    }

    public static void listDoubleClick(String listName, String itemText) {
        if (DEV_MODE) YYChatLogger.debug("[GUI] 列表双击: " + listName + " > " + itemText);
    }

    public static void comboBoxChange(String name, String value) {
        if (DEV_MODE) YYChatLogger.debug("[GUI] 下拉选择: " + name + " = " + value);
    }

    public static void windowOpen(String name) {
        if (DEV_MODE) YYChatLogger.debug("[GUI] 窗口打开: " + name);
    }

    public static void windowClose(String name) {
        if (DEV_MODE) YYChatLogger.debug("[GUI] 窗口关闭: " + name);
    }

    public static void tabSwitch(String from, String to) {
        if (DEV_MODE) YYChatLogger.debug("[GUI] 面板切换: " + from + " → " + to);
    }

    public static void dialogShow(String type, String message) {
        if (DEV_MODE) YYChatLogger.debug("[GUI] 弹窗显示: [" + type + "] " + message);
    }

    public static void searchAction(String query) {
        if (DEV_MODE) YYChatLogger.debug("[GUI] 搜索: " + query);
    }

    public static void error(String context, Exception e) {
        YYChatLogger.error("[GUI] " + context, e);
    }
}
