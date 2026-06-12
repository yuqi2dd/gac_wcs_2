package net.atos.wcs.sms.help;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.core.io.Resource;

import workbench.apps.cc.functions.cdms.IGuiMian;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.java.util.WorkbenchConfig;
import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:colin4k@gmail.com">Zhu Zhonghua</a> 2010-12-1
 */
public class DataGenerator extends EntityDao {
	/**
	 * 
	 */
	private static final long serialVersionUID = -5831484770964666419L;
	
	private static final String SYMBOL_NEW_LINE = new String(new byte[]{0x0D, 0x0A});

	final Log logger = LogFactory.getLog(getClass());

	private final int bufferSize=5000;
	
	private final int PRO_LENGTH = 120;//根据外呼系统要求，预留120位
	
	private IGuiMian iGuiMian;

	final static String[] COLUMNS = { "CASE_ID", "TASK_ID","CRDNBR","CUSTIDNBR",
									"CUSTMPHONE","CUSTEMPTEL","CUSTPHONE","CUST_EMERGENCY_PHE","CUSTGEMPTL","CUSTGPHONE","CUST_PHS_PHONE","CUST_BACK_PHONE",
									"CUSTMPHONE_ATTR","CUSTEMPTEL_ATTR","CUSTPHONE_ATTR","CUST_EMC_PHE_ATTR","CUSTGEMPTL_ATTR","CUSTGPHONE_ATTR","CUST_PHS_PHE_ATTR","CUST_BACK_PHE_ATTR",
									"POSITION_ID","CASE_ACCTBANK","CASE_ACCTBRCH","CASE_RULE_SCORE_O","NODE_CODE",
									"CASE_ACTION_O","TASK_TYPE_ID","TASK_STATUS_ID","CASE_ACCTDTLSMT","ACCTDTLPMT",
									"ACCT_DLQ_DAYS","CASE_CUSTVIP","CASE_ACCTCRLMT","TOTAL_AMOUNT_DUE","CURR_BALANCE",
									"CASE_CUST_RISK_RANK","DECISION_SCORE","CASE_ACCTPRG1","CASE_LST_OBRESULT","CASE_LST_OBTIME","CASE_OBTIMES","MPHONE_LST_TIME",								
									"EMPTEL_LST_TIME","PHONE_LST_TIME","SELECT_RESULT"
									};
	
	final static String[] IVR_CASE_COLUMNS = {"CASE_ID","SELECT_RESULT","CUSTIDNBR","TASK_TYPE_ID","CASE_ACCTCRLMT","TOTAL_AMOUNT_DUE","CURR_BALANCE","CASE_ACCTBANK","CUSTLNAME","CUSTSEX","CUSTMPHONE","CUSTMPHONE_ATTR","CASE_CUSTVIP"};
	
	final static String[] ACCT_COLUMNS = {"CASE_ID","ACCTNBR","CRDNBR","ACCTBANK","ACCTBRCH","ACCTCURR","ACCTOUTBAL","ACCTTATDUE"};
	
	final static int[] COLUMNS_LENGTH = {20,20,19,30,24,24,24,
										15,24,24,15,15,15,15,
										15,15,15,15,15,15,10,
										4,4,10,3,10,10,
										4,10,10,10,4,15,15,
										15,3,5,6,15,26,10,
										26,26,26,10
										};
	
	final static int[] IVR_CASE_COLUMNS_LENGTH = {20,10,30,10,15,15,15,4,45,1,24,15,4};
	
	final static int[] ACCT_COLUMNS_LENGTH = {20,19,19,4,5,3,15,15};
	

	File directory;

	File indexFile;

	File telCaseFile;

	File ivrCaseFile;

	File ivrAcctFile;
	
	File seIndexFile;

	File seTelCaseFile;

	File seIvrCaseFile;

	File seIvrAcctFile;

	final static String BASE_DIRECTORY = "/Outbound/Send/";

	final static String INDEX_FILE_NAME_PREFIX = "OB_DATAFILE_LIST_";
	
