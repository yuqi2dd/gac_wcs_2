package net.atos.wcs.batch.litigation;


import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
import workbench.functions.quartznew.SchedulerService;

import com.atos.batch.BatchRunListener;

/**
 * @author jiahui wang
 *	同步CMS核销跑批
 */
public class CmsLitigationBackAutoJob extends JobTask implements GacBatchConstants{

	static Logger logger = Logger.getLogger(CmsLitigationBackAutoJob.class);
	
	
	public void litBackAuto(ApplicationContext ctx) throws Exception{
		this.setSeq(2499);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_LB_AUTO_RULE);
		this.setTaskName(GacBatchConstants.JOB_LB_AUTO_RULE);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_LB_AUTO_RULE,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_LB_AUTO_RULE,
				 SchedulerConstant.JOB_STATUS_STOPPED,".2");
	}
	public void litBack() throws Exception{
		logger.info("开始CMS诉讼标识回传任务跑批...");
		try {
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				public Object doInHibernate(Session session) throws HibernateException {
					//查询需回传的lit标识数据
				List<Middlelitegation> litBackList=new ArrayList<Middlelitegation>();
				//从参数表中读取需回传LIT标识的条件
				SQL paramSql = SQL.begin().sql("select  ssp.param_value from sm_system_param ssp where ssp.param_name ='LIT_BACK' ").end();
				List paramList = JdbcTemplateEx.getInstance().find(paramSql);
				SQL paramSql2 = SQL.begin().sql("select  ssp.param_value from sm_system_param ssp where ssp.param_name ='REPOSS_DAYS' ").end();
				List paramList2 = JdbcTemplateEx.getInstance().find(paramSql2);
				//默认收车天数10天，逾期天数180天，诉讼标识回传
				int overdueDays = 180;
				int repossDays = 10;
				if(paramList!=null&&paramList.size()>0){
					Map overdueDaysMap=(Map) paramList.get(0);
					overdueDays=Integer.parseInt(overdueDaysMap.get("param_value")+"");
				}
				if(paramList2!=null&&paramList2.size()>0){
					Map repossDaysMap=(Map) paramList2.get(0);
					repossDays=Integer.parseInt(repossDaysMap.get("param_value")+"");	
				}
					//查询需要回传的案件逾期天数为大于paramValue的且odLBFlag为N的
				SQL caseSql = SQL.begin().sql("select ccs.case_id,ccs.contract_no,ccs.residual_total_amt,pld.arbitration_money from cm_contract_sum ccs ,pm_litiga_detail pld where (ccs.overdue_dd >"+overdueDays
									+" or (sysdate-ccs.reposs_date) >= "+repossDays+"  and (ccs.od_lb_flag='N' or ccs.od_lb_flag is null) and pld.case_id=ccs.case_id").end();
				List caseList = JdbcTemplateEx.getInstance().find(caseSql);
				if(caseList!=null&&caseList.size()>0){
					for(int i=0;i<caseList.size();i++){
						Map caseMap=(Map) caseList.get(i);
						Middlelitegation middleLitigation=new Middlelitegation();
						middleLitigation.setCaseId(caseMap.get("case_id")+"");
						String contractNo=caseMap.get("contract_no")+"";
						//获取seq
						SQL sqlSeq = SQL.begin()
						.sql("SELECT SEQ_MIDDLELITEGATION.NEXTVAL FROM dual").end();
						List listSEQ = JdbcTemplateEx.getInstance().find(sqlSeq);
						Map map = (Map) listSEQ.get(0);
						long seq = Long.valueOf(map.get("NEXTVAL").toString());
						
						MiddlelitegationId id=new MiddlelitegationId();
						id.setContractno(contractNo);
						id.setSeqno(seq);
						
						middleLitigation.setId(id);
						String arbitrationMoney=caseMap.get("arbitration_money")+"";
						//判断仲裁标的额是否为空，若为空则取剩余金额总计
						DecimalFormat df = new DecimalFormat("#.00");
						if(arbitrationMoney==null||"".equals(arbitrationMoney)||"null".equals(arbitrationMoney)){
							String residueTotalAmt=caseMap.get("residual_total_amt")+"";
							if(residueTotalAmt==null||"".equals(residueTotalAmt)||"null".equals(residueTotalAmt)){
								middleLitigation.setPetitionamount(0d);
							}else{
								logger.info(df.format(Double.parseDouble(residueTotalAmt)));
								String d=df.format(Double.parseDouble(residueTotalAmt));
								middleLitigation.setPetitionamount(Double.parseDouble(d	));
							}
						}else{
							logger.info(df.format(Double.parseDouble(arbitrationMoney)));
							String d=df.format(Double.parseDouble(arbitrationMoney));
							middleLitigation.setPetitionamount(Double.parseDouble(d));
						}
						middleLitigation.setBprole("00003");
						middleLitigation.setRequesttype("O");
						litBackList.add(middleLitigation);
						
					}
				}
				  //获取申请合同号序列编号，从统计表中查询。		
				for(int i=0;i<litBackList.size();i++){
					Middlelitegation litback=litBackList.get(i);
					Date bizDate = SchedulerService.getBizDate("0001");
					 //获取请求日期与时间
					 Date currentTime = new Date();
					 SimpleDateFormat formatterTime = new SimpleDateFormat("HHmmss");
					 SimpleDateFormat formatterDate = new SimpleDateFormat("yyyyMMdd");
					 String currentDateTime=formatterTime.format(currentTime).toString().toLowerCase();
					//获取当前用户账户
					 String userId="WCS";
					 String userName="WCS";
					 String requestStatus="2";
					 String message="";
					 
					 litback.setRequestime(currentDateTime);
					 litback.setRequestdate(formatterDate.format(bizDate).toString());
					 litback.setRequestuserid(userId);
					 litback.setReqeustusername(userName);
					 litback.setRequeststatus(requestStatus);
					 litback.setMessage(message);
					 //往中间库插入数据
					 String sqlMiddleStr = "insert into BD_MIDDLELITEGATION (SEQNO,CONTRACTNO,BPROLE,PETITIONAMOUNT," +
						"REQUESTTYPE,REQUESTDATE,REQUESTIME,REQUESTUSERID,REQEUSTUSERNAME,REQUESTSTATUS,MESSAGE,SEND_STATUS" +
						") values " +
						"('"+litback.getId().getSeqno()+"','"+litback.getId().getContractno()
						+"','"+ litback.getBprole() +"',"+ litback.getPetitionamount() +",'"+ litback.getRequesttype() +"',"
						+ litback.getRequestdate() +","+ litback.getRequestime() +",'"+ litback.getRequestuserid()
						+"','"+ litback.getReqeustusername() +"','"+ litback.getRequeststatus() +"','"+ litback.getMessage()
						+"','N')";
					 JdbcTemplateEx.getInstance().execute(sqlMiddleStr);
					 //更新CM_CASE_SUM表中的OD_LB_FLAG状态为Y
						String updateCaseSumFlag = "update  cm_case_sum set  OD_LB_FLAG ='Y' where CASE_ID ='"+litback.getCaseId()+"'";
						 JdbcTemplateEx.getInstance().execute(updateCaseSumFlag);	
						 CaseSumNew caseSumNew = (CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class, litback.getCaseId());
						 LitigaFlagRecordHandler.getInstance().batchLitigaRecord(caseSumNew, "SYSTEM");
					 
				}
				logger.info("CMS诉讼标识回传任务跑批成功完成...");
					return null;
					}
			});
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("CMS诉讼标识回传跑批失败:"+e.getMessage(),e);
			throw e;
		}
	}
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#run(org.quartz.JobExecutionContext)
	 */
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("开始CMS诉讼标识回传任务跑批...");
		logger.info("开始CMS诉讼标识回传任务跑批...");
		try {
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				public Object doInHibernate(Session session) throws HibernateException {
					//查询需回传的lit标识数据
					List<Middlelitegation> litBackList=new ArrayList<Middlelitegation>();
					//从参数表中读取需回传LIT标识的条件
					SQL paramSql = SQL.begin().sql("select  ssp.param_value from sm_system_param ssp where ssp.param_name ='LIT_BACK' ").end();
					List paramList = JdbcTemplateEx.getInstance().find(paramSql);
					SQL paramSql2 = SQL.begin().sql("select  ssp.param_value from sm_system_param ssp where ssp.param_name ='REPOSS_DAYS' ").end();
					List paramList2 = JdbcTemplateEx.getInstance().find(paramSql2);
					//默认收车天数10天，逾期天数180天，诉讼标识回传
					int overdueDays = 180;
					int repossDays = 10;
					if(paramList!=null&&paramList.size()>0){
						Map overdueDaysMap=(Map) paramList.get(0);
						overdueDays=Integer.parseInt(overdueDaysMap.get("param_value")+"");
					}
					if(paramList2!=null&&paramList2.size()>0){
						Map repossDaysMap=(Map) paramList2.get(0);
						repossDays=Integer.parseInt(repossDaysMap.get("param_value")+"");	
					}
						//查询需要回传的案件逾期天数为大于paramValue的且odLBFlag为N的或为空

					SQL caseSql = SQL.begin().sql("select ccs.case_id,ccs.contract_no,ccs.residual_total_amt from cm_contract_sum ccs  where ((ccs.overdue_dd >"+overdueDays+
		                " or ((select sc.curr_date from sm_cutover sc where sc.case_type_id='0001')- ccs.reposs_date) >="+repossDays+")  and (ccs.od_lb_flag='N' or ccs.od_lb_flag is null)) or ccs.od_lb_flag='W'").end();
					List caseList = JdbcTemplateEx.getInstance().find(caseSql);
					if(caseList!=null&&caseList.size()>0){
						for(int i=0;i<caseList.size();i++){
							Map caseMap=(Map) caseList.get(i);
							Middlelitegation middleLitigation=new Middlelitegation();
							middleLitigation.setCaseId(caseMap.get("case_id")+"");
							String contractNo=caseMap.get("contract_no")+"";
							//获取seq
							SQL sqlSeq = SQL.begin()
							.sql("SELECT SEQ_MIDDLELITEGATION.NEXTVAL FROM dual").end();
							List listSEQ = JdbcTemplateEx.getInstance().find(sqlSeq);
							Map map = (Map) listSEQ.get(0);
							long seq = Long.valueOf(map.get("NEXTVAL").toString());
							
							MiddlelitegationId id=new MiddlelitegationId();
							id.setContractno(contractNo);
							id.setSeqno(seq);
							
							middleLitigation.setId(id);
							
							SQL moneySql= SQL.begin().sql("select pld.arbitration_money from pm_litiga_detail pld where pld.case_id= '"+caseMap.get("case_id")+"'" ).end();
							List moneyList = JdbcTemplateEx.getInstance().find(moneySql);
							String arbitrationMoney="";
							if(moneyList!=null&&moneyList.size()>0){
								Map moneyMap=(Map) moneyList.get(0);
								arbitrationMoney=moneyMap.get("arbitration_money")+"";
							}
							//判断仲裁标的额是否为空，若为空则取剩余金额总计
							DecimalFormat df = new DecimalFormat("#.00");
							if(arbitrationMoney==null||"".equals(arbitrationMoney)||"null".equals(arbitrationMoney)){
								String residueTotalAmt=caseMap.get("residual_total_amt")+"";
								if(residueTotalAmt==null||"".equals(residueTotalAmt)||"null".equals(residueTotalAmt)){
									middleLitigation.setPetitionamount(0d);
								}else{
									df.format(Double.parseDouble(residueTotalAmt));
									middleLitigation.setPetitionamount(Double.parseDouble(	df.format(Double.parseDouble(residueTotalAmt))));
								}
							}else{
								middleLitigation.setPetitionamount(Double.parseDouble(	df.format(Double.parseDouble(arbitrationMoney))));
							}
							middleLitigation.setBprole("00003");
							middleLitigation.setRequesttype("O");
							litBackList.add(middleLitigation);
							
						}
					}
					  //获取申请合同号序列编号，从统计表中查询。		
					for(int i=0;i<litBackList.size();i++){
						Middlelitegation litback=litBackList.get(i);
						Date bizDate = SchedulerService.getBizDate("0001");
						 //获取请求日期与时间
						 Date currentTime = new Date();
						 SimpleDateFormat formatterTime = new SimpleDateFormat("HHmmss");
						 SimpleDateFormat formatterDate = new SimpleDateFormat("yyyyMMdd");
						 String currentDateTime=formatterTime.format(currentTime).toString().toLowerCase();
						//获取当前用户账户
						 String userId="WCS";
						 String userName="WCS";
						 String requestStatus="2";
						 String message="";
						 
						 litback.setRequestime(currentDateTime);
						 litback.setRequestdate(formatterDate.format(bizDate).toString());
						 litback.setRequestuserid(userId);
						 litback.setReqeustusername(userName);
						 litback.setRequeststatus(requestStatus);
						 litback.setMessage(message);
						 //往中间库插入数据
						 String sqlMiddleStr = "insert into BD_MIDDLELITEGATION (SEQNO,CONTRACTNO,BPROLE,PETITIONAMOUNT," +
							"REQUESTTYPE,REQUESTDATE,REQUESTIME,REQUESTUSERID,REQEUSTUSERNAME,REQUESTSTATUS,MESSAGE,SEND_STATUS" +
							") values " +
							"('"+litback.getId().getSeqno()+"','"+litback.getId().getContractno()
							+"','"+ litback.getBprole() +"',"+ litback.getPetitionamount() +",'"+ litback.getRequesttype() +"',"
							+ litback.getRequestdate() +","+ litback.getRequestime() +",'"+ litback.getRequestuserid()
							+"','"+ litback.getReqeustusername() +"','"+ litback.getRequeststatus() +"','"+ litback.getMessage()
							+"','N')";
						 JdbcTemplateEx.getInstance().execute(sqlMiddleStr);
						 //更新CM_CASE_SUM表中的OD_LB_FLAG状态为Y
						 String updateCaseSumFlag = "update  cm_case_sum set  OD_LB_FLAG ='Y' where CASE_ID ='"+litback.getCaseId()+"'";
						 JdbcTemplateEx.getInstance().execute(updateCaseSumFlag);
						 String updateContractSumFlag = "update  cm_contract_sum set  OD_LB_FLAG ='Y' where contract_no ='"+litback.getId().getContractno()+"'";
						 JdbcTemplateEx.getInstance().execute(updateContractSumFlag);
						 CaseSumNew caseSumNew = (CaseSumNew) HibernateTemplateEx.getInstance().get(CaseSumNew.class, litback.getCaseId());
						 LitigaFlagRecordHandler.getInstance().batchLitigaRecord(caseSumNew, "SYSTEM");
					}
					addMessage("CMS诉讼标识回传任务跑批成功完成...");
					logger.info("CMS诉讼标识回传任务跑批成功完成...");
					return null;
				}
			});
		} catch (Exception e) {
			addMessage("CMS诉讼标识回传跑批失败...");
			logger.info("CMS诉讼标识回传跑批失败:"+e.getMessage(),e);
			throw e;
		}
	}
	
	
	
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#rollBack(org.quartz.JobExecutionContext)
	 */
	public void rollBack(JobExecutionContext context) throws Exception {

	}

}

