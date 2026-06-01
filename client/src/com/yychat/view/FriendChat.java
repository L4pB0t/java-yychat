package com.yychat.view;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.BorderFactory;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.yychat.model.*;
import com.yychat.control.YychatClientConnection;
import com.yychat.util.YYChatLogger;
import java.io.OutputStream;
import java.io.ObjectOutputStream;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;

public class FriendChat extends JFrame implements ActionListener {
    private static final Color COLOR_PRIMARY = new Color(59, 130, 246);
    private static final Color COLOR_PRIMARY_HOVER = new Color(37, 99, 235);
    private static final Color COLOR_BG = new Color(248, 250, 252);
    private static final Color COLOR_CHAT_BG = new Color(241, 245, 249);
    private static final Color COLOR_MSG_SELF = new Color(59, 130, 246);
    private static final Color COLOR_MSG_OTHER = new Color(255, 255, 255);
    private static final Color COLOR_TEXT = new Color(30, 41, 59);
    private static final Color COLOR_TEXT_LIGHT = new Color(100, 116, 139);
    private static final Color COLOR_BORDER = new Color(226, 232, 240);

    JTextArea jta;
    JScrollPane jsp;
    JTextField jtf;
    JButton jb_send;
    String sender;
    String recevier,title;
    private static final long serialVersionUID = 1L;
  
    public FriendChat(String sender, String recevier, String title) {// 构造函数，创建聊天界面
    	this.sender=sender;
    	this.recevier=recevier;
    	this.title = title;
    	YYChatLogger.info("打开聊天窗口 sender=" + sender + " recevier=" + recevier);
        // 初始化界面组件
        initUIComponents();
        // 设置窗口属性
        setWindowProperties(sender, recevier);
    }

    private void initUIComponents() {
        this.getContentPane().setBackground(COLOR_BG);
        this.setLayout(new BorderLayout());

        // Header panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        titleLabel.setForeground(COLOR_TEXT);
        headerPanel.add(titleLabel);
        this.add(headerPanel, BorderLayout.NORTH);

        // Chat text area
        jta = new JTextArea();
        jta.setFont(new Font("Microsoft YaHei", Font.PLAIN, 15));
        jta.setBackground(COLOR_CHAT_BG);
        jta.setForeground(COLOR_TEXT);
        jta.setLineWrap(true);
        jta.setWrapStyleWord(true);
        jta.setMargin(new Insets(8, 12, 8, 12));
        jta.setEditable(false);
        jta.setAutoscrolls(true);
        jsp = new JScrollPane(jta);
        jsp.setBorder(BorderFactory.createEmptyBorder());
        jsp.setBackground(COLOR_CHAT_BG);
        this.add(jsp, BorderLayout.CENTER);

        // Text field
        jtf = new JTextField();
        jtf.setPreferredSize(new Dimension(280, 38));
        jtf.setForeground(COLOR_TEXT);
        jtf.setBackground(Color.WHITE);
        jtf.grabFocus();

        // Send button
        jb_send = new JButton("发送");
        jb_send.setPreferredSize(new Dimension(80, 38));
        jb_send.setBackground(COLOR_PRIMARY);
        jb_send.setForeground(Color.WHITE);
        jb_send.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        jb_send.addActionListener(this);
        jb_send.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                jb_send.setBackground(COLOR_PRIMARY_HOVER);
            }
            public void mouseExited(MouseEvent e) {
                jb_send.setBackground(COLOR_PRIMARY);
            }
        });

        jtf.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    jb_send.doClick();
                }
            }
        });

        // Bottom panel
        JPanel jp = new JPanel();
        jp.setBackground(Color.WHITE);
        jp.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        jp.add(jtf);
        jp.add(jb_send);
        this.add(jp, BorderLayout.SOUTH);

        // Window size
        this.setSize(450, 550);
    }

    private void setWindowProperties(String sender, String recevier) {
        this.setLocationRelativeTo(null); 
        this.setTitle(title);
        this.setIconImage(new ImageIcon("images/duck2.gif").getImage());
        this.setVisible(true);
    }

    public void append(Message mess) {
    	YYChatLogger.debug("显示收到的消息 from=" + mess.getSender());
    	SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
    	String time = sdf.format(mess.getSendTime());
    	jta.append("  [" + time + "] " + mess.getContent() + "\n\n");
    	// Auto-scroll to bottom
    	jta.setCaretPosition(jta.getDocument().getLength());
    }

    public void actionPerformed(ActionEvent e) {// 发送按钮点击事件处理方法
    	if(e.getSource() == jb_send) {
    		String str = jtf.getText();
			// 文本框内容为空
			if("".equals(str)) {
				YYChatLogger.warn("消息为空，未发送");
				jtf.grabFocus();  // 设置焦点（可行）
				// 弹出消息对话框（警告消息）
				JOptionPane.showMessageDialog(this, "输入为空，请重新输入！", "提示", JOptionPane.WARNING_MESSAGE);
				return;
			}
            YYChatLogger.info("发送消息 " + sender + " → " + recevier + ": " + str);
            Message mess=new Message();
            mess.setUser(null);
            mess.setSender(sender);
            mess.setRecevier(recevier);
            mess.setContent(jtf.getText());
            mess.setSendTime();
            mess.setMessageType(MessageType.COMMON_CHAT_MESSAGE);
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
            jta.append("                                        [" + sdf.format(mess.getSendTime()) + "] " + jtf.getText() + "\n\n");
            jta.setCaretPosition(jta.getDocument().getLength());
            jtf.setText("");  // 清空文本框
			jtf.grabFocus();  // 设置焦点（可行）
            try {
            	OutputStream os=YychatClientConnection.s.getOutputStream();
            	ObjectOutputStream oos=new ObjectOutputStream(os);
            	oos.writeObject(mess);
            }catch(IOException e1) {
            	e1.printStackTrace();
            }
       }
}   
}