	final static String SE_INDEX_FILE_NAME_PREFIX = "OB_SE_DATAFILE_LIST_";

	final static String TEL_CASE_FILE_NAME_PREFIX = "OB_DC_CASE_";

	final static String IVR_CASE_FILE_NAME_PREFIX = "OB_IVR_CASE_";

	final static String IVR_ACCT_FILE_NAME_PREFIX = "OB_IVR_ACCT_";
	
	List ivrIgnoredCaseIds = new LinkedList();

	private FileWriter fileWriter = null;
	
	String time;
	
	private Resource resource;
	
	Properties properties;
	
	String proNumber;

	private DataGenerator() {
		
	}

	private static DataGenerator _instance = new DataGenerator();

	public synchronized static DataGenerator getInstance() {
		if (BeanLoader.containsBean("OBDataGenerator"))
			return (DataGenerator) BeanLoader.getBean("OBDataGenerator");
		else {
			// _instance.setHibernateTemplate(HibernateTemplateEx.getInstance());
			//_instance.setJdbcTemplate((JdbcTemplateEx.getInstance()));
			return _instance;
		}
	}
	
	private synchronized String getProNumber() throws IOException{
		if(proNumber == null || "".equals(proNumber)){
			proNumber = getProperties().getProperty("ProNumber").trim();
		}
		return proNumber;
	}

	/*
	 * 生成外呼数据文件
	 */
//	public synchronized boolean generateOBData(Date bizDate) throws IOException {
//		if(bizDate == null){
//			bizDate = new Date();
//		}
//		initDirectory(bizDate);
//		String userId = "SYSTEM";
//		boolean generated = initFiles(bizDate,userId);
//		try{
//			if(generated){
//				int telCaseNum = writeToFile("DC",COLUMNS,COLUMNS_LENGTH,telCaseFile,-1);
//				int ivrCaseNum = writeToFile("IVR",IVR_CASE_COLUMNS,IVR_CASE_COLUMNS_LENGTH,ivrCaseFile,-1);
//				int ivrAcctNum = writeToFile("ACT",ACCT_COLUMNS,ACCT_COLUMNS_LENGTH,ivrAcctFile,-1);
//				writeIndexFile(indexFile,telCaseFile,ivrCaseFile,ivrAcctFile,telCaseNum,ivrCaseNum,ivrAcctNum);
//			}
//			ivrIgnoredCaseIds.clear();
//		}catch(Exception ex){
//			ex.printStackTrace();
//			throw Exceptions.code("ob.err_generate_data_file").param(ex.getMessage());
//		}
//		return generated;
//	}
	
	/*
	 * 生成二次筛选外呼数据文件
	 */
	public synchronized void generateSecondData(Date bizDate,int selectTimes,String userId) throws IOException {
		if(bizDate == null){
			bizDate = new Date();
		}
		initDirectory(bizDate);
		boolean generated = initSecondFiles(bizDate,selectTimes,userId);
		int telCaseNum = writeToFile("DC",COLUMNS,COLUMNS_LENGTH,seTelCaseFile,selectTimes);
		int ivrCaseNum = writeToFile("IVR",IVR_CASE_COLUMNS,IVR_CASE_COLUMNS_LENGTH,seIvrCaseFile,selectTimes);
		int ivrAcctNum = writeToFile("ACT",ACCT_COLUMNS,ACCT_COLUMNS_LENGTH,seIvrAcctFile,selectTimes);
		writeIndexFile(seIndexFile,seTelCaseFile,seIvrCaseFile,seIvrAcctFile,telCaseNum,ivrCaseNum,ivrAcctNum);
		ivrIgnoredCaseIds.clear();
	}

	/*
	 * 初始化目录
	 */
	void initDirectory(Date bizDate) {
		String bizDateStr = DateUtils.format(bizDate,DateUtils.DATE_PATTERN_INTERFACE);
		directory = new File(WorkbenchConfig.getWorkbenchPath(BASE_DIRECTORY
				+ bizDateStr));
		if (!directory.exists()) {
			directory.mkdirs();
		}
	}
	
