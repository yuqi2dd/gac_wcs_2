package workbench.apps.cc.functions.conversion.one;

import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskLog;
import workbench.utils.ResourceBundleUtil;

public class ConvReport {

	private String sqlName;

	private String taskKey;

	private String taskName;

	private String startTime;

	private String stopTime;

	private transient String cacheKey;

	private LinkedList<String> messages = new LinkedList<String>();

	private LinkedList<String> reports = new LinkedList<String>();
	
	private HashMap<String, String> errors = new HashMap<String, String>();
	
	public ConvReport() {
		super();
	}

	public ConvReport(String sqlName) {
		this();
		this.sqlName = sqlName;
	}

	public ConvReport(ConvReport report, String cacheKey) {

		this.sqlName = report.getSqlName();
		this.taskKey = report.getTaskKey();
		this.taskName = report.getTaskName();
		this.startTime = report.getStartTime();
		this.stopTime = report.getStopTime();
		this.cacheKey = cacheKey;

		LinkedList<String> messages = report.getMessages();
		for (Iterator<String> iter = messages.iterator(); iter.hasNext();) {
			this.messages.addLast(iter.next());
		}

		LinkedList<String> reports = new LinkedList<String>();
		for (Iterator<String> iter = reports.iterator(); iter.hasNext();) {
			this.reports.addLast(iter.next());
		}

	}

	@SuppressWarnings("unchecked")
	public void resetReports() {

		if (this.sqlName == null)
			return;

		String[] paramValues = new String[] { "'" + cacheKey + "'" };
		List params = ConversionHandler.strArray2List(paramValues);
		String sql = SQLMapService.getSQL(this.sqlName, params).toString();
		List list = JdbcTemplateEx.getInstance().queryForList(sql);

		this.reports.clear();

		for (Iterator iter = list.iterator(); iter.hasNext();) {
			Map map = (Map) iter.next();
			String result = (String) map.get("RESULT");
			this.reports.addLast(result == null ? "无报告数据" : result);
		}
	}

	public void resetTaskInfo(JobTaskInfo taskInfo) {
		this.setTaskKey(taskInfo.getId().getTaskKey());
		this.setTaskName(this.mappingName(this.getTaskKey()));
		Date startTime = taskInfo.getStartTime();
		this.setStartTime(ConvReportHandler.formatDate(startTime, pattern));
		Date stopTime = taskInfo.getStopTime();
		this.setStopTime(ConvReportHandler.formatDate(stopTime, pattern));
	}

	public void resetMessages() {

		String text = "from JobTaskLog where taskKey=? order by logTime";
		SQL sql = new SqlBuilder().sql(text, this.getTaskKey()).end();
		List list = HibernateTemplateEx.getInstance().findByHQL(sql);

		LinkedList<String> messages = new LinkedList<String>();
		for (Iterator<JobTaskLog> iter = list.iterator(); iter.hasNext();) {
			JobTaskLog taskLog = iter.next();
			Date logTime = taskLog.getLogTime();
			String logTimeLog = ConvReportHandler.formatDate(logTime, pattern);
			if (logTimeLog.compareTo(this.getStartTime()) < 0)
				continue;
			if (logTimeLog.compareTo(this.getStopTime()) > 0)
				continue;
			messages.addLast(logTimeLog + " " + taskLog.getMessage());
		}

		this.setMessages(messages);
	}

	private transient String pattern = "yy-MM-dd HH:mm:ss";

	private String mappingName(String taskKey) {
		return ResourceBundleUtil.getString("TfsBatch." + taskKey);
	}

	public String getSqlName() {
		return sqlName;
	}

	public void setSqlName(String sqlName) {
		this.sqlName = sqlName;
	}

	public String getTaskKey() {
		return taskKey;
	}

	public void setTaskKey(String taskKey) {
		this.taskKey = taskKey;
	}

	public String getTaskName() {
		return taskName;
	}

	public void setTaskName(String taskName) {
		this.taskName = taskName;
	}

	public String getStartTime() {
		return startTime;
	}

	public void setStartTime(String startTime) {
		this.startTime = startTime;
	}

	public String getStopTime() {
		return stopTime;
	}

	public void setStopTime(String stopTime) {
		this.stopTime = stopTime;
	}

	public LinkedList<String> getMessages() {
		return messages;
	}

	public void setMessages(LinkedList<String> messages) {
		this.messages = messages;
	}

	public LinkedList<String> getReports() {
		return reports;
	}

	public void setReports(LinkedList<String> reports) {
		this.reports = reports;
	}

	public void setCacheKey(String cacheKey) {
		this.cacheKey = cacheKey;
	}

	public HashMap<String, String> getErrors() {
		return errors;
	}

	public void setErrors(HashMap<String, String> errors) {
		this.errors = errors;
	}
	
	public void addError(String msgKey, String message) {
		this.errors.put(msgKey, message);
	}

}
