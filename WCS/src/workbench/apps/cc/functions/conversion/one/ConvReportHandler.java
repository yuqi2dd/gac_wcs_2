package workbench.apps.cc.functions.conversion.one;

import java.beans.XMLDecoder;
import java.beans.XMLEncoder;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import org.apache.log4j.Logger;

import workbench.entities.generated.JobTaskInfo;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

public class ConvReportHandler implements ConversionConstants {

	private static Logger logger = Logger.getLogger(ConvReportHandler.class);

	private static ConvReportHandler _instance;

	private static HashMap<String, ConvReport> configCache;

	private HashMap<String, ConvReport> reportCache;

	public static ConvReportHandler getInstance() throws IOException {
		if (_instance == null) {
			_instance = new ConvReportHandler();
			_instance.reloadReportCache();
		}
		return _instance;
	}
	
	private ConvReportHandler() throws IOException {
		loadConfigCache();
		this.reportCache = new HashMap<String, ConvReport>();
		String file = CFG_PROPFILE_INTERFACE, key = CFG_CONV_APP_SUBPATH;
		String subPath = ConversionHandler.getPropValue(file, key, false, null);
		String xmlPath = subPath + File.separator + "report.xml";
		this.xmlFile = new File(ConversionHandler.getPSFullPath(xmlPath, true, true));
		String txtPath = subPath + File.separator + "report.txt";
		this.txtFile = new File(ConversionHandler.getPSFullPath(txtPath, true, true));
	}

	@SuppressWarnings("unchecked")
	private void reloadReportCache() throws IOException {
		if (xmlFile.isFile() && xmlFile.length() != 0) {
			Object fileObject = decodeXMLFile(xmlFile);
			this.reportCache = (HashMap<String, ConvReport>) fileObject;
		}
	}

	private synchronized static void loadConfigCache() {
		if (configCache != null) return;
		configCache = new HashMap<String, ConvReport>();
		configCache.put("ConvPreCheckJobTask", new ConvReport());
		configCache.put("ConvImportDataJobTask", new ConvReport());
		configCache.put("ConvDataMigrationJobTask", new ConvReport());
		configCache.put("ConvCheckDataJobTask", new ConvReport());
		configCache.put("ConvInputContractJobTask", new ConvReport());
		configCache.put("ConvPrepareCollectJobTask", new ConvReport());
		configCache.put("ConvCreateCaseJobTask", new ConvReport());
		configCache.put("ConvResetCaseJobTask", new ConvReport());
		configCache.put("ConvSummaryRentalJobTask", new ConvReport());
		configCache.put("ConvSummaryCaseJobTask", new ConvReport());
		configCache.put("ConvCalcScoreCaseJob", new ConvReport());
		configCache.put("ConvCheckCaseStatusJobTask", new ConvReport());
		configCache.put("ConvPaymentResultCheck", new ConvReport());
		configCache.put("ConvPtpResultCheck", new ConvReport());
		configCache.put("ConvHandleContract", new ConvReport());
		configCache.put("ConvReassignCase", new ConvReport());
		configCache.put("ConvGenerateTaskList", new ConvReport());
		configCache.put("ConvkpiAcctlpmtUpdate", new ConvReport());
		configCache.put("ConvReportProcedureBatchJob1", new ConvReport());
		configCache.put("ConvAutoChargeOff", new ConvReport());
		configCache.put("ConvcalcAgentEt", new ConvReport());
		configCache.put("ConvAutoLawsuit", new ConvReport());
		configCache.put("ConvCalcFieldPriority", new ConvReport());
		configCache.put("ConvOutputContractJobTask", new ConvReport());
	}

	private synchronized ConvReport handleReportCache(JobTaskInfo taskInfo) {
		// JobTaskInfo jobTaskInfo = this.getJobTaskInfo(jobTask);
		String cacheKey = formatCacheKey(taskInfo);
		ConvReport report = this.reportCache.get(cacheKey);
		if (report == null) {
			String taskKey = taskInfo.getId().getTaskKey();
			report = new ConvReport(configCache.get(taskKey), cacheKey);
			this.reportCache.put(cacheKey, report);
		}
		return report;
	}
	
	public static synchronized boolean flushReport(JobTaskInfo taskInfo, JobTask jobTask) {

		String errorMsg = null, funcDesc = REPORT_COLL + "&" + REPORT_SAVE;

		try {
			errorMsg = getInstance().handleReport(taskInfo);
		} catch (Exception e) {
			errorMsg = (e.getMessage() == null ? e.toString() : e.getMessage());
		}

		if (errorMsg != null) {
			jobTask.addMessages(funcDesc + STATUS_FAILURE + " " + errorMsg);
			return false;
		}

		jobTask.addMessages(funcDesc + STATUS_SUCCESS);
		return true;

	}

	private synchronized String handleReport(JobTaskInfo taskInfo) {

		ConvReport report = this.handleReportCache(taskInfo);

		try {
			report.resetTaskInfo(taskInfo);
		} catch (Exception e) {
			logger.error(SYNC_TASK_INFO + STATUS_FAILURE, e);
			report.addError(SYNC_TASK_INFO + STATUS_FAILURE, e.getMessage());
		}

		try {
			report.resetMessages();
		} catch (Exception e) {
			logger.error(SYNC_TASK_LOG + STATUS_FAILURE, e);
			report.addError(SYNC_TASK_LOG + STATUS_FAILURE, e.getMessage());
		}

		try {
			report.resetReports();
		} catch (Exception e) {
			logger.error(SYNC_REPORT_INFO + STATUS_FAILURE, e);
			report.addError(SYNC_REPORT_INFO + STATUS_FAILURE, e.getMessage());
		}

		try {
			this.encodeXMLFile(this.reportCache, this.xmlFile);
		} catch (Exception e) {
			logger.error(ENCODE_REPORT + STATUS_FAILURE, e);
			report.addError(ENCODE_REPORT + STATUS_FAILURE, e.getMessage());
		}
		
		try {
			this.generateReport();
		} catch (Exception e) {
			logger.error(ENCODE_REPORT + STATUS_FAILURE, e);
			report.addError(ENCODE_REPORT + STATUS_FAILURE, e.getMessage());
		}

		String errorMsg = report.getErrors().toString();
		return "{}".equals(errorMsg) ? null : errorMsg;

	}