	/*
	 * 清理目录
	 */
	public synchronized void deleteDirectory(Date bizDate) {
		if(bizDate == null){
			bizDate = new Date();
		}
		String bizDateStr = DateUtils.format(bizDate,DateUtils.DATE_PATTERN_INTERFACE);
		directory = new File(WorkbenchConfig.getWorkbenchPath(BASE_DIRECTORY
				+ bizDateStr));
		if (directory.exists()) {
			File[] files = directory.listFiles();
			if(files!= null && files.length >0){
				for(int i=0;i<files.length;i++){
					files[i].delete();
				}
			}
			directory.delete();
		}
	}
	
//	/*
//	 * 定位批次筛选数据文件
//	 */
//	public boolean touchFiles(Date bizDate,boolean isNeed) throws IOException{
//		boolean result = true;
//		if(indexFile == null || !indexFile.exists() || isNeed){
//			String dateStr = DateUtils.format(bizDate,DateUtils.DATE_PATTERN_INTERFACE);
//			indexFile = new File(WorkbenchConfig.getWorkbenchPath(BASE_DIRECTORY
//					+ dateStr + "/" + INDEX_FILE_NAME_PREFIX + dateStr + ".txt"));
//			if(indexFile!=null && indexFile.exists()){
//				Map files = OutboundLoader.getInstance().getFiles(indexFile);
//				if(files != null && files.size() >0){
//					Set keys = files.keySet();
//					for(Iterator it=keys.iterator();it.hasNext();){
//						String fileName = (String)it.next();
//						if(fileName!=null){
//							if(fileName.startsWith(OBDataGenerator.TEL_CASE_FILE_NAME_PREFIX)){
//								telCaseFile = touchFile(dateStr,fileName);
//								time = dateStr + getTimeStr(fileName);
//								if(telCaseFile == null || !telCaseFile.exists()){
//									result = false;
//								}
//							}else if(fileName.startsWith(OBDataGenerator.IVR_CASE_FILE_NAME_PREFIX)){
//								ivrCaseFile = touchFile(dateStr,fileName);
//								if(ivrCaseFile == null || !ivrCaseFile.exists()){
//									result = false;
//								}
//							}else if(fileName.startsWith(OBDataGenerator.IVR_ACCT_FILE_NAME_PREFIX)){
//								ivrAcctFile = touchFile(dateStr,fileName);
//								if(ivrAcctFile == null || !ivrAcctFile.exists()){
//									result = false;
//								}
//							}
//						}
//					}
//				}
//			}else{
//				result = false;
//			}
//		}
//		return result;
//	}
	
	String getTimeStr(String fileName){
		int position = fileName.lastIndexOf(".txt");
		return fileName.substring(position-6,position);
	}
	
	File touchFile(String dateStr,String fileName)
		throws IOException {
		File file = new File(WorkbenchConfig.getWorkbenchPath(BASE_DIRECTORY
					+ dateStr + "/" + fileName));
		return file;
	}
	

	/*
	 * 初始化外呼数据文件
	 */
//	boolean initFiles(Date bizDate,String userId) throws IOException {
//		boolean result = true;
//		String dateStr = DateUtils.format(bizDate,DateUtils.DATE_PATTERN_INTERFACE);
//
//		indexFile = new File(WorkbenchConfig.getWorkbenchPath(BASE_DIRECTORY
//				+ dateStr + "/" + INDEX_FILE_NAME_PREFIX + dateStr + ".txt"));
//		if (!indexFile.exists() ) //当indexFile不存在时
//		{
//			indexFile.createNewFile();
//			time = dateStr + DateUtils.getBusinessTime("0001");
//			telCaseFile = dealFile(dateStr, time, TEL_CASE_FILE_NAME_PREFIX,-1,userId);
//			ivrCaseFile = dealFile(dateStr, time, IVR_CASE_FILE_NAME_PREFIX,-1,userId);
//			ivrAcctFile = dealFile(dateStr, time, IVR_ACCT_FILE_NAME_PREFIX,-1,userId);
//		}else{
//			logger.error("files exists, ignored generating files...");
//			touchFiles(bizDate,true);
//			result = false;
//		}
//		return result;
//		
//	}
	
