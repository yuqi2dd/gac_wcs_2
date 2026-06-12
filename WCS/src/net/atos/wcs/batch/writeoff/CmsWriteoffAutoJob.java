package net.atos.wcs.batch.writeoff;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.accountEvent.web.AccEventCodeService;
import net.atos.wcs.accountEvent.web.AccEventConstants;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.accountEventCode.AccountEventCode;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.gl.GlHead;
import net.atos.wcs.entity.gl.GlView;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.entity.writeoffAmt.WriteoffAmt;
import net.atos.wcs.gl.service.GlService;
import net.atos.wcs.task.TaskConstant;
import net.atos.wcs.task.runtime.TaskEngineFactory;
import net.atos.wcs.writeoff.bean.GlSendBean;
import net.atos.wcs.writeoff.service.BatchWrireoffHandler;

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
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

/**
 *	CMS核销批处理
 */
public class CmsWriteoffAutoJob extends JobTask implements GacBatchConstants{

	static Logger logger = Logger.getLogger(CmsWriteoffAutoJob.class);
	
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void cmsWriteoffAuto(ApplicationContext ctx) throws Exception{
		this.setSeq(2287);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_CMS_WRITEOFF);
		this.setTaskName(GacBatchConstants.JOB_CMS_WRITEOFF);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_CMS_WRITEOFF,
				SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_CMS_WRITEOFF,
				SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#run(org.quartz.JobExecutionContext)
	 */
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("开始CMS核销任务跑批...");
		logger.info("开始CMS核销任务跑批...");

		Date bizDate, preBizDate;
		if(CommonUtils.isWebApp()){
			bizDate = getBizDate();
			preBizDate = getPreBizDate();
		}
		else{
		   bizDate = getBizDate("0001");
		   preBizDate = getPreBizDate("0001");
		}
		
		//获取会计事件配置map
		AccEventCodeService eveCodeService = new AccEventCodeService();
		Map codeMap = eveCodeService.getAccEventCodeDb();
				
		SimpleDateFormat dfNormal = new SimpleDateFormat("yyyyMMddHHmmss");
		
		String beforeDate = DateUtils.format(preBizDate, "yyyyMMdd");
		
