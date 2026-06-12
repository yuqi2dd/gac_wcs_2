package workbench.apps.cc.functions.conversion.one;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.sql.DataSource;

import org.apache.commons.logging.Log;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.util.Assert;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.WorkbenchConfig;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;
import workbench.utils.PropertiesFileUtil;

public class ConversionHandler implements ConversionConstants {

	public static Connection getConnection() {
		DataSource dataSource = JdbcTemplateEx.getInstance().getDataSource();
		return DataSourceUtils.getConnection(dataSource);
	}

	public static int getLoadVersion() {
		return Integer.parseInt(DateUtils.getSysTime("HHmmss"));
	}

	public static void addTaskMessages(JobTask jobTask, Map<String, Object> result) {
		jobTask.addMessages(LRC_RS_ROWS_READ + ":" + result.get(LRC_RS_ROWS_READ));
		jobTask.addMessages(LRC_RS_ROWS_SKIPPED + ":" + result.get(LRC_RS_ROWS_SKIPPED));
		jobTask.addMessages(LRC_RS_ROWS_LOADED + ":" + result.get(LRC_RS_ROWS_LOADED));
		jobTask.addMessages(LRC_RS_ROWS_REJECTED + ":" + result.get(LRC_RS_ROWS_REJECTED));
		jobTask.addMessages(LRC_RS_ROWS_DELETED + ":" + result.get(LRC_RS_ROWS_DELETED));
		jobTask.addMessages(LRC_RS_ROWS_COMMITTED + ":" + result.get(LRC_RS_ROWS_COMMITTED));
	}

	public static void writeMessage(File file, String message) throws IOException {
		BufferedWriter writer = new BufferedWriter(new FileWriter(file, true));
		writer.write(message + "\r\n\r\n");
		writer.flush();
		writer.close();
	}

	public static HashMap<String, Exception> unlockAcctSumTable() {
		ArrayList<String> unlockList = new ArrayList<String>();
		unlockList.add("SET INTEGRITY FOR CV_ACCT_SUM IMMEDIATE CHECKED");
		HashMap<String, Exception> errorMap = execCommands(unlockList, false);

		ArrayList<String> checkList = new ArrayList<String>();
		checkList.add("SELECT 1 FROM CV_ACCT_SUM FETCH FIRST 1 ROWS ONLY");
		HashMap<String, Exception> checkMap = execCommands(checkList, false);

		return checkMap.isEmpty() ? checkMap : (errorMap.isEmpty() ? checkMap : errorMap);
	}

	public static HashMap<String, Exception> unlockActionTable() throws IOException, SQLException {
		loadEmptyTable("CM_CUST_ACTION");

		ArrayList<String> unlockList = new ArrayList<String>();
		unlockList.add("SET INTEGRITY FOR CM_ACTION IMMEDIATE CHECKED");
		unlockList.add("SET INTEGRITY FOR CM_ACTION_HXCZ IMMEDIATE CHECKED");
		unlockList.add("SET INTEGRITY FOR CM_CUST_ACTION IMMEDIATE CHECKED");
		unlockList.add("SET INTEGRITY FOR CM_FORWARD_ACTION IMMEDIATE CHECKED");
		HashMap<String, Exception> errorMap = execCommands(unlockList, false);

		ArrayList<String> checkList = new ArrayList<String>();
		checkList.add("SELECT 1 FROM CM_ACTION FETCH FIRST 1 ROWS ONLY");
		checkList.add("SELECT 1 FROM CM_ACTION_HXCZ FETCH FIRST 1 ROWS ONLY");
		checkList.add("SELECT 1 FROM CM_CUST_ACTION FETCH FIRST 1 ROWS ONLY");
		checkList.add("SELECT 1 FROM CM_FORWARD_ACTION FETCH FIRST 1 ROWS ONLY");
		HashMap<String, Exception> checkMap = execCommands(checkList, false);

		return checkMap.isEmpty() ? checkMap : (errorMap.isEmpty() ? checkMap : errorMap);
	}

	public static HashMap<String, Exception> unlockCustActionTable() {
		ArrayList<String> unlockList = new ArrayList<String>();
		unlockList.add("SET INTEGRITY FOR CM_CUST_ACTION IMMEDIATE CHECKED");
		HashMap<String, Exception> errorMap = execCommands(unlockList, false);

		ArrayList<String> checkList = new ArrayList<String>();
		checkList.add("SELECT 1 FROM CM_CUST_ACTION FETCH FIRST 1 ROWS ONLY");
		HashMap<String, Exception> checkMap = execCommands(checkList, false);

		return checkMap.isEmpty() ? checkMap : (errorMap.isEmpty() ? checkMap : errorMap);
	}
	
