package com.yychat.view;

import javax.swing.*;

import com.yychat.control.YychatClientConnection;
import com.yychat.model.*;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.regex.Pattern;

public class UserInfoPanel extends JFrame {
    private static final Color COLOR_PRIMARY = new Color(59, 130, 246);
    private static final Color COLOR_PRIMARY_HOVER = new Color(37, 99, 235);
    private static final Color COLOR_BG = new Color(248, 250, 252);
    private static final Color COLOR_INPUT_BORDER = new Color(203, 213, 225);
    private static final Color COLOR_TEXT = new Color(30, 41, 59);
    private static final Color COLOR_TEXT_LIGHT = new Color(100, 116, 139);
    private static final Color COLOR_BORDER = new Color(226, 232, 240);
    private static final Color COLOR_CARD = new Color(255, 255, 255);

    private JPanel cards;
    private JTextField idField, nicknameField, emailField, phoneField,pwdField;
    private JLabel idLabel, nicknameLabel, emailLabel, phoneLabel, avatarLabel;
    private JButton editButton, saveButton;
    private User user;

    public UserInfoPanel(User user) {
    	this.user = user;
        // 设置窗体基本属性
        setTitle("个人信息");
        setSize(420, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(COLOR_BG);

        // 初始化CardLayout和容器Panel
        CardLayout cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        // 第一个card: 显示个人信息
        JPanel viewPanel = new JPanel();
        viewPanel.setBackground(COLOR_CARD);
        viewPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        viewPanel.setLayout(new GridLayout(6, 3, 10, 10)); // 使用网格布局

        avatarLabel = new JLabel(new ImageIcon("./images/0.jpg")); // 你可以替换为实际的图片路径
        avatarLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
            BorderFactory.createEmptyBorder(2, 2, 2, 2)
        ));
        idLabel = new JLabel("  ID: "+user.getUserID());
        idLabel.setForeground(COLOR_TEXT);
        nicknameLabel = new JLabel("  昵称: "+user.getUserName());
        nicknameLabel.setForeground(COLOR_TEXT);
        emailLabel = new JLabel("  邮箱: "+user.getEmail());
        emailLabel.setForeground(COLOR_TEXT);
        phoneLabel = new JLabel("  电话: "+user.getTelNubmer());
        phoneLabel.setForeground(COLOR_TEXT);

