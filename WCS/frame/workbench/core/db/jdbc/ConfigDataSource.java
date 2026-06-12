package workbench.core.db.jdbc;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;

import javax.sql.DataSource;

import org.springframework.core.Constants;
import workbench.utils.EncryptDataSource;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class ConfigDataSource implements DataSource{

	DataSource dataSource;
	int isolationLevel = -1;
	
	public void setIsolationLevel(int level){
		this.isolationLevel = level;
	}
	
	public void setIsolationLevelName(String levelName){
		Constants consts = new Constants(Connection.class);
		setIsolationLevel(consts.asNumber(levelName).intValue());
	}
	
	public void setDataSource(DataSource dataSource){
		this.dataSource = dataSource;
	}

	public Connection getConnection() throws SQLException {
		getDataSourceUrl();
		return doConfig(dataSource.getConnection());
	}
	
	/**
	 * 获取 DataSource 的 URL
	 * @return 数据库连接 URL，如果无法获取则返回 null
	 */
	public void getDataSourceUrl() {
		// 方法1: 如果 dataSource 是 BasicDataSource 或其子类
		if (dataSource instanceof org.apache.commons.dbcp.BasicDataSource) {
			EncryptDataSource encryptDataSource = (EncryptDataSource) dataSource;
			if (encryptDataSource.getDataSouce() == null) {
				org.apache.commons.dbcp.BasicDataSource basicDS = (org.apache.commons.dbcp.BasicDataSource) dataSource;
				System.out.println("=============" + basicDS.getUrl());
			}
		}
	}


	public Connection getConnection(String username, String password) throws SQLException {
		return doConfig(dataSource.getConnection(username,password));
	}

	public int getLoginTimeout() throws SQLException {
		return dataSource.getLoginTimeout();
	}

	@Override
	public Logger getParentLogger() throws SQLFeatureNotSupportedException {
		return null;
	}

	public PrintWriter getLogWriter() throws SQLException {
		return dataSource.getLogWriter();
	}

	public void setLoginTimeout(int seconds) throws SQLException {
		dataSource.setLoginTimeout(seconds);
	}

	public void setLogWriter(PrintWriter out) throws SQLException {
		dataSource.setLogWriter(out);
	}

	protected Connection doConfig(Connection conn) throws SQLException{
		if(isolationLevel >= 0)
			conn.setTransactionIsolation(isolationLevel);
		return conn;
	}

	public <T> T unwrap(Class<T> iface) throws SQLException {
		// TODO Auto-generated method stub
		return null;
	}

	public boolean isWrapperFor(Class<?> iface) throws SQLException {
		// TODO Auto-generated method stub
		return false;
	}
	
}
