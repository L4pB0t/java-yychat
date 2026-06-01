package com.yychat.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import com.yychat.control.YychatClientConnection;
import com.yychat.manager.LoginManager;
import com.yychat.model.*;
import com.yychat.util.YYChatLogger;
import java.io.*;
import java.util.HashMap;
import java.net.Socket;

public class ClientLogin extends JFrame implements ActionListener,ItemListener {
	// 定义全局内容
	public static HashMap<Integer,FriendList> hmFriendList=new HashMap<>();
	private static boolean loginRememberCheck = false;
	private static final long serialVersionUID = 1L;
    private static final String IMAGE_PATH = "images/";

    // Color scheme
    private static final Color COLOR_PRIMARY = new Color(59, 130, 246);
    private static final Color COLOR_PRIMARY_HOVER = new Color(37, 99, 235);
    private static final Color COLOR_BG = new Color(248, 250, 252);
    private static final Color COLOR_INPUT_BG = new Color(255, 255, 255);
    private static final Color COLOR_INPUT_BORDER = new Color(203, 213, 225);
    private static final Color COLOR_TEXT = new Color(30, 41, 59);
    private static final Color COLOR_TEXT_LIGHT = new Color(100, 116, 139);
    private static final Color COLOR_DANGER = new Color(239, 68, 68);
    private Timer fadeInTimer;
    private Timer fadeOutTimer;
    private float opacity = 0.0f;
	private int initialX;
    private int initialY;
    public static User user;
    
    // 定义各种组件
    JLabel backGround;
    JPanel window;
    JPanel jHead;
    JButton jbLogin, jbRegister, jbCancel;
    JPanel jBottom;
    JLabel jl1, jl2, jl3, jl4;
    JTextField jtf_User;
    JPasswordField jpf_Password;
    JButton jbClear;
    JCheckBox jc1, jcRememberPwd;
    JPanel jBody,jBody1,jBody2,jBody3;
    
 
   
    public ClientLogin() { // 构造函数，创建客户端登录界面
        LoginManager lm=new LoginManager();
        initUI();
        setUIProperties();
        addUIComponents();
        setWindowProperties();
        
        jtf_User.setText(lm.getLocUserName());
        jpf_Password.setText(lm.getLocUserPwd());
        if(!jtf_User.getText().isEmpty())
        	jcRememberPwd.setSelected(true);
    }

