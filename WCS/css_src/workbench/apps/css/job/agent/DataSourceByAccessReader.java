package workbench.apps.css.job.agent;

import java.util.regex.Pattern;

import org.apache.commons.dbcp.BasicDataSource;

public class DataSourceByAccessReader extends BasicDataSource {

	private AccessReader accessReader = null;

	public void init() {

		this.validateListener();

		String ipaddress = accessReader.getIpAddress();
		String dbport = accessReader.getDbPort().trim();
		String dbname = accessReader.getDbName().trim();

		super.setUsername(accessReader.getUserName());
		super.setPassword(accessReader.getPassword());

		super.setUrl("jdbc:oracle:thin:@" + ipaddress + ":" + dbport + "/" + dbname);
	}

	public void setAccessReader(AccessReader accessReader) {
		this.accessReader = accessReader;
	}

	private void validateListener() {

		String username = accessReader.getUserName();
		if (username == null || username.trim().length() == 0)
			throw new RuntimeException("用户名不能为空!");

		String password = accessReader.getPassword();
		if (password == null || password.trim().length() == 0)
			throw new RuntimeException("密码不能为空!");

		String ipaddress = accessReader.getIpAddress();
		if (ipaddress == null || ipaddress.trim().length() == 0)
			throw new RuntimeException("数据库地址不能为空!");

		String dbport = accessReader.getDbPort();
		if (dbport == null || dbport.trim().length() == 0)
			throw new RuntimeException("数据库端口不能为空!");

		String dbname = accessReader.getDbName();
		if (dbname == null || dbname.trim().length() == 0)
			throw new RuntimeException("数据库名称不能为空!");

		try {
			Integer.parseInt(dbport);
		} catch (NumberFormatException e) {
			throw new RuntimeException("数据库端口非数字!");
		}

		String regex = "([1-9]|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])(\\.(\\d|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])){3}";
		if (!Pattern.matches(regex, ipaddress))
			throw new RuntimeException("数据库地址无效!");

	}

}
