package workbench.app.cc.entities.generated;

import java.sql.Timestamp;
import java.util.Date;

public class CvTaskLog {

	private String taskLogSeq;

	private String taskCacheKey;

	private Timestamp taskLogTime;

	private String taskLogLine;

	public CvTaskLog() {
		super();
	}

	public CvTaskLog(String taskCacheKey, String taskLogLine) {
		this.taskCacheKey = taskCacheKey;
		this.taskLogLine = taskLogLine;
		this.taskLogTime = new Timestamp(new Date().getTime());
	}

	public String getTaskLogSeq() {
		return taskLogSeq;
	}

	public void setTaskLogSeq(String taskLogSeq) {
		this.taskLogSeq = taskLogSeq;
	}

	public String getTaskCacheKey() {
		return taskCacheKey;
	}

	public void setTaskCacheKey(String taskCacheKey) {
		this.taskCacheKey = taskCacheKey;
	}

	public Timestamp getTaskLogTime() {
		return taskLogTime;
	}

	public void setTaskLogTime(Timestamp taskLogTime) {
		this.taskLogTime = taskLogTime;
	}

	public String getTaskLogLine() {
		return taskLogLine;
	}

	public void setTaskLogLine(String taskLogLine) {
		this.taskLogLine = taskLogLine;
	}

}