    private void initUI() {//初始化UI
        jbClear = new JButton("清除");
        jbClear.setForeground(COLOR_TEXT_LIGHT);
        jbClear.setContentAreaFilled(false);
        jbClear.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        jtf_User = new JTextField();
        jtf_User.setPreferredSize(new Dimension(260, 42));
        jtf_User.setForeground(COLOR_TEXT);
        jtf_User.setBackground(COLOR_INPUT_BG);
        jtf_User.putClientProperty("JTextField.placeholderText", "请输入用户ID");

        jpf_Password = new JPasswordField();
        jpf_Password.setPreferredSize(new Dimension(260, 42));
        jpf_Password.setForeground(COLOR_TEXT);
        jpf_Password.setBackground(COLOR_INPUT_BG);
        jpf_Password.putClientProperty("JTextField.placeholderText", "请输入密码");

        jcRememberPwd = new JCheckBox("记住密码");
        jcRememberPwd.setForeground(COLOR_TEXT_LIGHT);
        jcRememberPwd.setOpaque(false);

        window=(JPanel)this.getContentPane();
        window.setBackground(COLOR_BG);
        window.setLayout(new GridBagLayout());
        window.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 0, 30), 1));

        backGround=new JLabel(new ImageIcon(IMAGE_PATH + "windowbackground.jpg"));
        backGround.setSize(320,448);

        jBody = new JPanel();
        jBody.setLayout(new BoxLayout(jBody, BoxLayout.Y_AXIS));
        jBody.setPreferredSize(new Dimension(320,260));
        jBody.setOpaque(false);

        jBody1 = new JPanel();
        jBody1.setOpaque(false);

        jBody2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        jBody2.setOpaque(false);

        jBody3 = new JPanel();
        jBody3.setLayout(new BoxLayout(jBody3, BoxLayout.Y_AXIS));
        jBody3.setPreferredSize(new Dimension(320,70));
        jBody3.setOpaque(false);

        jHead = new JPanel(new BorderLayout());
        jHead.setPreferredSize(new Dimension(320,28));
        jHead.setOpaque(false);

        jbLogin = new JButton("登 录");
        jbLogin.setPreferredSize(new Dimension(260, 44));
        jbLogin.setBackground(COLOR_PRIMARY);
        jbLogin.setForeground(Color.WHITE);
        jbLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        jbLogin.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                jbLogin.setBackground(COLOR_PRIMARY_HOVER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                jbLogin.setBackground(COLOR_PRIMARY);
            }
        });

        jbRegister = new JButton("注 册");
        jbRegister.setPreferredSize(new Dimension(260, 44));
        jbRegister.setBackground(Color.WHITE);
        jbRegister.setForeground(COLOR_PRIMARY);
        jbRegister.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        jbRegister.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                jbRegister.setBackground(new Color(239, 246, 255));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                jbRegister.setBackground(Color.WHITE);
            }
        });

        jbCancel = new JButton("×");
        jbCancel.setForeground(COLOR_TEXT_LIGHT);
        jbCancel.setContentAreaFilled(false);
        jbCancel.setPreferredSize(new Dimension(32, 32));
        jbCancel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                jbCancel.setForeground(COLOR_DANGER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                jbCancel.setForeground(COLOR_TEXT_LIGHT);
            }
        });

        jBottom = new JPanel();
        jBottom.setPreferredSize(new Dimension(320,130));
        jBottom.setOpaque(false);
    }

    private void setUIProperties() {//设置UI属性
        jHead.add(jbCancel, BorderLayout.EAST);

        // Title labels in jBody3
        JLabel titleLabel = new JLabel("YY聊天", JLabel.CENTER);
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 22));
        titleLabel.setForeground(COLOR_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("欢迎回来", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        subtitleLabel.setForeground(COLOR_TEXT_LIGHT);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        jBody3.add(Box.createVerticalStrut(8));
        jBody3.add(titleLabel);
        jBody3.add(Box.createVerticalStrut(4));
        jBody3.add(subtitleLabel);
        jBody3.add(Box.createVerticalGlue());

        JLabel userIdLabel = new JLabel("用户ID");
        userIdLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        userIdLabel.setForeground(COLOR_TEXT_LIGHT);
        userIdLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel passwordLabel = new JLabel("密码");
        passwordLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        passwordLabel.setForeground(COLOR_TEXT_LIGHT);
        passwordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        jBody1.setLayout(new BoxLayout(jBody1, BoxLayout.Y_AXIS));
        jBody1.add(userIdLabel);
        jBody1.add(Box.createVerticalStrut(4));
        jBody1.add(jtf_User);
        jBody1.add(Box.createVerticalStrut(8));
        jBody1.add(passwordLabel);
        jBody1.add(Box.createVerticalStrut(4));
        jBody1.add(jpf_Password);

        jBody2.add(jbClear);
        jBody2.add(jcRememberPwd);
        jBody.add(jBody3);
        jBody.add(Box.createVerticalStrut(4));
        jBody.add(jBody1);
        jBody.add(Box.createVerticalStrut(6));
        jBody.add(jBody2);

        jBottom.setLayout(new BoxLayout(jBottom, BoxLayout.Y_AXIS));
        jBottom.add(jbLogin);
        jBottom.add(Box.createVerticalStrut(10));
        jBottom.add(jbRegister);
        jbLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        jbRegister.setAlignmentX(Component.CENTER_ALIGNMENT);
        jBottom.setOpaque(false);

        jcRememberPwd.addItemListener(this);
        jbLogin.addActionListener(this);
        jbRegister.addActionListener(this);
        jbCancel.addActionListener(this);
        jbClear.addActionListener(this);
    }

    private void addUIComponents() {//设置UI布局
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);

        // Close button at top-right
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTHEAST;
        gbc.weightx = 1.0;
        window.add(jHead, gbc);

        // Body (title + inputs)
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        window.add(jBody, gbc);

        // Bottom (buttons)
        gbc.gridy = 2;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 20, 20, 20);
        window.add(jBottom, gbc);

        this.getLayeredPane().add(backGround, Integer.valueOf(Integer.MIN_VALUE));
    }

    private void setWindowProperties() {//设置窗口属性
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setSize(320, 448);
        this.setTitle("YY聊天");
        this.setUndecorated(true); // 设置为无标题栏和边框
        this.setVisible(true);
        // 创建淡入定时器
        fadeInTimer = new Timer(50, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                opacity += 0.1f;
                if (opacity >= 1.0f) {
                    opacity = 1.0f;
                    fadeInTimer.stop();
                }
                try { setOpacity(opacity); } catch (Exception ignored) {}
            }
        });

        // 创建淡出定时器
        fadeOutTimer = new Timer(50, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                opacity -= 0.1f;
                if (opacity <= 0.0f) {
                    opacity = 0.0f;
                    fadeOutTimer.stop();
                    dispose(); // 关闭窗口
                }
                try { setOpacity(opacity); } catch (Exception ignored) {}
            }
        });

        // 淡入窗口
        fadeInTimer.start();
        // 添加鼠标事件监听器
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                initialX = e.getX();
                initialY = e.getY();
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int newX = getLocation().x + e.getX() - initialX;
                int newY = getLocation().y + e.getY() - initialY;
                setLocation(newX, newY);
            }
        });
    }


    // 主方法
    public static void main(String[] args) {
    	SwingUtilities.invokeLater(new Runnable() {
            public void run() {
            	
                try {
                    UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                YYChatLogger.init("yychat-client.log");
                YYChatLogger.info("客户端启动");
                new ClientLogin();

            }
            });            
    }
    
    public void itemStateChanged(ItemEvent e) {
    	if(e.getSource()==jcRememberPwd) {
    		if(e.getStateChange()==ItemEvent.SELECTED) {
    			loginRememberCheck = true;
    		}
    		if(e.getStateChange()==ItemEvent.DESELECTED) {
    			loginRememberCheck = false;
    		}
    	}
    }
    // 按钮点击事件处理方法
	public void actionPerformed(ActionEvent arg0) {
    	  int userID = 0;
    	  String password=null;
	      
	      if(arg0.getSource()==jbClear) {
	    	  jtf_User.setText(null);
	    	  jpf_Password.setText(null);
	      }
	      if(arg0.getSource()==jbCancel) {
	    	  fadeOutTimer.start();
	      }
          if(arg0.getSource()==jbRegister) {
        	  SwingUtilities.invokeLater(new Runnable() {
                  public void run() {
                  	
                      @SuppressWarnings("unused")
					RegisterWindow rw = new RegisterWindow();

                  }
                  });            
            	this.dispose();
            }  
            if (arg0.getSource() == jbLogin) {
	            if(!jtf_User.getText().isEmpty()){
	      	    	userID = Integer.parseInt(jtf_User.getText());
	      	    }else {
	      	    	JOptionPane.showMessageDialog(this, "账号为空，请输入账号！");
	      	    	return;
	      	    }
	      	    if(jpf_Password.getPassword().length!=0) {
	      	    	password = new String(jpf_Password.getPassword());
	      	    }else {
	      	    	JOptionPane.showMessageDialog(this, "密码为空，请输入密码！");
	      	    	return;
	      	    } 
            	user =new User();
      	      	user.setUserID(userID);
    	      	user.setPassword(password);
            	user.setUserType(UserType.USER_LOGIN_VALIDATE);
            	// NOTE: This blocks the EDT during network I/O. Known limitation.
            	Message mess=new YychatClientConnection().loginValidate1(user);
            	if(loginRememberCheck) {
            		LoginManager.saveToFile(userID, password);
            	}else
            		LoginManager.saveToFile();
            	if(mess.getMessageType().equals(MessageType.LOGIN_VALIDATE_SUCCESS)) {
            		String allFriend=mess.getContent();
            		System.out.println(user.toString());
            		
            		FriendList fl=new FriendList(user,allFriend);
            		hmFriendList.put(user.getUserID(), fl);
            		this.dispose();
            	}else {
            		JOptionPane.showMessageDialog(this, "密码错误，请重新登录！");
            	}
        }
    }
    
    public void sendMessage(Socket s,Message mess) {
    	ObjectOutputStream oos;
    	try {
    		oos=new ObjectOutputStream(s.getOutputStream());
    		oos.writeObject(mess);
    	}catch(IOException e){
    		e.printStackTrace();
    	}
    }
    
}