        editButton = new JButton("编辑资料");
        editButton.setBackground(COLOR_PRIMARY);
        editButton.setForeground(Color.WHITE);
        editButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        editButton.setPreferredSize(new Dimension(120, 36));
        editButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                editButton.setBackground(COLOR_PRIMARY_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                editButton.setBackground(COLOR_PRIMARY);
            }
        });
        
        viewPanel.add(new JLabel());
        viewPanel.add(avatarLabel);
        viewPanel.add(new JLabel());
        viewPanel.add(new JLabel());
        viewPanel.add(idLabel);
        viewPanel.add(new JLabel());
        viewPanel.add(new JLabel());
        viewPanel.add(nicknameLabel);
        viewPanel.add(new JLabel());
        viewPanel.add(new JLabel());
        viewPanel.add(emailLabel);
        viewPanel.add(new JLabel());
        viewPanel.add(new JLabel());
        viewPanel.add(phoneLabel);
        viewPanel.add(new JLabel());
        viewPanel.add(new JLabel());
        viewPanel.add(editButton);
        viewPanel.add(new JLabel());

        // 第二个card: 填写个人信息
        JPanel editPanel = new JPanel();
        editPanel.setBackground(COLOR_CARD);
        editPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        editPanel.setLayout(new GridLayout(6, 4, 10, 10));

        JLabel idEditLabel = new JLabel("ID:"+ user.getUserID());
        idEditLabel.setForeground(COLOR_TEXT);
        editPanel.add(new JLabel());
        editPanel.add(idEditLabel);
        editPanel.add(new JLabel());
        editPanel.add(new JLabel());

        JLabel pwdLabel = new JLabel("密码: ");
        pwdLabel.setForeground(COLOR_TEXT);
        editPanel.add(new JLabel());
        editPanel.add(pwdLabel);
        pwdField = new JTextField(user.getPassword());
        pwdField.setBackground(Color.WHITE);
        pwdField.setForeground(COLOR_TEXT);
        pwdField.setPreferredSize(new Dimension(180, 34));
        pwdField.putClientProperty("JTextField.placeholderText", "请输入密码");
        editPanel.add(pwdField);
        editPanel.add(new JLabel());

        JLabel nicknameEditLabel = new JLabel("昵称:");
        nicknameEditLabel.setForeground(COLOR_TEXT);
        editPanel.add(new JLabel());
        editPanel.add(nicknameEditLabel);
        nicknameField = new JTextField(user.getUserName());
        nicknameField.setBackground(Color.WHITE);
        nicknameField.setForeground(COLOR_TEXT);
        nicknameField.setPreferredSize(new Dimension(180, 34));
        nicknameField.putClientProperty("JTextField.placeholderText", "请输入昵称");
        editPanel.add(nicknameField);
        editPanel.add(new JLabel());

        JLabel emailEditLabel = new JLabel("邮箱:");
        emailEditLabel.setForeground(COLOR_TEXT);
        editPanel.add(new JLabel());
        editPanel.add(emailEditLabel);
        emailField = new JTextField(user.getEmail());
        emailField.setBackground(Color.WHITE);
        emailField.setForeground(COLOR_TEXT);
        emailField.setPreferredSize(new Dimension(180, 34));
        emailField.putClientProperty("JTextField.placeholderText", "请输入邮箱");
        editPanel.add(emailField);
        editPanel.add(new JLabel());

        JLabel phoneEditLabel = new JLabel("电话:");
        phoneEditLabel.setForeground(COLOR_TEXT);
        editPanel.add(new JLabel());
        editPanel.add(phoneEditLabel);
        phoneField = new JTextField(user.getTelNubmer());
        phoneField.setBackground(Color.WHITE);
        phoneField.setForeground(COLOR_TEXT);
        phoneField.setPreferredSize(new Dimension(180, 34));
        phoneField.putClientProperty("JTextField.placeholderText", "请输入电话");
        editPanel.add(phoneField);
        editPanel.add(new JLabel());

        editPanel.add(new JLabel());
        saveButton = new JButton("保存修改");
        saveButton.setBackground(COLOR_PRIMARY);
        saveButton.setForeground(Color.WHITE);
        saveButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        saveButton.setPreferredSize(new Dimension(120, 36));
        saveButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                saveButton.setBackground(COLOR_PRIMARY_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                saveButton.setBackground(COLOR_PRIMARY);
            }
        });
        editPanel.add(saveButton);
        
        cards.add(viewPanel, "View");
        cards.add(editPanel, "Edit");
        
        // 添加按钮事件监听器
        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(cards, "Edit");
            }
        });

        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String nickname = nicknameField.getText().trim();
                String password = pwdField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();

                // 定义邮箱和电话号码的正则表达式
                Pattern emailPattern = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
                Pattern phonePattern = Pattern.compile("^\\d{11}$");

                // 验证输入是否为空
                if (nickname.isEmpty() || password.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "请填写所有信息", "警告", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 验证邮箱格式
                if (!emailPattern.matcher(email).matches()) {
                    JOptionPane.showMessageDialog(null, "邮箱格式不正确", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 验证电话号码格式
                if (!phonePattern.matcher(phone).matches()) {
                    JOptionPane.showMessageDialog(null, "电话号码格式不正确", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 设置用户信息
                user.setUserName(nickname);
                user.setPassword(password);
                user.setEmail(email);
                user.setTelNumber(phone);

                // 创建消息对象并设置其属性
                Message mess = new Message();
                mess.setUser(user);
                mess.setSender(user.getUserName());
                mess.setRecevier("Server");
                mess.setMessageType(MessageType.USER_UPDATE_INFO);

                // 发送消息
                try {
                    ObjectOutputStream oos = new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
                    oos.writeObject(mess);
                } catch (IOException ioException) {
                    ioException.printStackTrace();
                }

                // 切换视图
                JOptionPane.showMessageDialog(null, "修改信息成功！", "修改信息", JOptionPane.CLOSED_OPTION);
                cardLayout.show(cards, "View");
                nicknameLabel.setText("昵称: "+user.getUserName());
                emailLabel.setText("邮箱: "+user.getEmail());
                phoneLabel.setText("电话: "+user.getTelNubmer());
                viewPanel.repaint();
            }
        });
        add(cards);
        setVisible(true);
    }
}
