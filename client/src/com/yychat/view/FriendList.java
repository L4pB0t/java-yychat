package com.yychat.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.List;
import com.yychat.model.*;
import com.yychat.control.*;
import com.yychat.util.YYChatLogger;
import java.io.*;

public class FriendList extends JFrame implements ActionListener, MouseListener{
    // 声明各种组件和变量
	public static HashMap<String,FriendChat>hmFriendChat=new HashMap<String,FriendChat>();

    // Color scheme
    private static final Color COLOR_PRIMARY = new Color(59, 130, 246);
    private static final Color COLOR_PRIMARY_LIGHT = new Color(239, 246, 255);
    private static final Color COLOR_BG = new Color(248, 250, 252);
    private static final Color COLOR_CARD = new Color(255, 255, 255);
    private static final Color COLOR_TEXT = new Color(30, 41, 59);
    private static final Color COLOR_TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color COLOR_BORDER = new Color(226, 232, 240);
    private static final Color COLOR_ONLINE = new Color(34, 197, 94);
    private static final Color COLOR_HOVER = new Color(241, 245, 249);

    JPanel friendPanel;
    JButton myFriendButton1;
    JButton friendRequestButton1;
    JButton userInfoButton1;
    JScrollPane friendListScrollPane;
    JPanel friendListPanel;
    final int MYFRIENDCOUNT = 50;
    JLabel friendLabel[] = new JLabel[MYFRIENDCOUNT];

    JPanel addFriendRequestPanel;
    JButton myFriendButton2;
    JButton friendRequestButton2;
    JButton userInfoButton2;
    JScrollPane requestScrollPane;
    JPanel requestListPanel;
    final int REQUESTCOUNT = 20;
    JLabel requestLabel[] = new JLabel[REQUESTCOUNT];

    CardLayout cardlayout; // 卡片布局管理器
    User user; // 用户

    JPanel addFriendJPanel;
    JButton addFriendButton;

    String allFriendRequest;

    private static final long serialVersionUID = 1L;

    public FriendList(User user, String allFriend) {
        this.user = user;
        initializeComponents(allFriend); // 初始化界面组件
        setWindowProperties(); // 设置窗口属性
    }

    private void initializeComponents(String allFriend) {
        // 初始化好友面板及其组件
        initializeFriendPanel(allFriend);
        // 初始化陌生人面板及其组件
        initializeRequestPanel();
    }

