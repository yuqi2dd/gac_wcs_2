package workbench.core.db.monitor;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Map;
import java.util.logging.Logger;

import javax.sql.DataSource;

import workbench.core.db.jdbc.IConnectionProxy;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-7
 */
public class MonitorDataSource implements DataSource{
	DataSource dataSource;
	Map activeConnections = new Hashtable();
	Map waitingRequest = new Hashtable();
	boolean monitoring = true;
	boolean logStatement = false;
	
	public void setDataSource(DataSource dataSource){
		this.dataSource = dataSource;
	}
	
	public boolean isMonitoring(){
		return monitoring;
	}
	
	public void setMonitoring(boolean monitoring){
		this.monitoring = monitoring;
	}
	
	public void setLogStatement(boolean logStatement){
		this.logStatement = logStatement;
	}
	
	public DataSource getDataSource(){
		return dataSource;
	}
	
	public void closeActiveConnections(){
		Map conns = getActiveConnections();
		Iterator it = conns.entrySet().iterator();
		while(it.hasNext()){
			Map.Entry entry = (Map.Entry)it.next();
			Connection conn = (Connection)entry.getKey();
			try{
				conn.close();
			}catch(Exception e){
				e.printStackTrace();
			}
		}
	}
	
	String getStackTrace(){
		Exception e = new Exception();
		StringWriter out = new StringWriter();
		e.printStackTrace(new PrintWriter(out));
		return out.toString();
	}

	public Connection getConnection() throws SQLException {
		if(monitoring){
			Object o = new Object();
			String stack = getStackTrace();
			waitingRequest.put(o,getStackTrace());
			try{
				return wrapConnection(dataSource.getConnection(),stack);
			}finally{
				waitingRequest.remove(o);
			}
		}else{
			return dataSource.getConnection();
		}
	}

	public Connection getConnection(String username, String password) throws SQLException {
		if(monitoring){
			Object o = new Object();
			String stack = getStackTrace();
			waitingRequest.put(o,getStackTrace());
			try{
				return wrapConnection(dataSource.getConnection(username, password),stack);
			}finally{
				waitingRequest.remove(o);
			}
		}else{
			return dataSource.getConnection(username,password);
		}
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
	
	public Map getActiveConnections(){
		synchronized(activeConnections){
			return new HashMap(activeConnections);
		}
	}
	
	public int getActiveConnectionSize(){
		return activeConnections.size();
	}
	
	public Map getWaitingRequests(){
		synchronized(waitingRequest){
			return new HashMap(waitingRequest);
		}
	}
	
	public int getWaitingRequestSize(){
		return waitingRequest.size();
	}
	
	Connection wrapConnection(Connection conn, String stack){
		if(monitoring){
			Connection ret = (Connection)Proxy.newProxyInstance(
					IConnectionProxy.class.getClassLoader(),
					new Class[] {IConnectionProxy.class,Connection.class},
					new MonitorConnection(conn));
			MonitorLog log = new MonitorLog();
			log.createTimeStack = stack;
			activeConnections.put(ret,log);
			return ret;
		}else{
			return conn;
		}
	}
	

	class MonitorConnection implements InvocationHandler{
		
		Connection target;
		
		private MonitorConnection(Connection target){
			this.target = target;
		}
		
		public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
			// Invocation on ConnectionProxy interface coming in...

			String methodName = method.getName();
			if (methodName.equals("getTargetConnection")) {
				// Handle getTargetConnection method: return underlying Connection.
				return this.target;
			}
			else if (methodName.equals("equals")) {
				// Only consider equal when proxies are identical.
				return (proxy == args[0] ? Boolean.TRUE : Boolean.FALSE);
			}
			else if (methodName.equals("hashCode")) {
				// Use hashCode of Connection proxy.
				return new Integer(hashCode());
			}else if(methodName.equals("prepareStatement")){
				if(logStatement){
					String sql = (String)args[0];
					MonitorLog log = (MonitorLog)activeConnections.get(proxy);
					log.latestSql = sql;
					log.latestStack = getStackTrace();
					log.sqlHistory.add(sql);
				}
			}else if(methodName.equals("createStatement")){
				if(logStatement){
					String stack = getStackTrace();
					MonitorLog log = (MonitorLog)activeConnections.get(proxy);
					log.latestSql = null;
					log.latestStack = stack;
					log.sqlHistory.add(stack);
				}
			}
			else if (methodName.equals("close")) {
				activeConnections.remove(proxy);
				//return null;
			}

			// Invoke method on target Connection.
			try {
				Object retVal = method.invoke(this.target, args);
				if(methodName.equals("isClosed")){
					if(Boolean.TRUE.equals(retVal)){
						activeConnections.remove(proxy);
					}
				}
				return retVal;
			}
			catch (InvocationTargetException ex) {
				ex.getTargetException().printStackTrace();
				throw ex.getTargetException();
			}
		}	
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