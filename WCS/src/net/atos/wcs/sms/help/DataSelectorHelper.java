package net.atos.wcs.sms.help;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.atos.wcs.entity.dataselector.DataSelectorRow;
import net.atos.wcs.entity.dataselector.DataSelectorTable;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.constants.WfConstantsImpl;
import workbench.entities.generated.SystemParam;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;

public class DataSelectorHelper {
	private static DataSelectorHelper _instance = null;
	private static Object obj = new Object();
	private static boolean SELECTING_FLAG = false;
	private static int CUST_SELECT_TIMES = -1;
	// 改为读系统参数 Derek @2011-02-25
	//private static int TOTAL_SELECT_TIMES = 47;
	private static int DEFAULT_SELECT_TIMES = 47;
	protected final static Log logger = LogFactory.getLog(DataSelectorHelper.class);
	
	private static java.text.SimpleDateFormat dateSdf = new SimpleDateFormat("yyyy-MM-dd");
	private SQL sql;
	
	public static DataSelectorHelper getInstance(){
		if(_instance == null){
			synchronized (obj) {
				if(_instance == null)
					_instance = new DataSelectorHelper();
			}
		}
		return _instance;
	}
//	public int getTotalSelTimesFromDB(){
//		int times = DEFAULT_SELECT_TIMES;
//		SystemParam sp = SysParamHandler.getInstance().getParam("OB_TOTALSELTIMES_KEY",false);
//		if(sp == null){
//			logger.warn("ob_total_select_times parameter is empty");
//			System.out.println("ob_total_select_times parameter is empty");
//		}else{
//			String ts = sp.getParamValue();
//			System.out.println("ob_total_select_times parameter is" + ts);
//			try{
//				times = Integer.parseInt(ts);
//			}catch(Exception ex){
//				logger.warn("ob_total_select_times parameter error" + ts);
//				System.out.println("ob_total_select_times parameter error" + ts);
//			}
//		}
//		System.out.println("_instance.total_sel_times is" + times);
//		return times;
//		//end
//	}
	/**
	 * 删除临时表中的数据，每天日切后批次中执行一次
	 * @return
	 */
	public static int removeObTempCase(){
		SQL sql = new SQL("delete from OB_TEMP_CASE",null);
		int count = JdbcTemplateEx.getInstance().update(sql);
		return count;
	}
	/**
	 * 获取需要外呼的队列
	 * @author Derek
	 */
	public static String getOBTaskType(){
		SQL sql = new SQL("select distinct TASK_TYPE_ID from OB_POSITION_TASK_TYPE",null);
		List taskTypeList = JdbcTemplateEx.getInstance().find(sql);
		String ttString = "";
		for(Iterator it=taskTypeList.iterator();it.hasNext();){
			Map m = (Map) it.next();
			ttString +=",'" + (String)m.get("TASK_TYPE_ID") + "'";
		}
		if("".equals(ttString)){
			logger.warn("no task type need to OB");
		}else
			ttString = ttString.substring(1);
		return ttString;
	}
	/**
	 * 从配置的外呼队列中导入数据至临时表
	 * @author Derek
	 * @return 导入案件数
	 */
	public synchronized static int importTempCase(String taskType){
		String sqlStr = SQLMapService.getSQLByName("importObTempCase");
		sqlStr = sqlStr.replaceFirst(":taskTypeId", taskType);
		SQL sql = new SQL(sqlStr,null);
		int count = JdbcTemplateEx.getInstance().update(sql);
		return count;
	}
	/**
	 * 进行筛选
	 * @param selector
	 * @return int[]{规则匹配案件数,差错案件数}
	 * @throws Exception 
	 */
//	public synchronized static int[] doSysSelect(DataSelectorTable table,Date bizDate) throws Exception{
//		ObDataSelectorHelper.lockSelecting();
//		try{
//			SelectorMessage message = doSelect(table,bizDate,0,"system");
//			int selCount = 0;
//			if(message!= null)
//				selCount = message.getCount();
//			int unMatchedCount = updateNomatchedCase(table,bizDate);
//			setCustSelectTimes(0);
//			
//			ObPositionJob posJob = ObPositionJobHelper.getInstance().getSysPositionJobTable();
//			
//			ObPositionJobHelper.clearActiveJobMap();
//			ObPositionJobHelper.enableMap(posJob.getTableId());
//			
//			return new int[]{selCount,unMatchedCount};
//		}catch(Exception ex){
//			logger.warn(ex);
//			logger.error(ex);
//			throw ex;
//		}finally{
//			ObDataSelectorHelper.unlockSelecting();
//		}
//	}
	/**
	 * 进行筛选
	 * @param selector
	 * @return SelectorMessage
	 * @throws Exception 
	 */
//	public synchronized static SelectorMessage doSelect(DataSelectorTable table,Date bizDate,int selectTimes,String userId) throws Exception{
//		if(table == null || table.getRowList()==null){
//			logger.warn("Selector is empty! exit");
//			return null;
//		}
//		java.text.SimpleDateFormat dateSdf = new SimpleDateFormat("yyyy-MM-dd");
//		int selCount = 0;
//		Calendar cal = Calendar.getInstance();
//		Set selector = table.getRowList();
//		List resultList = new ArrayList();
//		String updateStr = "update OB_TEMP_CASE set SELECT_RESULT=? ,SELECT_TIME=?,OB_CHANNEL=?,ISSELECTED='Y',SELECT_TIMES="
//			+selectTimes+" where ISSELECTED is null " 
//			+ (table.getTableType().equals("S")?"":"and TRANS_FLAG!='Y' ") + "and ";
//		for(Iterator it=selector.iterator();it.hasNext();){
//			DataSelectorRow row = (DataSelectorRow)it.next();
//			String whereSQL = row.getWhereSql();
//			// Edited by Derek @2011-08-12
//			whereSQL = whereSQL.replaceAll(":bizDate", dateSdf.format(bizDate));
//			// end
//			String sqlStr = updateStr + whereSQL;
//			List params = new ArrayList();
//			params.add(row.getRowResult());
//			params.add(new java.sql.Timestamp(cal.getTime().getTime()));
//			params.add(row.getObType());
//			SQL sql = new SQL(sqlStr,params);
//			System.out.println(sqlStr);
//			int count = JdbcTemplateEx.getInstance().update(sql);
//			selCount += count;
//			
//			ObCustSelectResultItem resultItem = new ObCustSelectResultItem();
//			resultItem.setSelectorResult(row.getRowResult());
//			resultItem.setObType(row.getObType());
//			resultItem.setCaseCount(count);
//			resultList.add(resultItem);
////			//记录日志
////			RPObSelection selLog = new RPObSelection();
////			selLog.setLogTime(new java.sql.Timestamp(cal.getTime().getTime()));
////			selLog.setBizDate(new java.sql.Date(bizDate.getTime()));
////			selLog.setRowResult(row.getRowResult());
////			selLog.setSelectorCount(new Integer(count));
////			selLog.setSelectorName(table.getTableName());
////			selLog.setUserId(userId);
////			HibernateTemplateEx.getInstance().save(selLog);
////			HibernateTemplateEx.getInstance().flush();
//		}
//		SelectorMessage message = new SelectorMessage();
//		message.setCount(selCount);
//		message.setResultList(resultList);
//		return message;
//	}
	/**
	 * 批次筛选中未匹配规则的案件设置为差错案件
	 * @return
	 */
	private synchronized static int updateNomatchedCase(DataSelectorTable table,Date bizDate){
		String code = WfConstantsImpl.getInstance().value("OB_NOMATCHED_CODE");
		
		String sqlStr = "update OB_TEMP_CASE set SELECT_RESULT=? ,SELECT_TIME=?,OB_CHANNEL='DC',ISSELECTED='Y' where ISSELECTED is null";
		
		Calendar cal = Calendar.getInstance();
		List params = new ArrayList();
		params.add(code);
		params.add(new java.sql.Timestamp(cal.getTime().getTime()));
		SQL sql = new SQL(sqlStr,params);
		int count = JdbcTemplateEx.getInstance().update(sql);
		
//		//记录日志
//		RPObSelection selLog = new RPObSelection();
//		selLog.setLogTime(new java.sql.Timestamp(cal.getTime().getTime()));
//		selLog.setBizDate(new java.sql.Date(bizDate.getTime()));
//		selLog.setRowResult(code);
//		selLog.setSelectorCount(new Integer(count));
//		selLog.setSelectorName(table.getTableName());
//		selLog.setUserId("system");
//		HibernateTemplateEx.getInstance().save(selLog);
//		HibernateTemplateEx.getInstance().flush();
		
		return count;
	}
	/**
	 * 获取筛选规则表
	 * @return
	 */
	public static DataSelectorTable getSysSelector(){
		String str = "select o from DataSelectorTable o where o.tableType='S'";
		SQL sql = new SQL(str,null);
		DataSelectorTable table = (DataSelectorTable)HibernateTemplateEx.getInstance().findOneByHql(sql);
		return table;
	}
	/**
	 * 更新外呼临时表中的案件状态--二次筛选
	 * @author Derek
	 * @return 更新数量
	 */
	public synchronized static int updateTaskStatus(){
		//将筛选标记置空
		String updateStr = "update OB_TEMP_CASE set ISSELECTED=null";
		SQL sql = new SQL(updateStr,null);
		int count = JdbcTemplateEx.getInstance().update(sql);
		// 更新任务状态
		updateStr = "update OB_TEMP_CASE otc set TASK_STATUS_ID=(select STATUS_ID from CM_TASK ct where otc.TASK_ID=ct.TASK_ID) where exists (select 1 from CM_TASK ct where otc.TASK_ID=ct.TASK_ID)";
		sql = new SQL(updateStr,null);
		count = JdbcTemplateEx.getInstance().update(sql);
		return count;
	}
	public synchronized static void lockSelecting(){
		if(SELECTING_FLAG == true)
			throw Exceptions.code("ob.Selecting");
		else
			SELECTING_FLAG = true;
	}
	public synchronized static void unlockSelecting(){
		SELECTING_FLAG = false;
	}
	