	/*
	 * 初始化二次筛选外呼数据文件
	 */
	boolean initSecondFiles(Date bizDate,int selectTimes,String userId) throws IOException {
		boolean result = false;
		
		String dateStr = DateUtils.format(bizDate,DateUtils.DATE_PATTERN_INTERFACE);
		
		time = dateStr + DateUtils.getBusinessTime("0001");

		seIndexFile = new File(WorkbenchConfig.getWorkbenchPath(BASE_DIRECTORY
				+ dateStr + "/" + SE_INDEX_FILE_NAME_PREFIX+ dateStr + ".txt"));
		if (!seIndexFile.exists()){
			seIndexFile.createNewFile();
			result = true;
		}
		seTelCaseFile = dealFile(dateStr, time, TEL_CASE_FILE_NAME_PREFIX,selectTimes,userId);
		seIvrCaseFile = dealFile(dateStr, time, IVR_CASE_FILE_NAME_PREFIX,selectTimes,userId);
		seIvrAcctFile = dealFile(dateStr, time, IVR_ACCT_FILE_NAME_PREFIX,selectTimes,userId);
		return result;
		
	}
	
	/*
	 * 处理文件列表文件
	 */
	void writeIndexFile(File indexFile,File telCaseFile,File ivrCaseFile,File ivrAcctFile,int telCaseNum,int ivrCaseNum,int ivrAcctNum) throws IOException{
		try{
			refreshWriter(indexFile);
			fileWriter.write(telCaseFile.getName() + "|" + telCaseNum);
			fileWriter.write(SYMBOL_NEW_LINE);
			fileWriter.write(ivrCaseFile.getName() + "|" + ivrCaseNum);
			fileWriter.write(SYMBOL_NEW_LINE);
			fileWriter.write(ivrAcctFile.getName() + "|" + ivrAcctNum);
			fileWriter.write(SYMBOL_NEW_LINE);
		}catch(Exception e){
			e.printStackTrace(System.out);
			throw Exceptions.source(e);
		}finally{
			closeWriter();
		}
	}
	
	/*
	 * 处理单个数据文件
	 */
	File dealFile(String dateStr, String timeStr, String filePrefix, int selectTimes,String userId)
			throws IOException {
		File file = null;
		if(selectTimes <0 ){
			file = new File(WorkbenchConfig.getWorkbenchPath(BASE_DIRECTORY
				+ dateStr + "/" + filePrefix + userId + "_" + timeStr + ".txt"));
		}else{
			file = new File(WorkbenchConfig.getWorkbenchPath(BASE_DIRECTORY
					+ dateStr + "/" + filePrefix + userId + "_" + dealSelectTimes(selectTimes,3) + "_" + timeStr + ".txt"));
		}
		if (file.exists()) {
			file.delete();
		}
		file.createNewFile();
		return file;
	}
	
	/*
	 * 按照指定的长度，在传入的整数前补0
	 */
	String dealSelectTimes(int selectTimes,int length){
		String space="";
		String result="";
		String origin = String.valueOf(selectTimes);
		if(origin.length() < length){
			int def = length - origin.length();
			for(int i=0;i<def;i++){
				space += "0";
			}
			result = space + origin;
		}else if(origin.length() > length){
			result = origin.substring(0, length);
		}else{
			result = origin;
		}
		return result;
	}


