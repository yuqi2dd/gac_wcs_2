package workbench.log;

import java.io.File;
import java.io.IOException;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Vector;

import javax.sql.DataSource;

import org.apache.log4j.FileAppender;
import org.apache.log4j.Layout;
import org.apache.log4j.Level;
import org.apache.log4j.PatternLayout;
import org.apache.log4j.helpers.LogLog;
import org.apache.log4j.spi.ErrorCode;
import org.apache.log4j.spi.LoggingEvent;

import workbench.core.java.util.WorkbenchConfig;

public class Log4BatchJob_BizAppender extends FileAppender implements
		org.apache.log4j.Appender {

	protected DataSource ds;
	boolean isDefault = true;

	protected String caseTypeId = "0001";

	/**
	 * size of LoggingEvent buffer before writting to the database. Default is
	 * 3.
	 */
	protected int bufferSize = 1;

	/**
	 * ArrayList holding the buffer of Logging Events.
	 */
	protected Vector buffer;

	protected  String bizeDateStr = "2008_01_01";

	//protected static boolean backup = false;
	

	protected String defaultFile = "batch_job.log";

	protected String suffix = "batch_job";
	
	protected String extendFileType="_Biz.log";
	
	protected String subPath="Biz";
	//protected String filename=null;
	protected Level levelObj=Level.WARN;
	protected String path = WorkbenchConfig.getWorkbenchPath("LOG"+File.separator+caseTypeId+File.separator+subPath);
	
	  public void setFile(String file) {
		    // Trim spaces from both ends. The users probably does not want
		    // trailing spaces in file names.
		   // String val = file.trim();
		    bizeDateStr = format.format(new Date());
		    fileName =path+File.separator+suffix + bizeDateStr+extendFileType;
		    File fileObj=new File(path);
		    if(!fileObj.exists()){
		    	fileObj.mkdirs();
		    }
      }

	

	protected SimpleDateFormat format = new SimpleDateFormat("yyyy_MM_dd");

	/**
	 * Helper object for clearing out the buffer
	 */
	protected Vector removes;

	public Log4BatchJob_BizAppender() {
		
		buffer = new Vector(bufferSize);
		removes = new Vector(bufferSize);
		isDefault = true;
		bizeDateStr = format.format(new Date());
		fileName=path+File.separator+suffix + bizeDateStr+extendFileType;
		
	}

	public Log4BatchJob_BizAppender(Layout layout, String filename)
			throws IOException {
		filename=path+File.separator+filename;
		this.layout=layout;
		fileName=filename+extendFileType;
		bizeDateStr = format.format(new Date());
		super.setFile(fileName, true, false, bufferSize);
	}

	public Log4BatchJob_BizAppender(Layout layout, String filename, boolean append)
			throws IOException {
		this.layout = layout;
		filename=path+File.separator+filename;
		fileName=filename+extendFileType;
		bizeDateStr = format.format(new Date());
		super.setFile(fileName, append, false, bufferSize);
	}

	public Log4BatchJob_BizAppender(Layout layout, String filename, boolean append,
			boolean bufferedIO, int bufferSize) throws IOException {
		this.layout = layout;
		filename=path+File.separator+filename;
		fileName=filename+extendFileType;
		bizeDateStr = format.format(new Date());
		super.setFile(fileName, append, bufferedIO, bufferSize);
	}

	/**
	 * Adds the event to the buffer. When full the buffer is flushed. only ERROR
	 * or FATAL can be logged
	 */
	public void append(LoggingEvent event) {
		if (event.getLevel().equals(getLevel())) {
			buffer.add(event);
		}
		if (buffer.size() >= bufferSize)
			flushBuffer();
	}

	/**
	 * Closes the appender, flushing the buffer first
	 */
	public void close() {
		flushBuffer();

		this.closed = true;
	}

	/** closes the appender before disposal */
	public void finalize() {
		close();
	}

	/**
	 * JDBCAppender requires a layout.
	 */
	public boolean requiresLayout() {
		return true;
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
	 * loops through the buffer of LoggingEvents, gets a sql string from
	 * getLogStatement() and sends it to execute(). Errors are sent to the
	 * errorHandler.
	 * 
	 * If a statement fails the LoggingEvent stays in the buffer!
	 */
	public synchronized void initToday(Date date) {
		if (!bizeDateStr.equals(format.format(date))) {
			bizeDateStr = format.format(date);
			closeFile();
			//backupToFile();
			fileName =path+File.separator+suffix + bizeDateStr+extendFileType;
			//reset();
			try{
				setFile(fileName, false, bufferedIO, bufferSize);
			}catch(IOException e) {
			      LogLog.error("setFile("+fileName+", false) call failed.", e);	
			 }
			
		}
	}

	public  void backupToFile() {
		File file = new File(this.path);
		File destFile = null;
		if (file.exists()) {
			file = new File(getFile());
			destFile = new File(this.path, this.suffix + bizeDateStr+extendFileType);
			if(!destFile.exists())
			    file.renameTo(destFile);
			else
			{
				destFile.delete();
				file.renameTo(destFile);
			}
		} else {
			file.mkdirs();
		}

	}
    
	public synchronized void flushBuffer() {
		if (!checkEntryConditions()) {
			return;
		}

		try {
			// Do the actual logging
			removes.ensureCapacity(buffer.size());
			for (Iterator i = buffer.iterator(); i.hasNext();) {
				try {
					LoggingEvent logEvent = (LoggingEvent) i.next();
					initToday(new Timestamp(logEvent.timeStamp));
					super.subAppend(logEvent);
					// doLog(conn,logEvent);
					removes.add(logEvent);
				} catch (Exception e) {
					errorHandler.error("log.err_fail_to_log", e,
							ErrorCode.GENERIC_FAILURE);
				}
			}
		} catch (Exception e) {
			errorHandler.error("log.err_fail_flush_buffer", e,
					ErrorCode.GENERIC_FAILURE);
		}

		// remove from the buffer any events that were reported
		buffer.removeAll(removes);
		// clear the buffer of reported events
		removes.clear();
	}

	public Layout getLayout() {
		if (layout == null)
			layout = new PatternLayout("%c %d{yyyy_MM_dd HH:mm:ss} %m");
		return layout;
	}

	String getLevelString(LoggingEvent event) {
		Level level = event.getLevel();
		if (level.toInt() > Level.FATAL_INT)
			return "6-OFF";
		if (level.isGreaterOrEqual(Level.FATAL))
			return "5-FATAL";
		if (level.isGreaterOrEqual(Level.ERROR))
			return "4-ERROR";
		if (level.isGreaterOrEqual(Level.WARN))
			return "3-WARN";
		if (level.isGreaterOrEqual(Level.INFO))
			return "2-INFO";
		if (level.isGreaterOrEqual(Level.DEBUG))
			return "1-DEBUG";
		return "0-ALL";
	}


	public String getCaseTypeId() {
		return caseTypeId;
	}

	public void setCaseTypeId(String caseTypeId) {
		this.caseTypeId = caseTypeId;
	}

	public  String getBizeDateStr() {
		return bizeDateStr;
	}

	public String getSubPath() {
		return subPath;
	}

	public void setSubPath(String subPath) {
		this.subPath = subPath;
	}
	public void setLevelStr(String level){
		if(level.trim().toLowerCase().equals("error")){
			levelObj=Level.ERROR;
		}else if(level.trim().toLowerCase().equals("warn")){
			levelObj=Level.WARN;
		}else if(level.trim().toLowerCase().equals("info")){
			levelObj=Level.INFO;
		}else if(level.trim().toLowerCase().equals("fatal")){
			levelObj=Level.FATAL;
		}
	}
	public Level getLevel(){
		return levelObj;
	}

}