    private void initializeFriendPanel(String allFriend) {
        friendPanel = new JPanel(new BorderLayout());
        friendPanel.setBackground(COLOR_BG);

        // Header panel with avatar and title
        JPanel headerPanel = new JPanel(new BorderLayout(12, 0));
        headerPanel.setBackground(COLOR_CARD);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        // Avatar
        ImageIcon avatarIcon = new ImageIcon("images/0.jpg");
        Image avatarImg = avatarIcon.getImage().getScaledInstance(36, 36, Image.SCALE_SMOOTH);
        JLabel avatarLabel = new JLabel(new ImageIcon(avatarImg));
        avatarLabel.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1, true));
        headerPanel.add(avatarLabel, BorderLayout.WEST);

        // Title
        JLabel titleLabel = new JLabel(user.getUserName());
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 15));
        titleLabel.setForeground(COLOR_TEXT);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        // Online status
        JLabel statusLabel = new JLabel("在线");
        statusLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 11));
        statusLabel.setForeground(COLOR_ONLINE);
        headerPanel.add(statusLabel, BorderLayout.EAST);

        // Toolbar panel with add friend button
        JPanel toolbarPanel = new JPanel(new BorderLayout());
        toolbarPanel.setBackground(COLOR_CARD);
        toolbarPanel.add(headerPanel, BorderLayout.NORTH);

        addFriendJPanel = new JPanel(new GridLayout(2, 1));
        addFriendButton = new JButton("+ 添加好友");
        addFriendButton.addActionListener(this);
        addFriendButton.setFont(new Font("Microsoft YaHei", Font.BOLD, 13));
        addFriendButton.setForeground(COLOR_PRIMARY);
        addFriendButton.setBackground(COLOR_PRIMARY_LIGHT);
        addFriendButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_PRIMARY, 1, true),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        addFriendButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addFriendButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                addFriendButton.setBackground(COLOR_PRIMARY_LIGHT);
            }
            public void mouseExited(MouseEvent e) {
                addFriendButton.setBackground(COLOR_CARD);
            }
        });

        // Combine header and add friend button in top area
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(COLOR_CARD);
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(addFriendButton, BorderLayout.CENTER);
        friendPanel.add(topPanel, BorderLayout.NORTH);

        friendListPanel = new JPanel();
        friendListPanel.setLayout(new BoxLayout(friendListPanel, BoxLayout.Y_AXIS));
        friendListPanel.setBackground(COLOR_CARD);
        friendListPanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        showAllFriend(allFriend);

        friendListScrollPane = new JScrollPane(friendListPanel);
        friendPanel.add(friendListScrollPane, BorderLayout.CENTER);

        // Bottom navigation buttons
        friendRequestButton1 = new JButton("好友请求");
        friendRequestButton1.addActionListener(this);
        friendRequestButton1.setForeground(COLOR_TEXT_SECONDARY);
        friendRequestButton1.setBackground(COLOR_CARD);
        friendRequestButton1.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        friendRequestButton1.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        friendRequestButton1.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                friendRequestButton1.setForeground(COLOR_PRIMARY);
            }
            public void mouseExited(MouseEvent e) {
                friendRequestButton1.setForeground(COLOR_TEXT_SECONDARY);
            }
        });

        userInfoButton1 = new JButton("个人资料");
        userInfoButton1.addActionListener(this);
        userInfoButton1.setForeground(COLOR_TEXT_SECONDARY);
        userInfoButton1.setBackground(COLOR_CARD);
        userInfoButton1.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        userInfoButton1.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        userInfoButton1.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                userInfoButton1.setForeground(COLOR_PRIMARY);
            }
            public void mouseExited(MouseEvent e) {
                userInfoButton1.setForeground(COLOR_TEXT_SECONDARY);
            }
        });

        JPanel stranger_BlackPanel = new JPanel(new GridLayout(2, 1));
        stranger_BlackPanel.add(friendRequestButton1);
        stranger_BlackPanel.add(userInfoButton1);
        friendPanel.add(stranger_BlackPanel, BorderLayout.SOUTH);
    }

    private void initializeRequestPanel() {
        addFriendRequestPanel = new JPanel(new BorderLayout());
        addFriendRequestPanel.setBackground(COLOR_BG);

        // Header panel for request panel
        JPanel requestHeaderPanel = new JPanel(new BorderLayout());
        requestHeaderPanel.setBackground(COLOR_CARD);
        requestHeaderPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        JLabel requestTitleLabel = new JLabel("好友请求");
        requestTitleLabel.setForeground(COLOR_TEXT);
        requestHeaderPanel.add(requestTitleLabel, BorderLayout.WEST);

        myFriendButton2 = new JButton("我的好友");
        myFriendButton2.addActionListener(this);
        myFriendButton2.setForeground(COLOR_TEXT_SECONDARY);
        myFriendButton2.setBackground(COLOR_CARD);
        myFriendButton2.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        myFriendButton2.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        myFriendButton2.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                myFriendButton2.setForeground(COLOR_PRIMARY);
            }
            public void mouseExited(MouseEvent e) {
                myFriendButton2.setForeground(COLOR_TEXT_SECONDARY);
            }
        });

        friendRequestButton2 = new JButton("好友请求");
        friendRequestButton2.setForeground(COLOR_TEXT_SECONDARY);
        friendRequestButton2.setBackground(COLOR_CARD);
        friendRequestButton2.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        friendRequestButton2.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        friendRequestButton2.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                friendRequestButton2.setForeground(COLOR_PRIMARY);
            }
            public void mouseExited(MouseEvent e) {
                friendRequestButton2.setForeground(COLOR_TEXT_SECONDARY);
            }
        });

        // Top area combining header and navigation
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(COLOR_CARD);
        topPanel.add(requestHeaderPanel, BorderLayout.NORTH);
        JPanel navPanel = new JPanel(new GridLayout(2, 1));
        navPanel.add(myFriendButton2);
        navPanel.add(friendRequestButton2);
        topPanel.add(navPanel, BorderLayout.CENTER);
        addFriendRequestPanel.add(topPanel, BorderLayout.NORTH);

        requestListPanel = new JPanel();
        requestListPanel.setLayout(new BoxLayout(requestListPanel, BoxLayout.Y_AXIS));
        requestListPanel.setBackground(COLOR_CARD);
        requestListPanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        String allFriendRequest = "";
		showAllRequest(allFriendRequest);
        requestScrollPane = new JScrollPane(requestListPanel);
        addFriendRequestPanel.add(requestScrollPane, BorderLayout.CENTER);

        userInfoButton2 = new JButton("个人资料");
        userInfoButton2.addActionListener(this);
        userInfoButton2.setForeground(COLOR_TEXT_SECONDARY);
        userInfoButton2.setBackground(COLOR_CARD);
        userInfoButton2.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        userInfoButton2.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        userInfoButton2.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                userInfoButton2.setForeground(COLOR_PRIMARY);
            }
            public void mouseExited(MouseEvent e) {
                userInfoButton2.setForeground(COLOR_TEXT_SECONDARY);
            }
        });
        addFriendRequestPanel.add(userInfoButton2, BorderLayout.SOUTH);
    }

    private void setWindowProperties() {
        // 设置窗口属性
        cardlayout = new CardLayout(); // 创建卡片布局管理器
        this.setTitle(user.getUserName()+"的好友列表");
        this.setLayout(cardlayout); // 设置布局管理器
        this.add(friendPanel, "cardFriend"); // 添加好友面板到主面板，并指定卡片名称为 "card1"
        this.add(addFriendRequestPanel, "cardRequest"); // 添加陌生人面板到主面板，并指定卡片名称为 "card2"
        cardlayout.show(this.getContentPane(), "cardFriend"); // 默认显示好友面板
        this.getContentPane().setBackground(COLOR_BG);
        this.setIconImage(new ImageIcon("images/duck2.gif").getImage());
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setBounds(800, 600, 340, 500);
        setResizable(false);
        this.setVisible(true);
        this.addWindowListener(new WindowAdapter() {
        	public void windowClosing(WindowEvent arg0) {
            	System.out.println(user.getUserName()+"准备关闭客户端...");
            	Message mess=new Message();
            	mess.setUser(user);
            	mess.setSender(user.getUserName());
            	mess.setRecevier("Server");
            	mess.setMessageType(MessageType.UESR_EXIT_SERVER_THREAD_CLOSE);
            	ObjectOutputStream oos;
            	try {
            		oos=new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
            		oos.writeObject(mess);
            	}catch(IOException e) {
            		e.printStackTrace();
            	}
            	System.exit(0);
            }
        });

    }
    public void showAllRequest(String allFriendRequest) {
        String[] myFriendRequest = allFriendRequest.split(" ");
        YYChatLogger.debug("显示好友请求 count=" + (myFriendRequest.length-1));
        requestListPanel.removeAll();
        requestListPanel.setLayout(new BoxLayout(requestListPanel, BoxLayout.Y_AXIS));
        requestLabel = new JLabel[myFriendRequest.length]; // 初始化数组

        for (int i = 1; i < myFriendRequest.length; i++) {
            ImageIcon requestIcon = new ImageIcon("images/tortoise.gif");
            Image reqImg = requestIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
            requestLabel[i] = new JLabel(myFriendRequest[i], new ImageIcon(reqImg), JLabel.LEFT);
            requestLabel[i].setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
            requestLabel[i].setForeground(COLOR_TEXT);
            requestLabel[i].setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 0, 0, 0),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
            requestLabel[i].setOpaque(true);
            requestLabel[i].setBackground(COLOR_CARD);
            
            requestLabel[i].addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) { // 双击检测
                        int response = JOptionPane.showConfirmDialog(null, 
                                "你是否同意 " + ((JLabel)e.getSource()).getText() + " 的好友请求？", 
                                "好友请求", 
                                JOptionPane.YES_NO_OPTION);
                        String newFriend = ((JLabel)e.getSource()).getText();
                        int index = newFriend.indexOf("#");
                        if (index != -1) {
                            String number = newFriend.substring(index + 1);
                            newFriend = number;
                        }

                        if (response == JOptionPane.YES_OPTION) {
                            // 用户同意好友请求的逻辑
                            System.out.println("用户同意了好友请求");
                            Message mess = new Message();
                            
                            mess.setMessageType(MessageType.FRIEND_REQUEST_ACCEPT);
                            mess.setUser(user);
                            mess.setSender(String.valueOf(user.getUserID()));
                            mess.setContent(newFriend);
                            mess.setRecevier("Server");
                            ObjectOutputStream oos = null;
                            try {
                                oos = new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
                                oos.writeObject(mess);
                            } catch (IOException e1) {
                                e1.printStackTrace();
                            }
                        } else {
                            // 用户拒绝好友请求的逻辑
                            System.out.println("用户拒绝了好友请求");
                            Message mess = new Message();
                            mess.setMessageType(MessageType.FRIEND_REQUEST_UNACCEPT);
                            mess.setUser(user);
                            mess.setSender(String.valueOf(user.getUserID()));
                            mess.setContent(newFriend);
                            mess.setRecevier("Server");
                            ObjectOutputStream oos = null;
                            try {
                                oos = new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
                                oos.writeObject(mess);
                            } catch (IOException e1) {
                                e1.printStackTrace();
                            }
                        }
                    }
                }
            });

            requestListPanel.add(requestLabel[i]);
        }

        requestListPanel.revalidate();
    }

    public void showAllFriend(String allFriend) {
    	String[] myFriend=allFriend.split(" ");
    	YYChatLogger.debug("显示好友列表 count=" + (myFriend.length-1));
    	friendListPanel.removeAll();
    	friendListPanel.setLayout(new BoxLayout(friendListPanel, BoxLayout.Y_AXIS));
	      for(int i=1;i<myFriend.length;i++) {
	    	String imageStr="images/"+i%6+".jpg";
	    	ImageIcon imageIcon = new ImageIcon(imageStr);
	    	Image img = imageIcon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
	    	friendLabel[i] = new JLabel(myFriend[i], new ImageIcon(img), JLabel.LEFT);
	    	friendLabel[i].setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
	    	friendLabel[i].setForeground(COLOR_TEXT);
	    	friendLabel[i].setBorder(BorderFactory.createCompoundBorder(
	    	    BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER),
	    	    BorderFactory.createEmptyBorder(8, 12, 8, 12)
	    	));
	    	friendLabel[i].setOpaque(true);
	    	friendLabel[i].setBackground(COLOR_CARD);
	    	friendLabel[i].addMouseListener(this);
	    	friendListPanel.add(friendLabel[i]);
	      }

	      // Empty state message
	      if(myFriend.length <= 1) {
	          JLabel emptyLabel = new JLabel("暂无好友，点击上方添加", JLabel.CENTER);
	          emptyLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
	          emptyLabel.setForeground(COLOR_TEXT_SECONDARY);
	          emptyLabel.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
	          friendListPanel.add(emptyLabel);
	      }
	    friendListPanel.revalidate();
    }
    
    public void activeNewOnlineFriendIcon(String newOnlineFriend) {
    	this.friendLabel[Integer.valueOf(newOnlineFriend)].setEnabled(true);
    }
    
    public void activeOnlineFriendIcon(Message mess) {
    	String onlineFriend=mess.getContent();
    	String[] onlineFriendName=onlineFriend.split(" ");
    	for(int i=1;i<onlineFriendName.length;i++) {
    		this.friendLabel[Integer.valueOf(onlineFriendName[i])].setEnabled(true);
    	}
    }
    public void refreshPanel(User user) {
    	this.setTitle(user.getUserName()+"的好友列表");
    	this.repaint();
    }
    public void getFriendRequest() {
    	Message mess = new Message();
        mess.setUser(user);
        mess.setSender(String.valueOf(user.getUserID()));
        mess.setRecevier("Server");
        mess.setMessageType(MessageType.FRIEND_REQUEST);
        ObjectOutputStream oos = null;
        try {
            oos = new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
            oos.writeObject(mess);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void actionPerformed(ActionEvent arg0) {// 按钮点击事件处理方法
        if (arg0.getSource() == addFriendButton) {
            String newFriend = JOptionPane.showInputDialog("请输入新好友的ID：");
            if (newFriend != null) {
                // Check: can't add self
                if (newFriend.equals(String.valueOf(user.getUserID()))) {
                    YYChatLogger.warn("尝试添加自己为好友");
                    JOptionPane.showMessageDialog(this, "不能添加自己为好友！");
                    return;
                }
                YYChatLogger.info("发送添加好友请求 targetID=" + newFriend);
                Message mess = new Message();
                mess.setUser(user);
                mess.setSender(String.valueOf(user.getUserID()));
                mess.setRecevier(newFriend);
                mess.setContent(newFriend);
                mess.setMessageType(MessageType.ADD_NEW_FRIEND);
                ObjectOutputStream oos = null;
                try {
                    oos = new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
                    oos.writeObject(mess);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
            
        if (arg0.getSource() == myFriendButton2) {
            YYChatLogger.debug("切换面板: cardFriend");
            cardlayout.show(this.getContentPane(), "cardFriend"); // 显示好友面板
        }
        if (arg0.getSource() == friendRequestButton1) {
        	getFriendRequest();
            YYChatLogger.debug("切换面板: cardRequest");
            cardlayout.show(this.getContentPane(), "cardRequest"); // 显示请求面板
        }
        if (arg0.getSource() == userInfoButton1||arg0.getSource() ==userInfoButton2) {
        	YYChatLogger.debug("打开个人信息面板");
        	SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    UserInfoPanel uip = new UserInfoPanel(user);
                }
                });
        }
    }

    public void mouseClicked(MouseEvent arg0) {// 鼠标点击事件处理方法
        if (arg0.getClickCount() == 2) {
            JLabel jl = (JLabel) arg0.getSource();
            String toName = jl.getText();
            YYChatLogger.info("打开聊天窗口 with=" + toName);
            int index = toName.indexOf("#");
            if (index != -1) {
                String number = toName.substring(index + 1);
                toName = number;
            }
            FriendChat fc=new FriendChat(String.valueOf(user.getUserID()),toName," 和 " + jl.getText() + " 的聊天界面");
            hmFriendChat.put(String.valueOf(user.getUserID())+"to"+toName, fc);
            // Load pending messages
            String chatKey = String.valueOf(user.getUserID()) + "to" + toName;
            List<Message> pending = ClientRecevierThread.pendingMessages.get(chatKey);
            if (pending != null) {
                YYChatLogger.debug("加载待发消息 count=" + pending.size());
                for (Message pendingMsg : pending) {
                    fc.append(pendingMsg);
                }
                pending.clear();
            }
            // Clear notification in title
            this.setTitle(this.getTitle().replace("[新消息!] ", ""));
        }
    }

    public void mouseEntered(MouseEvent arg0) {// 鼠标进入事件处理方法
        JLabel jl = (JLabel) arg0.getSource();
        jl.setBackground(COLOR_HOVER);
        jl.setOpaque(true);
        jl.setForeground(COLOR_PRIMARY);
    }

    public void mouseExited(MouseEvent arg0) {// 鼠标退出事件处理方法
        JLabel jl = (JLabel) arg0.getSource();
        jl.setBackground(COLOR_CARD);
        jl.setOpaque(true);
        jl.setForeground(COLOR_TEXT);
    }

    public void mousePressed(MouseEvent arg0) {
    }

    public void mouseReleased(MouseEvent arg0) {
    }
}

    