	/*
	 * 将外呼案件临时表的普通电催数据写入文件 
	 */
	int writeToFile(String channelType,String columns[],int[] columns_length,File file,int selectTimes) throws IOException {
		List caseList = null;
		int counter = 0;
		try{
			if(!"ACT".equals(channelType)){
				caseList = getCaseIdList(channelType,columns,selectTimes);
				int size = caseList == null ? 0:caseList.size();
				if (size > 0) {
					List ids=new LinkedList();
					Iterator it = caseList.iterator();
					int limit = 0;
					while(it.hasNext()){
						ids.add(it.next());
						limit++;
						if(limit >= 1000){
							List cases = getCaseList(columns,selectTimes,ids);
							if(cases != null && cases.size() >0){
								counter = write(cases,channelType,columns,columns_length,file,counter);
							}
							limit = 0;
							ids.clear();
						}
					}
					if(ids != null && ids.size() >0){
						List cases = getCaseList(columns,selectTimes,ids);
						if(cases != null && cases.size() >0){
							counter = write(cases,channelType,columns,columns_length,file,counter);
						}
					}
				}
			}else{
				caseList = getIvrAcctList(columns,selectTimes);
				int size = caseList == null ? 0:caseList.size();
				if (size > 0) {
					Iterator it = caseList.iterator();
					while (it.hasNext()) {
						boolean isPro = true;
						Map content = (Map) it.next();
						isPro = false;
						Object id = content.get("CASE_ID");
						if(id!=null){
							if(!ivrIgnoredCaseIds.contains(id)){
								writeContent(columns,columns_length,counter,file,content,isPro);
								counter++;
							}else{
								logger.warn("account with caseid " + (String)id + " mphone is null.");
							}
						}
						
					}
					
				}
			}
			return counter;
		}catch(Exception e){
			e.printStackTrace(System.out);
			throw Exceptions.source(e);
		}finally{
			closeWriter();
		}
	}
	
	int write(List caseList,String channelType,String columns[],int[] columns_length,File file,int counter) throws IOException{
		Iterator it = caseList.iterator();
		boolean result=false;
		while (it.hasNext()) {
			boolean isPro = true;
			Map content = (Map) it.next();
			result = false;
			if("IVR".equals(channelType)){
				isPro = false;
				Object mphone = content.get("CUSTMPHONE");
				if(mphone!= null && ((String)mphone).trim().length()>0){
					result = true;
				}else{
					Object id = content.get("CASE_ID");
					if(id!=null){
						ivrIgnoredCaseIds.add(id);
						logger.warn("case with caseid " + (String)id + " mphone is null.");
					}
				}
			}else{
				result = true;
			}
			if(result){
				writeContent(columns,columns_length,counter,file,content,isPro);
				counter++;
			}
		}
		return counter;
	}
	
	/*
	 * 根据案件索引号(1000个)获得不同的数据列表
	 */
	List getCaseList(String[] columns,int selectTimes,List ids){
		List result = null;
		if(selectTimes < 0 ){
			SQL sql = SQL.begin().sql("select ").sql(getSqlPartFromColumns(columns))
				.sql(" from OB_TEMP_CASE where case_id ").in(ids).end();
			result = this.getJdbcTemplateEx().find(sql);
		}else{
			SQL sql = SQL.begin().sql("select ").sql(getSqlPartFromColumns(columns))
			.sql(" from OB_TEMP_CASE where SELECT_TIMES = ? ",new Integer(selectTimes)).sql(" and case_id ").in(ids).end();
			result = this.getJdbcTemplateEx().find(sql);
		}
		
		return result;
	}
	
	/*
	 * 根据不同的channelType，获得不同的案件ID集合：普通电催或者IVR，
	 */
	List getCaseIdList(String channelType,String[] columns,int selectTimes){
		List result = null;
		if(selectTimes < 0 ){
			SQL sql = SQL.begin().sql("select CASE_ID from OB_TEMP_CASE where OB_CHANNEL = ? ",channelType).end();
			result = this.getJdbcTemplateEx().find(sql);
		}else{
			SQL sql = SQL.begin().sql("select ").sql(getSqlPartFromColumns(columns))
			.sql(" from OB_TEMP_CASE where OB_CHANNEL = ? ",channelType).
			sql(" and SELECT_TIMES = ? ",new Integer(selectTimes)).end();
		result = this.getJdbcTemplateEx().find(sql);
		}
		if(result!=null && result.size() >0){
			List ids = new LinkedList();
			Iterator it = result.iterator();
			while(it.hasNext()){
				Map content = (Map) it.next();
				Object id = content.get("CASE_ID");
				if(id!=null){
					ids.add(id);
				}
			}
			return ids;
		}else{
			return null;
		}
	}
	