		String middelSql = "SELECT CONTRACTNO,REQUESTSTATUS,REQUESTCMSREMARK,PACKAGECHARGE,PACKAGEINTEREST,PACKAGEPRINCIPAL,REQUESTPOCESSDATE,REQUESTPOCESSTIME from MIDDLEWRITEOFF@"+DBLINK_NAME_INTERFACE+" where REQUESTPOCESSDATE='"+ beforeDate +"'";
		SQL sql = SQL.begin().sql(middelSql).end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		if(list!=null && list.size()>0){
			logger.info("查询核销案件成功...");
			for (int i = 0; i < list.size(); i++) {
				Map map = (Map) list.get(i);
				String CONTRACTNO = map.get("CONTRACTNO")+"";
				String REQUESTPOCESSDATE = map.get("REQUESTPOCESSDATE")+"";
				String REQUESTPOCESSTIME = map.get("REQUESTPOCESSTIME")+"";
				Object REQUESTSTATUS = map.get("REQUESTSTATUS");
				String writeoffHql = "from Writeoffs wo where wo.contractno='"+ CONTRACTNO +"' and wo.writeOffFlag='B'";
				List<Writeoffs> woList = HibernateTemplateEx.getInstance().find(writeoffHql);
				if(woList!=null && woList.size()>0){
					Writeoffs wo = woList.get(0);
					String ruTaskHql = "from RuTask rt where rt.caseId='"+ wo.getCaseId() +"' and rt.taskCategoryId='"+ TaskConstant.PRE_WRITEOFF_CATEGORY +"'";
					List<RuTask> ruList = HibernateTemplateEx.getInstance().find(ruTaskHql);
					RuTask rt = null;
					if(ruList!=null && ruList.size()>0){
						rt = ruList.get(0);
					}
					if(REQUESTSTATUS!=null && !"".equals(REQUESTSTATUS)){
						if(REQUESTPOCESSDATE!=null && !"".equals(REQUESTPOCESSDATE) && REQUESTPOCESSTIME!=null && !"".equals(REQUESTPOCESSTIME)){
							wo.setCmswriteoffdate(dfNormal.parse(REQUESTPOCESSDATE+REQUESTPOCESSTIME));
						}
						CaseSumNew csn = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, wo.getCaseId());
						ContractSum ccn = ContractSumHander.getInstance().getContractSumByNo(wo.getContractno());
						
						WriteoffAmt wa = BatchWrireoffHandler.getInstance().getWriteoffAmtByContractNo(wo.getCaseId(), wo.getContractno());
								//(WriteoffAmt)HibernateTemplateEx.getInstance().get(WriteoffAmt.class, wo.getCaseId());
						GlService gs = new GlService();
						GlView gv =  gs.getGlView(wo.getContractId());
						if(gv!=null && csn!=null){
							GlHead gh = gs.getGlHead(bizDate);
							GlSendBean glBean = new GlSendBean();
							glBean.setContractId(wo.getContractId());
//							glBean.setMainEventType("88901");
							glBean.setTransactionSequence(wo.getWriteoffId());
							updWriteOff(map,gs,wo,csn,ccn,wa,gh,glBean,gv,rt,codeMap);
							
							
						}
					}
				}
			}
			
		}
		this.addMessage("CMS核销任务跑批完成...处理记录数："+list.size());
		logger.info("CMS核销任务跑批失败...处理记录数："+list.size());
	}
	
	public void updWriteOff(final Map map,final GlService gs,final Writeoffs wo,final CaseSumNew csn,final ContractSum ccn,final WriteoffAmt wa,
			final GlHead gh,final GlSendBean glBean,final GlView gv,final RuTask rt,final Map codeMap) throws Exception{
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				Object REQUESTCMSREMARK = map.get("REQUESTCMSREMARK");
				Object PACKAGECHARGE = map.get("PACKAGECHARGE");
				Object PACKAGEINTEREST = map.get("PACKAGEINTEREST");
				Object PACKAGEPRINCIPAL = map.get("PACKAGEPRINCIPAL");
				Object REQUESTSTATUS = map.get("REQUESTSTATUS");
				String REQUESTPOCESSDATE = (String) map.get("REQUESTPOCESSDATE");
				int requestStatus = Integer.parseInt(REQUESTSTATUS.toString());
				if(requestStatus==1){
					if(PACKAGEPRINCIPAL!=null && !"".equals(PACKAGEPRINCIPAL)){
						Double money = Double.parseDouble(PACKAGEPRINCIPAL.toString());
						AccountEventCode eveCode = (AccountEventCode)codeMap.get(AccEventConstants.CMS_PACKAGEPRINCIPAL);
						glBean.setMainEventType(eveCode.getMainEventType());
						glBean.setSubEventType(eveCode.getSubEventType());
						glBean.setAmountCode(eveCode.getAmountCode());
						glBean.setAccountAmount(money);
						wo.setCmsPackagePrincipal(money);
						wo.setPackagePrincipal(money);
						gs.glInterface(gh,glBean,gv);
					}
					if(PACKAGEINTEREST!=null && !"".equals(PACKAGEINTEREST)){
						Double money = Double.parseDouble(PACKAGEINTEREST.toString());
						AccountEventCode eveCode = (AccountEventCode)codeMap.get(AccEventConstants.CMS_PACKAGEINTEREST);
						glBean.setMainEventType(eveCode.getMainEventType());
						glBean.setSubEventType(eveCode.getSubEventType());
						glBean.setAmountCode(eveCode.getAmountCode());
						glBean.setAccountAmount(money);
						wo.setCmsPackageInterest(money);
						wo.setPackageInterest(money);
						//逾期罚息明细
						BigDecimal OdPenaltyAmt=new BigDecimal(0);
						//cms新增的逾期罚息
						BigDecimal NewOdPenaltyAmt=new BigDecimal(0);
						OdPenaltyAmt=new java.math.BigDecimal(money.toString()).subtract(new BigDecimal(wo.getApplyInterest().toString()));
						NewOdPenaltyAmt=OdPenaltyAmt.subtract(wo.getApplyPenalty()==null?new BigDecimal(0):new BigDecimal(wo.getApplyPenalty().toString()));
						wa.setOdPenaltyAmt(OdPenaltyAmt);
						Date bizDate=getBizDate("0001");
						//添加逾期罚息明细记录
						SQL sql=SQL.begin().sql("select case when c.overdue_dd>0 then nvl(f.actual_rte,0)*1.5 else nvl(f.actual_rte,0) end as actual_rte" +
								" from financial_agreement f,cm_contract_sum c where c.contract_id=f.contract_id and c.contract_id=?",ccn.getContractId()).end();
						Map map = JdbcTemplateEx.getInstance().findFirst(sql);
						BigDecimal actualRte=(BigDecimal) (map==null?new BigDecimal(0):map.get("actual_rte"));//利率
						Integer  rentalId=ccn.getCurrRentalId()==null?0:ccn.getCurrRentalId();
						String insertSql="insert into rental_overdue_wcs " +
								"(contract_id,agreement_seq,rental_id,rental_overdue_seq,overdue_dd,OVERDUE_RTE,net_overdue_amt,from_overdue_dte,to_overdue_dte,source_code,etl_date) " +
								"values("+ccn.getContractId()+",1,"+rentalId+",1,"+ccn.getOverdueDD()+","+actualRte+","+NewOdPenaltyAmt+
								",to_date('"+DateUtils.format(wo.getApplyDate(), "yyyy-MM-dd")+"','YYYY-MM-DD'),to_date('"+REQUESTPOCESSDATE+"','YYYY-MM-DD'),'WCS',to_date('"+DateUtils.format(bizDate,"yyyy-MM-dd")+"','YYYY-MM-DD'))";
						JdbcTemplateEx.getInstance().execute(insertSql);
						gs.glInterface(gh,glBean,gv);
					}
					if(PACKAGECHARGE!=null && !"".equals(PACKAGECHARGE)){
						Double money = Double.parseDouble(PACKAGECHARGE.toString());
						AccountEventCode eveCode = (AccountEventCode)codeMap.get(AccEventConstants.CMS_PACKAGECHARGE);
						glBean.setMainEventType(eveCode.getMainEventType());
						glBean.setSubEventType(eveCode.getSubEventType());
						glBean.setAmountCode(eveCode.getAmountCode());
						glBean.setAccountAmount(money);
						wo.setCmsPackageCharge(money);
						wo.setPackageCharge(money);
						gs.glInterface(gh,glBean,gv);
					}
					if(REQUESTCMSREMARK!=null && !"".equals(REQUESTCMSREMARK)){
						wo.setCmsremark(REQUESTCMSREMARK+"");
					}
					csn.setWriteOffFlag("Y");
					csn.setNcaWriteoffFlag(wo.getNcaWriteoffFlag());
					ccn.setWriteOffFlag("Y");
					ccn.setNcaWriteoffFlag(wo.getNcaWriteoffFlag());
					wo.setWriteOffFlag("Y");
					wo.setWcsCharge(0D);
					wo.setWcsInterest(0D);
					if(!csn.getSmeFlag().equals("Y")&&rt!=null && rt.getClosedTime()==null){
						TaskEngineFactory.closeTask(rt, "system");
					}
					HibernateTemplateEx.getInstance().update(csn);
					HibernateTemplateEx.getInstance().update(ccn);
					HibernateTemplateEx.getInstance().update(wo);
					HibernateTemplateEx.getInstance().update(wa);
				}else if(requestStatus==2){
					wo.setWriteOffFlag("E");
					wo.setCmswriteoffdate(null);
					if(wo.getCmsremark()!=null && !"".equals(wo.getCmsremark())){
						wo.setCmsremark(wo.getCmsremark()+" "+REQUESTCMSREMARK);
					}else{
						if(REQUESTCMSREMARK!=null && !"".equals(REQUESTCMSREMARK)){
							wo.setCmsremark(REQUESTCMSREMARK+"");
						}
					}
					ccn.setWriteOffFlag("E");
					HibernateTemplateEx.getInstance().update(ccn);
					HibernateTemplateEx.getInstance().update(wo);
				}
				return null;
			}
		});
	}
	
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#rollBack(org.quartz.JobExecutionContext)
	 */
	public void rollBack(JobExecutionContext context) throws Exception {

	}

}

