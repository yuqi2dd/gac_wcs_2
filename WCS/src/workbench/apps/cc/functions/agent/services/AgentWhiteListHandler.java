package workbench.apps.cc.functions.agent.services;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.app.cc.entities.generated.AgentWhiteListItem;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.java.util.WorkbenchConfig;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.CSVReaderNew;
import workbench.utils.DateFormatUtils;

public class AgentWhiteListHandler {
	public static final Map TOKEN_MAP = Collections.synchronizedMap(new HashMap());
	public static Map OPERATE_MAP = new HashMap();
	private static AgentWhiteListHandler _instance = new AgentWhiteListHandler();
	static Log logger = LogFactory.getLog(AgentWhiteListHandler.class);
	private static final String CURRENT_FILE = "\\PM_WHITE_LIST\\CURRENT\\";
	private static final String HISTORY_FILE = "\\PM_WHITE_LIST\\HISTORY\\";
	
	private static HashMap WHITE_LIST_CASE_MAP = new HashMap();
	private static String RELOAD_FLAG = "TRUE";
	
	private AgentWhiteListHandler(){}
	
	public static AgentWhiteListHandler getInstance(){
		return _instance;
	}
	public synchronized static String getCurrentPath(){
		String path = WorkbenchConfig.getWorkbenchPath()+CURRENT_FILE;
		File file = new File(path);
		if(!file.exists()){
			file.mkdirs();
		}
		return path;
	}
	public synchronized static String  getHistoryPath(){
		String path = WorkbenchConfig.getWorkbenchPath()+HISTORY_FILE;
		File file = new File(path);
		if(!file.exists()){
			file.mkdirs();
		}
		return path;
	}
	/**
	 * 导入文件
	 * @param file
	 * @return obj[0]: succeeded count obj[1]: errorlist
	 * @throws Exception
	 */
	public synchronized Object[] importWhiteList(File file) throws Exception{
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddhhmmss");
		java.util.Calendar cal = java.util.Calendar.getInstance();
		String timestmp = sdf.format(cal.getTime());
		try{
			Object[] obj = this.loadDataFromCSV(file);
			final List dataList = (List)obj[0];
			List errorList = (List)obj[1];
			// import to db
		
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
				public Object doInHibernate(Session arg0) throws HibernateException {
					String hql = "delete from AgentWhiteListItem";
					SQL hqlObj = new SQL(hql,null);
					HibernateTemplateEx.getInstance().executeUpdate(hqlObj);
					HibernateTemplateEx.getInstance().flush();
					int i = 1;
					for(Iterator it = dataList.iterator();it.hasNext();i++){
						AgentWhiteListItem item = (AgentWhiteListItem)it.next();
						
						HibernateTemplateEx.getInstance().save(item);
						
						if(i % 1000 == 0)
							HibernateTemplateEx.getInstance().flush();
					}
					return null;
				}
			});
			// log file
			log(timestmp,dataList.size(),errorList);
			Integer successCount = new Integer(dataList.size());
			Integer failedCount = new Integer(errorList.size());
			errorList.clear();
			dataList.clear();
			AgentWhiteListHandler.clearWhiteList();
			return new Object[]{successCount,failedCount,timestmp};
		}catch(Exception ex){
			logger.error("importWhiteList",ex);
			throw ex;
		}finally{
			HibernateTemplateEx.getInstance().clear();
			String fileName = file.getName();
			String name = fileName.substring(0,fileName.lastIndexOf('.'));
			String ext = fileName.substring(fileName.lastIndexOf('.'));
			
			File dest = new File(getHistoryPath() + name + timestmp + ext);
			file.renameTo(dest);
			file.delete();
		}
	}
	public static File getLogFile(String timestmp){
		String filePath = getHistoryPath() + "log" + timestmp + ".txt";
		File file = new File(filePath);
		return file;
	}
	public static void log(String timestmp,int successCount,List errorList){
		FileOutputStream fileStream = null;
		PrintStream printer = null;
		try{
			String filePath = getHistoryPath() + "log" + timestmp + ".txt";
			fileStream = new FileOutputStream(filePath,false);
			printer = new PrintStream(fileStream);
			
			printer.write(("成功导入数量:"+successCount+"；\t失败数量：" + errorList.size() + "\r\n").getBytes());
			
			for(Iterator it=errorList.iterator();it.hasNext(); ){
				String[] msg = (String[])it.next();
				printer.write(msg[0].getBytes());
				printer.write(("\t"+msg[1]+"\r\n").getBytes());
			}			
		}catch(Exception wEx){
			wEx.printStackTrace();
		}finally{
			if(printer != null){
				try{
					printer.close();
				}catch(Exception e){
					e.printStackTrace();
				}
			}
			if(fileStream != null){
				try{
					fileStream.close();
				}catch(Exception e){
					e.printStackTrace();
				}
			}
		}
	}
	public synchronized static void clearWhiteList(){
		WHITE_LIST_CASE_MAP.clear();
		RELOAD_FLAG = "TRUE";
	}
	/**
	 * 获取白名单CASE列表
	 * @return
	 */
	public static HashMap initWhiteListCaseList(){
		//if(WHITE_LIST_CASE_MAP.size() == 0){
		if(RELOAD_FLAG.equals("TRUE")){
			synchronized(RELOAD_FLAG){
				//if(WHITE_LIST_CASE_MAP.size() == 0){
				if(RELOAD_FLAG.equals("TRUE")){
					String sql = "select case_id from pm_white_list_assign pa inner join cm_case_sum cs on pa.custidnbr=cs.case_custidnbr where pa.custidnbr is not null and pa.custidnbr<>'' "
						+ " union "
						+ " select case_id from pm_white_list_assign pa inner join cm_account ca on pa.acctnbr=ca.acctnbr where pa.acctnbr is not null and pa.acctnbr<>'' "
						+ " union "
						+ "select case_id from pm_white_list_assign pa, cm_card cc,cm_account ca where pa.crdnbr=cc.crdnbr and cc.acct_entity_id=ca.acct_entity_id and pa.crdnbr is not null and pa.crdnbr<>'' ";
					SQL sqlObj = new SQL(sql,null);
					List caseIdList = JdbcTemplateEx.getInstance().find(sqlObj);
					for(Iterator it=caseIdList.iterator();it.hasNext();){
						Map map = (Map)it.next();
						String caseId = (String)map.get("case_id");
						WHITE_LIST_CASE_MAP.put(caseId, null);
					}
					RELOAD_FLAG = "FALSE";
				}
			}
		}
		
		return WHITE_LIST_CASE_MAP;
	}

	private Object[] loadDataFromCSV(File file) throws Exception{
		List dataList = new ArrayList();
		List errorList = new ArrayList();
		CSVReaderNew reader = null;
		String sysParamCount = SysParamHandler.getInstance().getPMWhiteListCount();
		int count = 10000;
		if(sysParamCount != null && !"".equals(sysParamCount)){
			try{
				count = Integer.parseInt(sysParamCount);
			}catch(NumberFormatException ex){
				logger.error("format PM_WHITE_LIST_COUNT failed! error value:" + sysParamCount,ex);
			}
		}
		try{
			reader = new CSVReaderNew(new FileInputStream(file),true);
			String[] array = null;
			int lineNum = 0;
			while(true){
				lineNum ++;
				if( (array = reader.readLine()) == null || lineNum > count)
					break;
				String custidnbr = array[0];
				String crdnbr = array[1];
				String acctnbr = array[2];
				
				try{
					custidnbr = this.validateColumnValue("CUSTIDNBR", custidnbr, 30);
					crdnbr = this.validateColumnValue("CRDNBR", crdnbr, 19);
					acctnbr = this.validateColumnValue("ACCTNBR", acctnbr, 19);
				}catch(Exception ex){
					logger.error("format error:loadDataFromCSV",ex);
					errorList.add(new String[]{String.valueOf(lineNum),ex.getMessage()});
					continue;
				}
				
				if(this.isNullOrEmpty(custidnbr) && this.isNullOrEmpty(crdnbr) && this.isNullOrEmpty(acctnbr))
					continue;
				else{
					AgentWhiteListItem item = new AgentWhiteListItem();
					item.setCustidnbr(custidnbr);
					item.setCrdnbr(crdnbr);
					item.setAcctnbr(acctnbr);
					dataList.add(item);
				}
			}
		}catch(Exception ex){
			throw ex;
		}finally{
			if(reader != null){
				try{
					reader.close();
				}catch(IOException iex){
					logger.error("importWhiteList error",iex);
					iex.printStackTrace();
				}
			}
		}
		return new Object[]{dataList,errorList};
	}
	private String validateColumnValue(String columnName,String columnValue,int maxLen) throws Exception{
		if(columnValue == null)
			return null;
		if(columnValue.getBytes("UTF-8").length > maxLen)
			throw new Exception(columnName + " 字符数不能超过： " + maxLen +" 个（中文字符不能超过：" + (maxLen/3) + "个）");
		return columnValue.trim();
	}
	private boolean isNullOrEmpty(String str){
		boolean rtv = false;
		if(str == null)
			rtv = true;
		else if("".equals(str))
			rtv = true;
		return rtv;
	}
	public static String genToken(String userId, String actionName) {
		return userId + actionName + DateFormatUtils.getSysDate("ddHHmmssSSS");
	}
	public static boolean isTokenOk(String pageToken, String serverTokenKey) {
		if(pageToken.equals(getTOKEN_MAP().get(serverTokenKey)))
			return true;
		return false;
	}
	public static boolean lock(String key){
		if(OPERATE_MAP.containsKey(key))
			return false;
		else
			synchronized (OPERATE_MAP) {
				if(OPERATE_MAP.containsKey(key))
					return false;
				else{
					OPERATE_MAP.put(key, null);
					return true;
				}
			}
	}
	public static void unlock(String key){
		synchronized (OPERATE_MAP) {
			OPERATE_MAP.remove(key);
		}
	}
	public static Map getTOKEN_MAP() {
		return TOKEN_MAP;
	}
}