	/*
	 * 获得IVR账户列表数据
	 */
	List getIvrAcctList(String[] columns,int selectTimes){
		List result = null;
		if(selectTimes < 0 ){
			SQL sql = SQL.begin().sql("select ").sql(getSqlPartFromColumns(columns))
			.sql(" from cm_account where case_id in (select case_id from ob_temp_case where ob_channel='IVR')" ).end();
			result = this.getJdbcTemplateEx().find(sql);
		}else{
			SQL sql = SQL.begin().sql("select ").sql(getSqlPartFromColumns(columns))
			.sql(" from cm_account where case_id in (select case_id from ob_temp_case where ob_channel='IVR' " )
			.sql(" and SELECT_TIMES = ? )",new Integer(selectTimes)).end();
			result = this.getJdbcTemplateEx().find(sql);
		}
		return result;
	}


	/*
	 * 将一条记录写入文件,每个字段均为定长,如不足则补空格,如超长则截断
	 */
	void writeContent(String[] columns,int[] columns_length,int counter,File file,Map content,boolean isPro) throws IOException{
		refreshWriter(file);
		for(int i=0;i<columns.length;i++){
			Object obj = content.get(columns[i]);
			String text = getFixedLengthStr(obj,new Integer(columns_length[i]));
			fileWriter.write(text);
		}
		if(isPro){//输出预留的空格
			int proLength = getProNumber().length();
			fileWriter.write(getFixedLengthStr("", new Integer(PRO_LENGTH-proLength)) + getProNumber());
		}
		fileWriter.write(SYMBOL_NEW_LINE);
//		if(!isEnd){
//			fileWriter.write(SYMBOL_NEW_LINE);
//		}
		if(counter%bufferSize==0){
			fileWriter.flush();
		}
	}
	
	/*
	 * 发送文件到柜面终端
	 */
	void sendFile(String fileToSend, String remoteFilePath) {
		logger.warn("开始上传文件:"+fileToSend+" 至服务器目录:"+remoteFilePath);
		// 上传文件
		boolean suploadSuccess = getiGuiMian().uploadFile(fileToSend, remoteFilePath);// 是否发送成功,未发送成功重试3次
		String _tryTimes = SysParamHandler.getInstance().getParamValueWithDefault("OB_TRY_TIMES", "3");
		int tryTimes = Integer.parseInt(_tryTimes);
		while (tryTimes > 0 && !suploadSuccess) {
			logger.warn("发送失败,第"+(3-tryTimes+1)+"次重试!");
			suploadSuccess = getiGuiMian().uploadFile(fileToSend, remoteFilePath);
			tryTimes--;
		}
		logger.warn(suploadSuccess?"文件发送成功":"文件发送失败");
		logger.warn("上传文件:"+fileToSend+" 至服务器目录:"+remoteFilePath+"结束!");
		if(!suploadSuccess){
			throw Exceptions.code("ob.err_send_ob_data_file");
		}
	}
	