	public static String getDirectPath(String subPath) {
		Properties prop = PropertiesFileUtil.loadProperties(CFG_PROPFILE_INTERFACE, 5);
		String fullPath = prop.getProperty("ConvDBLogDir") + File.separator + subPath;
		return formatDatePattern(fullPath, DateUtils.getSysDate());
	}

	public static void writeMessage(String message) {
		System.out.println(message);
	}

	public static String getPSFullPath(String subPath, boolean createFlag, boolean fileFlag) throws IOException {
		return getFullPath(subPath, createFlag, fileFlag, DateUtils.getSysDate());
	}

	public static String getPBFullPath(String subPath, boolean createFlag, boolean fileFlag) throws IOException {
		Date busnDate = DateUtils.getBusinessDate(CCaseConstants.CASE_TYPE_COLLECTION_CASE);
		return getFullPath(subPath, createFlag, fileFlag, busnDate);
	}

	public static String getFullPath(String subPath, boolean createFlag, boolean fileFlag, Date input) throws IOException {
		String filePath = WorkbenchConfig.getWorkbenchPath(subPath);
		filePath = formatDatePattern(filePath, input);
		if (!createFlag)
			return filePath;
		File file = new File(filePath);
		if (!file.getParentFile().isDirectory())
			file.getParentFile().mkdirs();
		if (fileFlag) {
			if (!file.isFile()) file.createNewFile();
			Assert.isTrue(file.isFile());
		} else {
			if (!file.isDirectory()) file.mkdirs();
			Assert.isTrue(file.isDirectory());
		}
		return file.getPath();
	}

	public static String getPropValue(String file, String key, boolean format, Date input) {
		Properties prop = PropertiesFileUtil.loadProperties(file, 5);
		String propValue = prop.getProperty(key);
		Assert.notNull(propValue, file + " " + key);
		return format ? formatDatePattern(propValue, input) : propValue;
	}

	protected static String formatDatePattern(String source, Date input) {
		
		String regex = "\\[y{0,4}M{0,2}d{0,2}H{0,2}m{0,2}s{0,2}S{0,6}\\]+";
		String output = source;

		Pattern pattern = Pattern.compile(regex);
		Matcher matcher = pattern.matcher(source);

		while (matcher.find()) {
			String datePattern = matcher.group();
			datePattern = datePattern.substring(1, datePattern.length() - 1);
			String dateValue = DateUtils.format(input, datePattern);
			output = matcher.replaceFirst(dateValue);
			matcher = pattern.matcher(output);
		}
		
		return output;
	}

	public static ArrayList<String> strArray2List(String[] args) {
		ArrayList<String> list = new ArrayList<String>();
		for (int i = 0; i < args.length; i++)
			list.add(args[i]);
		return list;
	}

	protected static HashMap<String, Exception> execCommands(ArrayList<String> commands, boolean dependFlag) {
		HashMap<String, Exception> errorMap = new HashMap<String, Exception>();
		for (Iterator<String> iter = commands.iterator(); iter.hasNext();) {
			String command = iter.next();
			try { JdbcTemplateEx.getInstance().execute(command); } 
			catch (Exception e) { errorMap.put(command, e); if (dependFlag) break; }
		}
		return errorMap;
	}

	public static String formatName(String fileName, String fileType) {
		return DateUtils.getSysTime("HHmmss") + "_" + fileName + "." + fileType;
	}

	public static void loadEmptyTable(String tableName) throws IOException, SQLException {

		String file = getDirectPath("NONE.DEL");

		ArrayList<String> params = strArray2List(new String[]{"'" + file + "'", tableName});
		String load = SQLMapService.getSQL("EMPTY_TABLE_LOAD", params).toString();
		
		DB2LoadProc loadProc = new DB2LoadProc("", load);
		loadProc.execute(getConnection(), getLoadVersion());
		loadProc.getResultMap();
	}

	public static boolean recordErrMsgs(JobTask jobTask, Log logger, HashMap<String, Exception> errorMap) {
		for (Iterator<Exception> iter = errorMap.values().iterator(); iter.hasNext();) {
			Exception exception = iter.next();
			logger.error(exception);
			jobTask.addMessages(exception.getMessage());
		}
		return !errorMap.isEmpty();
	}

	public static String formatValue(String value, int length, char fillChar, int subLeft) {
		while (value.length() < length)
			value = fillChar + value;
		return value.substring(0, subLeft);
	}
	
	public static String getAppDatabaseSchema() {
		String key = "CFG_DATABASE_APP_SCHEMA";
		return getPropValue(CFG_PROPFILE_INTERFACE, key, false, null);
	}

}
