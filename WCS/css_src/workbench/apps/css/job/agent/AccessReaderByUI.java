package workbench.apps.css.job.agent;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class AccessReaderByUI extends JFrame implements AccessReader {

	private static final long serialVersionUID = 7653710630298269495L;

	private int defaultWidth = 300, defaultHeight = 200;

	private String title = "权限验证";

	private String userName = null;
	private String password = null;
	private String ipAddress = null;
	private String dbPort = null;
	private String dbName = null;

	public AccessReaderByUI() {
		super();
		this.initialize();
		this.setVisible(true);
	}

	private void initialize() {
		
		JLabel dbHostLabel = new JLabel("数据库地址: ");
		final JTextField dbHostField = new JTextField();

		JLabel dbPortLabel = new JLabel("数据库端口: ");
		final JTextField dbPortField = new JTextField();

		JLabel dbNameLabel = new JLabel("数据库名称: ");
		final JTextField dbNameField = new JTextField();

		JLabel usernameLabel = new JLabel("用户名称: ");
		final JTextField usernameField = new JTextField();

		JLabel passwordLabel = new JLabel("用户密码: ");
		final JPasswordField passwordField = new JPasswordField();

		JLabel validateLabel = new JLabel("确认密码: ");
		final JPasswordField validateField = new JPasswordField();

		JButton submitButton = new JButton("确定");

		this.getContentPane().setLayout(new GridLayout(7, 1));

		JPanel dbHostPane = new JPanel(new BorderLayout());
		dbHostPane.add(dbHostLabel, BorderLayout.WEST);
		dbHostPane.add(dbHostField, BorderLayout.CENTER);
		this.getContentPane().add(dbHostPane);
		
		JPanel dbPortPane = new JPanel(new BorderLayout());
		dbPortPane.add(dbPortLabel, BorderLayout.WEST);
		dbPortPane.add(dbPortField, BorderLayout.CENTER);
		this.getContentPane().add(dbPortPane);
		
		JPanel dbNamePane = new JPanel(new BorderLayout());
		dbNamePane.add(dbNameLabel, BorderLayout.WEST);
		dbNamePane.add(dbNameField, BorderLayout.CENTER);
		this.getContentPane().add(dbNamePane);

		JPanel usernamePane = new JPanel(new BorderLayout());
		usernamePane.add(usernameLabel, BorderLayout.WEST);
		usernamePane.add(usernameField, BorderLayout.CENTER);
		this.getContentPane().add(usernamePane);

		JPanel passwordPane = new JPanel(new BorderLayout());
		passwordPane.add(passwordLabel, BorderLayout.WEST);
		passwordPane.add(passwordField, BorderLayout.CENTER);
		this.getContentPane().add(passwordPane);

		JPanel validatePane = new JPanel(new BorderLayout());
		validatePane.add(validateLabel, BorderLayout.WEST);
		validatePane.add(validateField, BorderLayout.CENTER);
		this.getContentPane().add(validatePane);

		JPanel submitPane = new JPanel(new BorderLayout());
		submitPane.add(submitButton, BorderLayout.CENTER);
		this.getContentPane().add(submitPane);

		submitButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {

				String ipaddress = dbHostField.getText();
				if (ipaddress == null || ipaddress.length() == 0) {
					JOptionPane.showMessageDialog(null, "数据库地址为空!");
					return;
				}

				String dbport = dbPortField.getText();
				if (dbport == null || dbport.length() == 0) {
					JOptionPane.showMessageDialog(null, "数据库端口为空!");
					return;
				}

				String dbname = dbNameField.getText();
				if (dbname == null || dbname.length() == 0) {
					JOptionPane.showMessageDialog(null, "数据库名称为空!");
					return;
				}

				String password1st = String.copyValueOf(passwordField.getPassword());
				String password2nd = String.copyValueOf(validateField.getPassword());
				if (!password2nd.equals(password1st)) {
					JOptionPane.showMessageDialog(null, "密码输入不匹配!");
					return;
				}

				String username = usernameField.getText();
				if (username == null || username.length() == 0) {
					JOptionPane.showMessageDialog(null, "用户名称为空!");
					return;
				}

				ipAddress = ipaddress;
				dbPort = dbport;
				dbName = dbname;
				userName = username;
				password = password1st;

				setVisible(false);

			}
		});

		this.setSize(this.defaultWidth, this.defaultHeight);
		this.setLocationRelativeTo(null);
		this.setResizable(false);
		this.setTitle(this.title);

	}

	private boolean showFlag = false;

	public void show() {
		if (this.showFlag)
			throw new RuntimeException("实例无效!");
		this.showFlag = true;
		super.show();
		while (this.isVisible()) {
			try {
				Thread.sleep(1000L);
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
	}

	public String getUserName() {
		return this.userName;
	}

	public String getPassword() {
		return this.password;
	}

	public String getIpAddress() {
		return this.ipAddress;
	}

	public String getDbPort() {
		return this.dbPort;
	}

	public String getDbName() {
		return this.dbName;
	}

}