	/*
	 * 发送外呼数据文件到柜面终端
	 * isSecond=true:二次筛选
	 * isSecond=false:批次筛选
	 */
//	public boolean sendFiles(Date bizDate,boolean isSecond){
//		boolean sendResult = true;
//		if(bizDate == null){
//			bizDate = new Date();
//		}
//		try{
//			String remoteFilePath =getRemoteFilePath();
//			if(!isSecond){
//				 boolean fileExists= touchFiles(bizDate, false);
//				 if(fileExists){
//					 sendFile(indexFile.getPath(),remoteFilePath + indexFile.getName());
//					 sendFile(telCaseFile.getPath(),remoteFilePath + telCaseFile.getName());
//					 sendFile(ivrCaseFile.getPath(),remoteFilePath + ivrCaseFile.getName());
//					 sendFile(ivrAcctFile.getPath(),remoteFilePath + ivrAcctFile.getName());
//				 }else{
//					 sendResult = false;
//				 }
//			}else{
//				 if(seIndexFile != null && seTelCaseFile!=null && seIvrCaseFile != null && seIvrAcctFile != null){
//					 sendFile(seIndexFile.getPath(),remoteFilePath + seIndexFile.getName());
//					 sendFile(seTelCaseFile.getPath(),remoteFilePath + seTelCaseFile.getName());
//					 sendFile(seIvrCaseFile.getPath(),remoteFilePath + seIvrCaseFile.getName());
//					 sendFile(seIvrAcctFile.getPath(),remoteFilePath + seIvrAcctFile.getName());
//				 }else{
//					 sendResult = false;
//				 }
//			}
//		}catch(Exception ex){
//			ex.printStackTrace(System.out);
//			logger.error("ob.err_send_ob_data_file");
//			//throw Exceptions.code("ob.err_send_ob_data_file").param(ex.getMessage());
//		}
//		return sendResult;
//	}
	
	
	/*
	 * 
	 */
	public String getRemoteFilePath() throws IOException{
		return getProperties().getProperty("ObDataRemoteFilePath").trim();
	}
	
	/*
	 * 得到固定长度的字符串
	 */
	/*
	 * 得到固定长度的字符串
	 */
	public String getFixedLengthStr(Object obj,Object lengthObject) throws UnsupportedEncodingException{
		String result = "";
		String space = "";
		if(lengthObject==null)
			if(obj!=null)
				return ""+obj;
			else
				return null;
		int length = ((Integer)lengthObject).intValue();
		if(obj != null){
			String origin = String.valueOf(obj);
			int strLen = origin.getBytes("GBK").length;
			if(strLen < length){
				int def = length - strLen;
				for(int i=0;i<def;i++){
					space += " ";
				}
				result = origin + space;
			}else if(strLen > length){
				byte[] b = origin.getBytes("GBK");
				byte[] subB = new byte[length];
				for(int i=0;i<length;i++){
					subB[i] = b[i];
				}
				result = new String(subB);
			}else{
				result = origin;
			}
		}
		else{
			for(int i=0;i<length;i++){
				space += " ";
			}
			result = space;
		}
		return result;
	}


	/*
	 * 根据字段数组生成字符串
	 */
	String getSqlPartFromColumns(String[] column) {
		StringBuffer columns = new StringBuffer();
		for (int i = 0; i < column.length; i++) {
			columns.append(column[i]);
			if (i < column.length - 1) {
				columns.append(",");
			}
		}
		return columns.toString();
	}

	public synchronized void refreshWriter(File file) throws IOException {
		String currentDate = DateUtils.format(DateUtils.getSysDate(),DateUtils.DATE_PATTERN_INTERFACE);
		if (this.fileWriter == null) {
			logger.info("new outbound data file :  -> "	+ currentDate);
			fileWriter = new FileWriter(file, true);
		}
	}

	private void closeWriter() {
		if (this.fileWriter != null){
			try {
				fileWriter.flush();
				fileWriter.close();
				fileWriter = null;
			} catch (IOException e) {
				e.printStackTrace();
				throw Exceptions.source(e);
			}
		}
	}

	public IGuiMian getiGuiMian() {
		if(iGuiMian == null){
			iGuiMian = (IGuiMian)BeanLoader.getBean("IGuiMian");
		}
		return iGuiMian;
	}

	public void setiGuiMian(IGuiMian iGuiMian) {
		this.iGuiMian = iGuiMian;
	}

	public Resource getResource() {
		return resource;
	}

	public void setResource(Resource resource) {
		this.resource = resource;
	}

	public Properties getProperties() throws IOException {
		if(properties == null){
			properties = new Properties();
			properties.load(resource.getInputStream());
		}
		return properties;
	}

	public void setProperties(Properties properties) {
		this.properties = properties;
	}

	public String getTime() {
		return time;
	}

}
