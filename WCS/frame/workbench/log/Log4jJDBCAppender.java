package workbench.log;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.Iterator;
import java.util.Vector;

import javax.sql.DataSource;

import org.apache.log4j.Layout;
import org.apache.log4j.Level;
import org.apache.log4j.PatternLayout;
import org.apache.log4j.spi.ErrorCode;
import org.apache.log4j.spi.LoggingEvent;
import org.apache.log4j.spi.ThrowableInformation;

import workbench.core.db.SQLMapService;
import workbench.core.services.BeanLoader;
import workbench.exceptions.Debug;

public class Log4jJDBCAppender extends org.apache.log4j.AppenderSkeleton 
	implements org.apache.log4j.Appender {
	
	protected DataSource ds;
	boolean isDefault=true;

	/**
	* Stores the string given to the pattern layout for conversion into a SQL
	* statement, eg: insert into LogTable (Thread, Class, Message) values
	* ("%t", "%c", "%m").
	*
	* Be careful of quotes in your messages!
	*
	* Also see PatternLayout.
	*/
	protected String sqlStatement = "";//"insert into log_message(id,log_date, logger_name, log_level,message_category,message_id,message_text,log_exception) values(next value for hibernate_sequence,?,?,?,?,?,?,?)";

	/**
	* size of LoggingEvent buffer before writting to the database.
	* Default is 3.
	*/
	protected int bufferSize = 3;

	/**
	* ArrayList holding the buffer of Logging Events.
	*/
	protected Vector buffer;

	/**
	* Helper object for clearing out the buffer
	*/
	protected Vector removes;

	public Log4jJDBCAppender() {
		super();
		buffer = new Vector(bufferSize);
		removes = new Vector(bufferSize);
		isDefault=true;
	}

	/**
	* Adds the event to the buffer.  When full the buffer is flushed.
	*/
	public void append(LoggingEvent event) {
		buffer.add(event);
		
		if (buffer.size() >= bufferSize)
		  flushBuffer();
	}

	/**
	* Override this to link with your connection pooling system.
	*
	* By default this creates a single connection which is held open
	* until the object is garbage collected.
	*/
	protected Connection getConnection() throws SQLException {
	
		if(ds == null){
			
			synchronized(this){
				ds = (DataSource)BeanLoader.getBean("dataSource");
				Debug.check(ds);
			}
		}
		return ds.getConnection();
	}

	/**
	* Closes the appender, flushing the buffer first 
	*/
	public void close()
	{
		flushBuffer();
	
		this.closed = true;
	}

	/** closes the appender before disposal */
	public void finalize() {
		close();
	}

	/**
	* JDBCAppender requires a layout.
	* */
	public boolean requiresLayout() {
		return true;
	}


	/**
	*
	*/
	public void setSql(String s) {
		isDefault=false;
		sqlStatement = s;
		/*if (getLayout() == null) {
		    this.setLayout(new PatternLayout(s));
		}
		else {
		    ((PatternLayout)getLayout()).setConversionPattern(s);
		}*/
	}

	/**
	* Returns pre-formated statement eg: insert into LogTable (msg) values ("%m")
	*/
	public String getSql() {
		return sqlStatement;
	}

	public void setBufferSize(int newBufferSize) {
		bufferSize = newBufferSize;
		buffer.ensureCapacity(bufferSize);
		removes.ensureCapacity(bufferSize);
	}

	public int getBufferSize() {
		return bufferSize;
	}

	/**
	* loops through the buffer of LoggingEvents, gets a
	* sql string from getLogStatement() and sends it to execute().
	* Errors are sent to the errorHandler.
	*
	* If a statement fails the LoggingEvent stays in the buffer!
	*/
	public synchronized void flushBuffer() {
		Connection conn = null; 
		try{
			conn = getConnection();
			//Do the actual logging
			removes.ensureCapacity(buffer.size());
			for (Iterator i = buffer.iterator(); i.hasNext();) {
			  try {
			    LoggingEvent logEvent = (LoggingEvent)i.next();
			    doLog(conn,logEvent);
			    removes.add(logEvent);
			  }
			  catch (SQLException e) {
			    errorHandler.error("log.err_fail_to_log", e,
					   ErrorCode.FLUSH_FAILURE);
			  }
			}
		}catch(Exception e){
		    errorHandler.error("log.err_fail_flush_buffer", e,
					   ErrorCode.FLUSH_FAILURE);			
		}finally{
			if(conn != null){
				try{
					conn.close();
				}catch(Exception e){}
			}
		}
		
		// remove from the buffer any events that were reported
		buffer.removeAll(removes);
		
		// clear the buffer of reported events
		removes.clear();
	}

public Layout getLayout(){
	if(layout == null)
		layout = new PatternLayout("%m");
	return layout;
}

String getLevelString(LoggingEvent event){
	Level level = event.getLevel();
	if(level.toInt()>Level.FATAL_INT)
		return "6-OFF";
	if(level.isGreaterOrEqual(Level.FATAL))
		return "5-FATAL";
	if(level.isGreaterOrEqual(Level.ERROR))
		return "4-ERROR";
	if(level.isGreaterOrEqual(Level.WARN))
		return "3-WARN";
	if(level.isGreaterOrEqual(Level.INFO))
		return "2-INFO";
	if(level.isGreaterOrEqual(Level.DEBUG))
		return "1-DEBUG";
	return "0-ALL";
}

protected void doLog(Connection conn, LoggingEvent event) throws SQLException{
	Date logDate = new Timestamp(event.timeStamp);
	String loggerName = event.getLoggerName();
	String logLevel = getLevelString(event);
	String message = getLayout().format(event);
	if(message.length() > 2000/3)
		message = message.substring(0,2000/3);
	String msgCategory = "";
	if(message.charAt(0) == '['){
		int pos = message.indexOf(']');
		if(pos > 0 && pos < 50){
			msgCategory = message.substring(1,pos);
			message = message.substring(pos+1);
		}
	}
	String msgId = "";
	int pos = message.indexOf("::");
	if(pos > 0){
		msgId = message.substring(0,pos);
		if(msgId.length() > 50)
			msgId = msgId.substring(0,50);
		message = message.substring(pos+2);
	}
	String exception = "";
	ThrowableInformation err = event.getThrowableInformation();
	if(err != null){
		String[] rep = err.getThrowableStrRep();
		StringBuffer buf = new StringBuffer();
		int i,n=rep.length;
		for(i=0;i<n;i++){
			buf.append(rep[i]).append("\r\n");
		}
		exception = buf.toString();
		if(exception.length() > 4000/3)
			exception = exception.substring(0,4000/3);
	}

	PreparedStatement stm = null; 
	if(isDefault)
		sqlStatement =SQLMapService.getSQLByName("insertLogMsg");
	try{
		stm = conn.prepareStatement(sqlStatement);
		stm.setObject(1,logDate);
		stm.setObject(2,loggerName);
		stm.setObject(3,logLevel);
		stm.setObject(4,msgCategory);
		stm.setObject(5,msgId);
		stm.setObject(6,message);
		stm.setObject(7,exception);
		stm.execute();
	}catch(SQLException e){
		System.out.println(exception);
		e.printStackTrace();
		throw e;
	}finally{
		if(stm != null){
			try{ stm.close(); }catch(Exception e){}
		}	
	}
}

}


