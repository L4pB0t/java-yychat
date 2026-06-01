package com.yychat.view;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import com.yychat.control.YychatClientConnection;
import com.yychat.model.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class RegisterWindow extends JFrame {

	private static final long serialVersionUID = 1L;
	private static final Color COLOR_PRIMARY = new Color(59, 130, 246);
	private static final Color COLOR_PRIMARY_HOVER = new Color(37, 99, 235);
	private static final Color COLOR_BG = new Color(248, 250, 252);
	private static final Color COLOR_INPUT_BORDER = new Color(203, 213, 225);
	private static final Color COLOR_TEXT = new Color(30, 41, 59);
	private static final Color COLOR_TEXT_LIGHT = new Color(100, 116, 139);
	private JLabel bq_North;                                 // 顶部logo  模块
	private JLabel label_user, label_pwd, label_confim_pwd;  // 用户名, 密码, 确认密码  提示
	private JButton btn_regist;                              // 注册按钮
	private JTextField txt_user;                             // 用户名 输入框
	private JPasswordField txt_pwd, txt_confim_pwd;          // 密码,确认密码输入框
	private JTabbedPane choose;                              // 蓝色边框
	private JPanel jp_Center, jp_South;   
	@SuppressWarnings("unused")
	private ClientLogin cl;

	
	public RegisterWindow() {
	/* 顶部logo栏 */
		// 插入顶部logo
		ImageIcon logo = new ImageIcon("images/QQlogo4.png");
		logo.setImage(logo.getImage().getScaledInstance(350, 285,
				Image.SCALE_DEFAULT));
		bq_North = new JLabel(logo);   // 存放上方logo
		bq_North.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

	/* 底部注册栏 */
		jp_South = new JPanel();    // 存放下方组件
		btn_regist = new JButton("注 册");
		btn_regist.setPreferredSize(new Dimension(220, 42));
		btn_regist.setBackground(COLOR_PRIMARY);
		btn_regist.setForeground(Color.WHITE);
		btn_regist.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btn_regist.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseEntered(java.awt.event.MouseEvent evt) {
				btn_regist.setBackground(COLOR_PRIMARY_HOVER);
			}
			public void mouseExited(java.awt.event.MouseEvent evt) {
				btn_regist.setBackground(COLOR_PRIMARY);
			}
		});
		jp_South.add(btn_regist);

		
     /* 中间 输入栏组件 */
		label_user = new JLabel("用户名", JLabel.CENTER);
		label_user.setForeground(COLOR_TEXT);
		txt_user = new JTextField();
		txt_user.setPreferredSize(new Dimension(200, 36));
		txt_user.setBackground(Color.WHITE);
		txt_user.setForeground(COLOR_TEXT);
		txt_user.putClientProperty("JTextField.placeholderText", "请输入用户名");

		label_pwd = new JLabel("密   码", JLabel.CENTER);
		label_pwd.setForeground(COLOR_TEXT);
		txt_pwd = new JPasswordField();
		txt_pwd.setPreferredSize(new Dimension(200, 36));
		txt_pwd.setBackground(Color.WHITE);
		txt_pwd.setForeground(COLOR_TEXT);
		txt_pwd.putClientProperty("JTextField.placeholderText", "请输入密码");

		label_confim_pwd = new JLabel("确认密码", JLabel.CENTER);
		label_confim_pwd.setForeground(COLOR_TEXT);
		txt_confim_pwd = new JPasswordField();
		txt_confim_pwd.setPreferredSize(new Dimension(200, 36));
		txt_confim_pwd.setBackground(Color.WHITE);
		txt_confim_pwd.setForeground(COLOR_TEXT);
		txt_confim_pwd.putClientProperty("JTextField.placeholderText", "请再次输入密码");
		
		// 密码强度提示
		JLabel hintLabel = new JLabel("密码长度6-20位", JLabel.CENTER);
		hintLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 11));
		hintLabel.setForeground(COLOR_TEXT_LIGHT);

		jp_Center = new JPanel();
		choose = new JTabbedPane();
		choose.add("用户注册", jp_Center);

		// 添加组件
		jp_Center.setLayout(new GridLayout(8, 3));
		jp_Center.add(new JLabel());
		jp_Center.add(new JLabel());
		jp_Center.add(new JLabel());
		jp_Center.add(label_user);
		jp_Center.add(txt_user);
		jp_Center.add(new JLabel());
		jp_Center.add(new JLabel());
		jp_Center.add(new JLabel());
		jp_Center.add(new JLabel());
		jp_Center.add(label_pwd);
		jp_Center.add(txt_pwd);
		jp_Center.add(new JLabel());
		jp_Center.add(new JLabel());
		jp_Center.add(new JLabel());
		jp_Center.add(new JLabel());
		jp_Center.add(label_confim_pwd);
		jp_Center.add(txt_confim_pwd);
		jp_Center.add(new JLabel());
		jp_Center.add(new JLabel());
		jp_Center.add(hintLabel);
		jp_Center.add(new JLabel());
		jp_Center.add(new JLabel());
		jp_Center.add(new JLabel());
		jp_Center.add(new JLabel());
		
			
	/* 设置 整个页面 方位布局 */
		add(choose, BorderLayout.CENTER);
		add(bq_North, BorderLayout.NORTH);
		add(jp_South, BorderLayout.SOUTH);
		
		addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
            	SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                    	
                        cl = new ClientLogin();

                    }
                    });            
            }
        });
		
		btn_regist.addActionListener(new ActionListener() {
        	@SuppressWarnings("static-access")
			@Override
             public void actionPerformed(ActionEvent e) {
        		
        		String name = txt_user.getText().trim();
    			String password = new String(txt_pwd.getPassword()).trim();
    			String confimPwd = new String(txt_confim_pwd.getPassword()).trim();
       	      	
       	      	User user = new User();
       	      	user.setUserName(name);
       	      	user.setPassword(password);
        		user.setUserType(UserType.USER_REGISTER);
    			if ("".equals(name) || name == null) {
    				JOptionPane.showMessageDialog(null, "请输入帐号 ！！");
    				return;
    			}
    			if ("".equals(password) || password == null) {
    				JOptionPane.showMessageDialog(null, "请输入密码 ！！");
    				return;
    			}
    			if ("".equals(confimPwd) || confimPwd == null) {
    				JOptionPane.showMessageDialog(null, "请再次确认密码 ！！");
    				return;
    			}
    			if(password.length() < 6 || password.length() > 20) {
    				JOptionPane.showMessageDialog(null, "密码长度小于6或大于20  请重新输入 ! !");
    				return;
    			}
    			if(!confimPwd.equals(password)) {
    				JOptionPane.showMessageDialog(null, "密码不一致   请重新输入 ! !");
    				return;
    			}
             	if(new YychatClientConnection().registerUser(user)) {
             		JOptionPane.showMessageDialog(null,name+"用户，注册成功了！");
             		dispose();
             		SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                        	
                            cl = new ClientLogin();

                        }
                        });            
             	}else {
             		JOptionPane.showMessageDialog(null,name+"用户名重复，请重新注册！");
             	}
             }  
	});	
		// 设置窗口
		setVisible(true);
		setBounds(200, 50, 380, 550);
		setResizable(false);
		this.setLocationRelativeTo(null);
		getContentPane().setBackground(COLOR_BG);
		setTitle("用户注册");
	}
}
