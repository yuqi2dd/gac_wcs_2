package net.atos.wcs.batch.collectionDataMigration;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.batch.GacBatchHandler;
import net.atos.wcs.batch.gl.GlEveryDayTaskJob;
import net.atos.wcs.entity.strawbuyer.StrawBuyer;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.apps.css.job.agent.AgentConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;

public class ImportCollectionDataMigrationJob  extends JobTask implements AgentConstants, TfsBatchConstants {  
	static Logger logger = Logger.getLogger(GlEveryDayTaskJob.class);
	public void importDataMigrationCollectionDataJob() throws Exception  

    {   	
		//催收数据迁移
		this.errorList.clear();
		this.threadList.clear();
		this.getWorkThread("COLLECTION_FOLLOWUP_DETAIL").start();//CMS催收历史明细表
 		this.getWorkThread("collection_result_code").start();//案案件标识表
 		this.getWorkThread("bp_address_htr").start();//客户地址修改记录表
 		this.getWorkThread("bp_phone_htr").start();//客户电话修改记录表
 		this.getWorkThread("bp_bank_htr").start();//还款账号变更记录表
 		this.getWorkThread("collection_followup_htr").start();//代购信息修改历史表
 		this.getWorkThread("litigation_hearing_detail").start();//案件诉讼信息(记录下次开庭日期等信息)
 		this.getWorkThread("litigation_detail").start();//案件诉讼信息(记录案件基础信息)
 		this.getWorkThread("COLLECTION_FEILD_VISIT").start();//实地历史信息表
 		this.getWorkThread("TRANSACTION_DETAIL").start();//罚息减免情况表
 		this.getWorkThread("LITIGATED_CONTRACT_SECTION").start();//合同与诉讼关联信息表
 		
 		this.processStrawBuyerInfo();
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
	
	
	public void processStrawBuyerInfo(){
		HibernateRunnable callback = new HibernateRunnable(){
				public Object doInHibernate(Session session) throws HibernateException {
					System.out.println("------------开始处理代购信息-----------");
					//更新cm_case_sum的代购标识
					String sqlUpdate = " update cm_case_sum ccs set (ccs.strawbuyer_flag) =  ( select cfd.straw_buyer_ind  from collection_followup_detail cfd where   cfd.seq_id=(select max(seq_id) from collection_followup_detail cfd where cfd.contract_id=ccs.contract_id )   ) where ccs.display_flag = 'Y' ";
					 JdbcTemplateEx.getInstance().execute(sqlUpdate);	
						String sqlCommit = " commit ";
						 JdbcTemplateEx.getInstance().execute(sqlCommit);	
					 //当代购标识为T时，将其对应数据插入bd_straw_buyer
					 JdbcTemplateEx.getInstance().execute("truncate table BD_STRAW_BUYER" );
					 System.out.println("------------开始清除WCS代购信息-----------");
					 //查询存在代购的案件
					 SQL sqlCaseSum= SQL.begin().sql("select ccs.case_id,ccs.contract_id from cm_case_sum ccs where ccs.strawbuyer_flag='T'").end();
					 List listCaseSum = JdbcTemplateEx.getInstance().find(sqlCaseSum);
						if(listCaseSum!=null&listCaseSum.size()>0){
							for(int i=0;i<listCaseSum.size();i++){
							Map map=(Map) listCaseSum.get(i);
							String case_id=map.get("case_id")+"";	
							String contract_id=map.get("contract_id")+"";
							//从collection_followup_detail表中查询出对应代购信息
							SQL sqlStrawer= SQL.begin().sql("select cfd.straw_buyer_ind,cfd.straw_buyer_nme,cfd.straw_buyer_nbr from collection_followup_detail cfd where cfd.seq_id=(select max(seq_id) from collection_followup_detail cfd where cfd.contract_id= "+contract_id+")").end();
							 List listStrawer = JdbcTemplateEx.getInstance().find(sqlStrawer);
							 if(listStrawer!=null&&listStrawer.size()>0){
							 for(int j=0;j<listStrawer.size();j++){
								 Map mapStrawer=(Map) listStrawer.get(j);
									String straw_buyer_ind=mapStrawer.get("straw_buyer_ind")+"";	
									String straw_buyer_nme=mapStrawer.get("straw_buyer_nme")+"";
									String straw_buyer_nbr=mapStrawer.get("straw_buyer_nbr")+"";
									StrawBuyer buyer=new StrawBuyer(case_id, straw_buyer_ind,
											straw_buyer_nme, straw_buyer_nbr,
											"", "",
											"", "");
									HibernateTemplateEx.getInstance().save(buyer);
								 
							 }
							 }
							}
						}
					System.out.println("------------处理代购信息成功!-----------");	
					return null;
				}};
			HibernateTemplateEx.getInstance().runInTransaction(callback);
		
			
		 
	}
     

 	@Override
 	public void rollBack(JobExecutionContext context) throws Exception {
 		// TODO Auto-generated method stub

 	}

 	@Override
 	public void run(JobExecutionContext context) throws Exception {

 		this.threadList.clear();

 		this.getWorkThread("repayment_plan").start();
 		this.getWorkThread("rental_amortization_schedule").start();
 		this.getWorkThread("contract_receivable_paid").start();
 		this.getWorkThread("receivable_paid").start();
 		this.getWorkThread("rental_trans").start();
 		this.getWorkThread("giro_format").start();
 		this.getWorkThread("bp_phone").start();
 		this.getWorkThread("contract_bp").start();
 		this.getWorkThread("bp_address").start();
 		this.getWorkThread("bp_main").start();
 		this.getWorkThread("bp_relationship").start();
 		this.getWorkThread("bp_individual").start();
// 		this.getWorkThread("collection_followup_detail").start();
 		this.getWorkThread("financial_agreement").start();
 		this.getWorkThread("contract_address").start();
 		this.getWorkThread("insurance_policy_detail").start();
 		this.getWorkThread("rental_overdue").start();
 		this.getWorkThread("bp_company").start();
 		this.getWorkThread("rental_overdue_trans").start();
 		this.getWorkThread("contract_bank_info").start();
 		this.getWorkThread("vehicle_information").start();
 		this.getWorkThread("contract").start();
 		this.getWorkThread("ctr_charge_receivable_trans").start();
 		this.getWorkThread("ctr_charge_receivable").start();
 		this.getWorkThread("contract_lien_info").start();
 		this.getWorkThread("contract_restructure").start();
 		this.getWorkThread("job_run_log").start();
 		this.getWorkThread("bp_email").start();
 		this.getWorkThread("processing_date").start();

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
 				logger.info("-------开始处理---"+tableName);
 				System.out.println("-------开始处理---"+tableName);
 				String needToDoSQL = "select count(1) from " + getRemoteTableName(tableName);
 			
 				int needToDo = JdbcTemplateEx.getInstance().queryForInt(needToDoSQL);
 				//int needToDo = 	HibernateTemplateEx.getInstance().find(needToDoSQL);
 				logger.info(tableName + "需要处理数量" + needToDo + "...");
 				System.out.println(tableName + "需要处理数量" + needToDo + "...");
 				this.handleTable(tableName);
 				String currToDoSQL = "select count(1) from " + tableName;
 				int currToDo = JdbcTemplateEx.getInstance().queryForInt(currToDoSQL);
 				logger.info(tableName + "成功处理数量" + currToDo + "!");
 				System.out.println(tableName + "成功处理数量" + currToDo + "!");
 				this.workStatus = SUCCESS;
 			} catch (Exception e) {
 				e.printStackTrace();
 				this.workStatus = FAILURE;
 				this.errorDesc = e.getMessage() != null ? e.getMessage() : e.toString();
 				logger.info(errorDesc);
 			}
 		}

 		private void handleTable(final String tableName) {
 			HibernateRunnable callback = new HibernateRunnable(){
 				public Object doInHibernate(Session session) throws HibernateException {
 					JdbcTemplateEx.getInstance().execute("truncate table " + tableName);
 					String remoteName = getRemoteTableName(tableName);
 					JdbcTemplateEx.getInstance().execute("insert /* + append */ into " + tableName + " select * from " + remoteName);
 					return null;
 				}};
 			HibernateTemplateEx.getInstance().runInTransaction(callback);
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