	@SuppressWarnings("unchecked")
	private synchronized String generateReport() throws IOException {
//		boolean status = ConvTaskHandler.getInstance().isConvTaskLocked();
//		Assert.isTrue(!status, "任务处理正在进行!");
		List keyList = new ArrayList(this.reportCache.keySet());
		Collections.sort(keyList);
		LinkedList<ConvReport> reportList = new LinkedList<ConvReport>();
		for (Iterator<String> iter = keyList.iterator(); iter.hasNext();)
			reportList.addLast(this.reportCache.get(iter.next()));
		this.encodeTXTFile(reportList, this.txtFile);
		return this.txtFile.getPath();
	}

	private void encodeTXTFile(List<ConvReport> list, File file) throws IOException {

		StringBuffer buf = new StringBuffer();

		for (Iterator<ConvReport> iter = list.iterator(); iter.hasNext();) {

			ConvReport report = iter.next();

			String taskName = report.getTaskName();
			String startTime = report.getStartTime();
			String stopTime = report.getStopTime();

			buf.append(this.format("=", 60)).append(separator);
			buf.append(taskName + " " + startTime + " > " + stopTime).append(separator);
			buf.append(this.format("=", 60)).append(separator);

			HashMap<String, String> errors = report.getErrors();

			if (!errors.isEmpty()) {

				buf.append(separator);

				String title = REPORT_COLL + "&" + REPORT_SAVE + STATUS_FAILURE;
				buf.append(title).append(separator);

				buf.append(separator);

				for (Iterator<String> it = errors.keySet().iterator(); it.hasNext();) {
					String key = it.next();
					buf.append(key + " " + errors.get(key)).append(separator);
				}
			}

			LinkedList<String> messages = report.getMessages();

			if (!messages.isEmpty()) {
				
				buf.append(separator);

				buf.append(SYNC_TASK_LOG).append(separator);
				
				buf.append(separator);

				for (Iterator<String> it = messages.iterator(); it.hasNext();) {
					buf.append(it.next()).append(separator);
				}
			}

			LinkedList<String> reports = report.getReports();
			
			if (!reports.isEmpty()) {
			
				buf.append(separator);
				
				buf.append(SYNC_REPORT_INFO).append(separator);
				
				buf.append(separator);
				
				for (Iterator<String> it = reports.iterator(); it.hasNext();) {
					buf.append(it.next()).append(separator);
				}
			}

			buf.append(separator);

		}

		BufferedWriter writer = new BufferedWriter(new FileWriter(file));
		writer.write(buf.toString());
		writer.flush();
		writer.close();

	}

	public static String formatCacheKey(JobTaskInfo jobTaskInfo) {
		String taskKey = jobTaskInfo.getId().getTaskKey();
		Date startTime = jobTaskInfo.getStartTime();
		return formatDate(startTime, "yyMMddHHmmssSSS") + taskKey;
	}

	public static boolean isConvJobTask(JobTaskInfo jobTaskInfo) {
		loadConfigCache();
		String key = jobTaskInfo.getId().getTaskKey();
		return configCache.containsKey(key);
	}

	private void encodeXMLFile(Object object, File file) throws IOException {
		if (!file.isFile()) {
			file.getParentFile().mkdirs();
			file.createNewFile();
		}
		// 创建文件输出流
		FileOutputStream fos = new FileOutputStream(file);
		// 创建XML文件对象输出类实例
		XMLEncoder encoder = new XMLEncoder(fos);
		// 对象序列化输出到XML文件
		encoder.writeObject(object);
		encoder.flush();
		// 关闭序列化工具
		encoder.close();
		// 关闭输出流
		fos.close();
	}

	private Object decodeXMLFile(File file) throws IOException {
		FileInputStream ios = new FileInputStream(file);
		XMLDecoder decoder = new XMLDecoder(ios);
		Object object = decoder.readObject();
		decoder.close();
		ios.close();
		return object;
	}

	private String format(String separator, int length) {
		StringBuffer buffer = new StringBuffer();
		for (int i = 0; i < length; i++) {
			buffer.append(separator);
		}
		return buffer.toString();
	}

	private File xmlFile = null;

	private File txtFile = null;

	private String separator = System.getProperty("line.separator");

	public static String formatDate(Date date, String pattern) {
		return date == null ? "" : DateUtils.format(date, pattern);
	}
	
	public static String REPORT_COLL = "报告数据采集";
	
	public static String REPORT_SAVE = "报告数据保存";
	
	public static String SYNC_TASK_INFO = "获取任务信息";
	
	public static String SYNC_TASK_LOG = "获取运行日志";
	
	public static String SYNC_REPORT_INFO = "获取报告数据";
	
	public static String ENCODE_REPORT = "保存报告数据";
	
	public static String STATUS_SUCCESS = "成功";
	
	public static String STATUS_FAILURE = "失败";

	public String getReportFilePath() {
		return txtFile.getPath();
	}

}