	public static synchronized int getCustSelectTimes(){
		if(CUST_SELECT_TIMES == -1){
			String str = "select max(SELECT_TIMES) from OB_TEMP_CASE";
			CUST_SELECT_TIMES = JdbcTemplateEx.getInstance().findInt(new SQL(str,null));
		}
		return CUST_SELECT_TIMES;
	}
//	public static synchronized int getCustSelectTimesLeft(){
//		// 改为读系统参数 Derek @2011-02-25
//		//return TOTAL_SELECT_TIMES - getCustSelectTimes();
//		return ObDataSelectorHelper.getInstance().getTotalSelTimesFromDB() - getCustSelectTimes();
//	}
	public static synchronized void setCustSelectTimes(int t){
		CUST_SELECT_TIMES = t;
	}
	//二次筛选
//	public synchronized static List doCustSelect(DataSelectorTable selectorTable,String userId) throws Exception{
//		ObDataSelectorHelper.lockSelecting();
//		try{
//			// update task status id;
//			updateTaskStatus();
//			Date bizDate = DateUtils.getBusinessDate("0001");
//			int selectTimes = getCustSelectTimes()+1;
//			SelectorMessage message = doSelect(selectorTable, bizDate, selectTimes, userId);
//			setCustSelectTimes(selectTimes);
//			List result = null;
//			if(message != null)
//				result = message.getResultList();
//			return result;
//		}catch(Exception ex){
//			throw ex;
//		}finally{
//			ObDataSelectorHelper.unlockSelecting();
//		}
//	}
	public synchronized static List generateCustData(String userId) throws Exception{
		int selectTimes = getCustSelectTimes();
		DataGenerator.getInstance().generateSecondData(null,selectTimes, userId);
//		OBDataGenerator.getInstance().sendFiles(null,true);
		List list = new ArrayList();
		File f = DataGenerator.getInstance().seTelCaseFile;
		if(f!=null&&f.exists())
			list.add(f.getName());
		f = DataGenerator.getInstance().seIvrCaseFile;
		if(f!=null&&f.exists())
			list.add(f.getName());
		f = DataGenerator.getInstance().seIvrAcctFile;
		if(f!=null&&f.exists())
			list.add(f.getName());
		
		return list;
	}
	
	public SQL getUnmatchCase(){
		String str = "select t from ObTempCase t where t.selectResult='C'";
	     sql = new SQL(str,null);
	     return sql;
	}
}
class SelectorMessage{
	private int count=0;
	private List resultList;
	public int getCount() {
		return count;
	}
	public void setCount(int count) {
		this.count = count;
	}
	public List getResultList() {
		return resultList;
	}
	public void setResultList(List resultList) {
		this.resultList = resultList;
	}
}
