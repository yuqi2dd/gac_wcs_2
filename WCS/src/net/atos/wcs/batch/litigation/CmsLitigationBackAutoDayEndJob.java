package net.atos.wcs.batch.litigation;


import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.litbackinfo.Middlelitegation;
import net.atos.wcs.entity.litbackinfo.MiddlelitegationId;
import net.atos.wcs.litiga.helper.LitigaFlagRecordHandler;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import com.atos.batch.ApplicationInstance;
import com.atos.batch.BatchRunListener;

/**
 *	CMS诉讼标识回传（关门）处理作业
 */
public class CmsLitigationBackAutoDayEndJob extends JobTask implements GacBatchConstants {

	static Logger logger = Logger.getLogger(JobTask.class);

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void cmsLitigationBackAutoDayEndJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2099);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_END);
		this.setTaskKey(GacBatchConstants.JOB_CMS_LITIGATION_BACK_AUTO_DAYEND);
		this.setTaskName(GacBatchConstants.JOB_CMS_LITIGATION_BACK_AUTO_DAYEND);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_CMS_LITIGATION_BACK_AUTO_DAYEND,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_CMS_LITIGATION_BACK_AUTO_DAYEND,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
 	@Override
 	public void rollBack(JobExecutionContext context) throws Exception {
 		// TODO Auto-generated method stub

 	}
 	public void importLit() throws Exception {
 		//如果两个时间一致，则需要从中间库同步数据
 		this.errorList.clear();
 		this.threadList.clear();
 		//加载中间表
 		this.getWorkThread("bd_middlelitegation").start();
 	
 		
 		// this.importBusinessDataJob();
 		while (this.threadList.size() != 0) {
 			this.clearList();
 			Thread.sleep(1000L * 5);
 		}

 		StringBuffer buffer = new StringBuffer();
 		for (Iterator<WorkThread> iter = this.errorList.iterator(); iter.hasNext();) {
 			buffer.append(iter.next().getErrorDesc()).append("\r\n");
 		}

 		if (buffer.toString().length() > 0)
 			throw new Exception(buffer.toString());
 	}
 	

 	@Override
 	public void run(JobExecutionContext context) throws Exception {
 		//如果两个时间一致，则需要从中间库同步数据
 		this.errorList.clear();
 		this.threadList.clear();
 		//加载中间表
 		this.getWorkThread("bd_middlelitegation").start();
 	
 		
 		// this.importBusinessDataJob();
 		while (this.threadList.size() != 0) {
 			this.clearList();
 			Thread.sleep(1000L * 5);
 		}

 		StringBuffer buffer = new StringBuffer();
 		for (Iterator<WorkThread> iter = this.errorList.iterator(); iter.hasNext();) {
 			buffer.append(iter.next().getErrorDesc()).append("\r\n");
 		}

 		if (buffer.toString().length() > 0)
 			throw new Exception(buffer.toString());

 	}

 	private int threadNum = 1;

 	private List<WorkThread> threadList = new ArrayList<WorkThread>();
 	
 	private List<WorkThread> errorList = new ArrayList<WorkThread>();

 	private synchronized void clearList() {
 		for (Iterator<WorkThread> iter = this.threadList.iterator(); iter.hasNext();) {
 			WorkThread thread = iter.next();
 			String workStatus = thread.getWorkStatus();
 			if (WorkThread.PENDING.equals(workStatus)) continue;
 			else if (WorkThread.RUNNING.equals(workStatus)) continue;
 			if (WorkThread.FAILURE.equals(workStatus)) errorList.add(thread);
 			iter.remove();
 		}
 	}

 	private synchronized WorkThread getWorkThread(String tableName) throws Exception {
 		while (this.threadList.size() == this.threadNum) {
 			this.clearList();
 			Thread.sleep(1000L * 5);
 		}
 		WorkThread thread = new WorkThread(this, tableName);
 		this.threadList.add(thread);
 		return thread;
 	}

 	class WorkThread extends Thread {

 		public static final String PENDING = "P";
 		public static final String RUNNING = "R";
 		public static final String SUCCESS = "S";
 		public static final String FAILURE = "F";

 		private JobTask jobTask;

 		private String tableName;

 		private String workStatus;

 		private String errorDesc;

 		public WorkThread(JobTask jobTask, String tableName) {
 			super();
 			this.jobTask = jobTask;
 			this.tableName = tableName;
 			this.workStatus = PENDING;
 		}

 		public void run() {
 			try {
 				JdbcTemplateEx jdbc=new JdbcTemplateEx();
 				this.workStatus = RUNNING;
 				System.out.println("-------开始处理---"+tableName);
 				String needToDoSQL = "select count(1) from " + tableName;
 			
 				int needToDo = JdbcTemplateEx.getInstance().queryForInt(needToDoSQL);
 				//int needToDo = 	HibernateTemplateEx.getInstance().find(needToDoSQL);
 				addMessages(tableName + "需要处理数量" + needToDo + "...");
 				this.handleTable(tableName);
 				String currToDoSQL = "select count(1) from " + tableName;
 				int currToDo = JdbcTemplateEx.getInstance().queryForInt(currToDoSQL);
 				addMessages(tableName + "成功处理数量" + currToDo + "!");
 				
 				//this.addMessage(tableName + "成功处理数量" + currToDo + "!");
 				System.out.println(tableName + "成功处理数量" + currToDo + "!");
 				this.workStatus = SUCCESS;
 			} catch (Exception e) {
 				//e.printStackTrace();
 				this.workStatus = FAILURE;
 				this.errorDesc = e.getMessage() != null ? e.getMessage() : e.toString();
 				addMessage("CMS诉讼标识回传（关门）处理失败...");
  				logger.info("CMS诉讼标识回传（关门）处理失败...",e);
 			}
 		}

 		private void handleTable(final String tableName) {
 			HibernateRunnable callback = new HibernateRunnable(){
 				public Object doInHibernate(Session session) throws HibernateException {
 					String remoteName = getRemoteTableName(tableName.split("_")[1]);
 					List<Middlelitegation> litBackList=new ArrayList<Middlelitegation>();
 					
 					SQL caseSql = SQL.begin().sql("select * from "+tableName+" where SEND_STATUS = 'N'").end();
 					List caseList = JdbcTemplateEx.getInstance().find(caseSql);
 					if(caseList!=null&&caseList.size()>0){
 							for(int i=0;i<caseList.size();i++){
 								Map caseMap=(Map) caseList.get(i);
 								Middlelitegation middleLitigation=new Middlelitegation();
 								MiddlelitegationId id=new MiddlelitegationId();
 								id.setContractno(caseMap.get("CONTRACTNO")+"");
 								id.setSeqno(Long.parseLong(caseMap.get("SEQNO")+""));
 								middleLitigation.setId(id);
 								middleLitigation.setBprole(caseMap.get("BPROLE")+"");
 								middleLitigation.setPetitionamount(caseMap.get("PETITIONAMOUNT")==null?0d:Double.parseDouble(caseMap.get("PETITIONAMOUNT")+""));
 								middleLitigation.setRequesttype(caseMap.get("REQUESTTYPE")+"");
 								middleLitigation.setRequestdate(caseMap.get("REQUESTDATE")+"");
 								middleLitigation.setRequestime(caseMap.get("REQUESTIME")+"");
 								middleLitigation.setRequestuserid(caseMap.get("REQUESTUSERID")+"");
 								middleLitigation.setReqeustusername(caseMap.get("REQEUSTUSERNAME")+"");
 								middleLitigation.setRequeststatus("0");
 								String message=caseMap.get("MESSAGE")+"";
 								if(message==null||"".equals(message)||"null".equals(message)){
 									middleLitigation.setMessage("");
 								}else{
 									middleLitigation.setMessage(message);
 								}
 								litBackList.add(middleLitigation);
 							}
 						
			
 					}
 					for(int i=0;i<litBackList.size();i++){
 						Middlelitegation litback=litBackList.get(i);
 						//读取所有的数据从bd_middlelitegation表中
 						String sqlMiddleStr = "insert into "+remoteName+" (SEQNO,CONTRACTNO,BPROLE,PETITIONAMOUNT," +
 								"REQUESTTYPE,REQUESTDATE,REQUESTIME,REQUESTUSERID,REQEUSTUSERNAME,REQUESTSTATUS,MESSAGE" +
 								") values " +"('"+litback.getId().getSeqno()+"','"+litback.getId().getContractno()
 								+"','"+ litback.getBprole() +"',"+ litback.getPetitionamount() +",'"+ litback.getRequesttype() +"',"
 								+ litback.getRequestdate() +","+ litback.getRequestime() +",'"+ litback.getRequestuserid()
 								+"','"+ litback.getReqeustusername() +"','"+ litback.getRequeststatus() +"','"+ litback.getMessage()
 								+"')";
 					
 						JdbcTemplateEx.getInstance().execute(sqlMiddleStr);
 						JdbcTemplateEx.getInstance().execute("update  " + tableName+" set SEND_STATUS ='Y' where SEQNO='"+litback.getId().getSeqno()+"'");
 						//更新CM_CASE_SUM表中的OD_LB_FLAG状态为Y
 						String updateCaseSumFlag = "update  cm_case_sum set  OD_LB_FLAG ='Y' where CASE_ID in (select case_id from cm_contract_sum where contract_no = '"+litback.getId().getContractno()+"' )";
 						JdbcTemplateEx.getInstance().execute(updateCaseSumFlag);
 						SQL hql = SQL.begin().sql("select o from CaseSumNew o ,ContractSum cs where cs.caseId = o.caseId and cs.contractNo = ? ",litback.getId().getContractno()).end();
 						CaseSumNew caseSumNew =(CaseSumNew) HibernateTemplateEx.getInstance().findOneByHql(hql);
 						if(caseSumNew!=null){
 							//(CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class, litback.getCaseId());
 							LitigaFlagRecordHandler.getInstance().batchLitigaRecord(caseSumNew, "SYSTEM");
 						}
 					}
 					//JdbcTemplateEx.getInstance().execute("insert /* + append */ into " + remoteName + " select * from " + tableName);
 				//	JdbcTemplateEx.getInstance().execute("truncate table " + tableName);
 					return null;
 				}};
 				
 				
 				HibernateTemplateEx hibernateEx=	HibernateTemplateEx.getInstance();
 				hibernateEx.runInTransaction(callback);
 			
 		}

 		private String getRemoteTableName(String tableName) {
 			return tableName + "@" + DBLINK_NAME_INTERFACE;
 		}

 		protected void addMessage(String message) {
 			this.jobTask.addMessages(message);
 		}

 		public String getWorkStatus() {
 			return this.workStatus;
 		}

 		public String getErrorDesc() {
 			return errorDesc;
 		}
 	}

        


}

