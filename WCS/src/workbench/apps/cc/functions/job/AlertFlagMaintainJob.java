/**
 * Created on 2007-4-12
 * Copyright Atos Origin. All rights reserved.
 *
 */
package workbench.apps.cc.functions.job;

import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.quartz.JobExecutionContext;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.object.BatchSqlUpdate;
import org.springframework.util.Assert;

import workbench.apps.cc.entity.constants.CCParamConstants;
import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;

/**
 * DOCUMENT ME!
 * Batch update casesum alertflag, 
 * system param define the casesum.cycledue to be set alert flag 'Y1'.
 * 30 days after the alert flag been set, the flag will be increased from 'Y(n)' to 'Y(n+1)';
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-4-12
 */
public class AlertFlagMaintainJob extends JobTask {
	
	private final Log logger = LogFactory.getLog(this.getClass());
	
	Date bisinessDate;
	
	private  final int CYCLE_DAYS=30;
	
	int alertLimitValue=4;
	
	private DataSource dataSource;
	
	BatchSqlUpdate batchSqlUpdate;
	
	private final int[] types= new int[]{Types.VARCHAR,Types.DATE,Types.CHAR};
	
	private final int maxBatchSize=1000;
	
	final String  sqlExpression="update cm_case_sum set alert_flag=?,alert_flag_date=? where case_id=? ";
	
	private final int dayTime = 60*60*1000*24;
	
	private boolean selfInit=true;
	
	void init(){
		bisinessDate = this.getBizDate();
		String alertLimit = SysParamHandler.getInstance().getParamValue(CCParamConstants.SYS_PARAM_ALERT_LIMIT);
		Assert.notNull(alertLimit);
		alertLimitValue = Integer.parseInt(alertLimit);
		this.dataSource =JdbcTemplateEx.getInstance().getDataSource();
		batchSqlUpdate = new BatchSqlUpdate(dataSource,sqlExpression,types,maxBatchSize);
		
	}

	/** 
	 * @see workbench.functions.quartznew.JobTask#run(org.quartz.JobExecutionContext)
	 */
	public void run(JobExecutionContext context) throws Exception {
		if(selfInit)
			this.init();
		if(logger.isInfoEnabled()) {
			logger.info("buisness date:"+bisinessDate);
			logger.info("alert_limit:"+alertLimitValue);
			logger.info("updateAcctsqlExpression"+sqlExpression);
		}
		//handle every biz day.
		List list = this.findCaseSumAlertInfo();
		List updateList = new ArrayList();
		for (Iterator iter2 = list.iterator(); iter2.hasNext();) {
			Map info = (Map) iter2.next();
			if(handleAlertFlag(info)) {
				updateList.add(info);
			}
		}
		try {
			updateAlertInfo(updateList);
		}catch (Exception e) {
			if (e instanceof SQLException) {
				SQLException sqle = (SQLException) e;
				sqle.getNextException().printStackTrace();
			}
			if (e instanceof BadSqlGrammarException) {
				BadSqlGrammarException sqle = (BadSqlGrammarException) e;
				sqle.getSQLException().getNextException().printStackTrace();
			}
			logger.error("update Alert flag failed",e);
		}
	}
	
	/**
	 * 	
	 * @param info
	 * @return  true ,need update, false, do not update.
	 */
	boolean handleAlertFlag(Map info) {
		if(info.get("alert_flag")!=null&& !CCaseConstants.ALERT_FALG_DEFAULT.equals(info.get("alert_flag"))) {
			if(info.get("alert_flag_date")!=null) {
				Date date = (Date) info.get("alert_flag_date");
				if((bisinessDate.getTime()-date.getTime())/dayTime>=CYCLE_DAYS){
					int count = (int)((bisinessDate.getTime()-date.getTime())/dayTime)/CYCLE_DAYS;
					info.put("alert_flag", this.addAlertFalg((String) info.get("alert_flag"),count));
					info.put("alert_flag_date", bisinessDate);
					return true;
				}
			}else {
				info.put("alert_falg_date", bisinessDate);
				return true;
			}
		}else {
			if(info.get("case_acctcycdue")==null) {
				//do nothing
			}else {
				int cycDue = Integer.parseInt((String) info.get("case_acctcycdue"));
				if (cycDue>=alertLimitValue) {
					info.put("alert_flag", CCaseConstants.ALERT_FLAG+1);
					info.put("alert_flag_date", bisinessDate);
					return true;
				}else {
					//donothing
				}
			}
		}
		return false;
	}
	
	
	void updateAlertInfo(List infoList) {
		Object[] parameterValue = new Object[3];
		for (Iterator iter = infoList.iterator(); iter.hasNext();) {
			Map	 info = (Map) iter.next();
			String alert_flag = (String) info.get("alert_flag");
			String case_id = (String) info.get("case_id");
			Date date = (Date) info.get("alert_flag_date");
			java.sql.Date sqlDate= new java.sql.Date(date.getTime());
			parameterValue[0]=alert_flag;
			parameterValue[1]=sqlDate;
			parameterValue[2]=case_id;
			if(logger.isDebugEnabled()) 
				logger.debug(info);
			batchSqlUpdate.update(parameterValue);
		}
		
		batchSqlUpdate.flush();
//		JdbcTemplateEx.getInstance().batchUpdate(new String[] {});
		
	}
	
	/**
	 * @param Flag format "Yn"(n: 1-3), for example "Y1";
	 * @return
	 */
	String addAlertFalg(String oldAlertFlag,int count) {
		if(oldAlertFlag==null)
			return CCaseConstants.ALERT_FLAG+1;
		int orig = new Integer(oldAlertFlag.substring(1)).intValue();
		return CCaseConstants.ALERT_FLAG+(orig+count);
	}
	
	List findCaseSumAlertInfo() {
		SQL sql = SQL.begin().sql(" select case_id,case_acctcycdue,alert_flag,alert_flag_date ")
						.sql("from cm_case_sum ").end();
		
		return JdbcTemplateEx.getInstance().find(sql);
	}
	

	/** 
	 * @see workbench.functions.quartznew.JobTask#rollBack(org.quartz.JobExecutionContext)
	 */
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException();
	}

	public DataSource getDataSource() {
		return dataSource;
	}

	public void setDataSource(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	public Date getBisinessDate() {
		return bisinessDate;
	}

	public boolean isSelfInit() {
		return selfInit;
	}

	public void setBisinessDate(Date bizDate) {
		this.bisinessDate = bizDate;
	}

	public void setSelfInit(boolean selfInit) {
		this.selfInit = selfInit;
	}

}
