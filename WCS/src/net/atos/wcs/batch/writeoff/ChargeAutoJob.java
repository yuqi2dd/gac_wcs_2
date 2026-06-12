package net.atos.wcs.batch.writeoff;

import java.util.Date;
import java.util.List;
import java.util.Map;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.accountEvent.web.AccEventCodeService;
import net.atos.wcs.accountEvent.web.AccEventConstants;
import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.accountEventCode.AccountEventCode;
import net.atos.wcs.entity.gl.GlHead;
import net.atos.wcs.entity.gl.GlView;
import net.atos.wcs.entity.litiga.LitigaFee;
import net.atos.wcs.entity.repossessionentry.RepossEntry;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.gl.service.GlService;
import net.atos.wcs.writeoff.bean.GlSendBean;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

/**
 * GL费用事件批处理
 *
 */
public class ChargeAutoJob extends JobTask implements GacBatchConstants{

	static Logger logger = Logger.getLogger(JobTask.class);
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#run(org.quartz.JobExecutionContext)
	 */
	
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void chargeAutoJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2207);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_CHARGE_AUTO);
		this.setTaskName(GacBatchConstants.JOB_CHARGE_AUTO);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_CHARGE_AUTO,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_CHARGE_AUTO,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("WCS费用GL事件跑批...");
		logger.info("WCS费用GL事件跑批...");
			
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
		
		String beforeDate = DateUtils.format(preBizDate, "yyyy-MM-dd");
		saveLitigationFee(beforeDate,bizDate,codeMap);
		saveRepossession(beforeDate,bizDate,codeMap);
		this.addMessage("WCS费用GL事件跑批完成...");
		logger.info("WCS费用GL事件跑批完成...");
	}
	
	//诉讼的费用GL事件
	public void saveLitigationFee(String beforeDate,Date currentDateTime,Map codeMap){
				
		String feeSql = "from LitigaFee s,Writeoffs a where TO_CHAR(s.enterTime,'yyyy-MM-dd')>=TO_CHAR(a.cmswriteoffdate,'yyyy-MM-dd') and  (s.accountFlag!='Y' or s.accountFlag is null) and a.writeOffFlag='Y' and s.caseSumNew.caseId=a.caseId ";
		List feeList = HibernateTemplateEx.getInstance().find(feeSql);
		if(feeList!=null && feeList.size()>0){
			for (int i = 0; i < feeList.size(); i++) {
				Object[] o = (Object[]) feeList.get(i);
				LitigaFee lawFee = (LitigaFee) o[0];
				String hql = "from Writeoffs wo where wo.caseId = '"+ lawFee.getCaseSumNew().getCaseId() +"' and wo.writeOffFlag='Y'";
				List<Writeoffs> woList = HibernateTemplateEx.getInstance().find(hql);
				if(woList!=null && woList.size()>0){
					Writeoffs wo = woList.get(0);
					GlService gs = new GlService();
					GlView gv =  gs.getGlView(wo.getContractId());
					if(gv!=null){
						GlHead gh = gs.getGlHead(currentDateTime);
						GlSendBean glBean = new GlSendBean();
						glBean.setContractId(wo.getContractId());
						glBean.setTransactionSequence(lawFee.getFeeId());
						double money = 0;
						lawFee.setAccountFlag("Y");
						if(!"".equals(lawFee.getFeeAmount())&&lawFee.getFeeAmount()!=null){
							money = lawFee.getFeeAmount().doubleValue();
							AccountEventCode eveCode = (AccountEventCode)codeMap.get(AccEventConstants.WRITEOFF_INFEE_OTHER);
							glBean.setMainEventType(eveCode.getMainEventType());
							glBean.setSubEventType(eveCode.getSubEventType());
							glBean.setAmountCode(eveCode.getAmountCode());
							glBean.setAccountAmount(money);
							wo.setWcsCharge((wo.getWcsCharge()==null?0:wo.getWcsCharge())+money);
							saveFeeByGL(lawFee,gh,glBean,gv,wo);
						}
						if(lawFee.getRefundAmount()!=null&&!"".equals(lawFee.getRefundAmount())){
							money = lawFee.getRefundAmount().doubleValue();
							AccountEventCode eveCode = (AccountEventCode)codeMap.get(AccEventConstants.WAIVEFEE_WCS_FEE);
							glBean.setMainEventType(eveCode.getMainEventType());
							glBean.setSubEventType(eveCode.getSubEventType());
							glBean.setAmountCode(eveCode.getAmountCode());
							if(wo.getWcsCharge()!=null&&wo.getWcsCharge()-money>0){
								wo.setWcsCharge(wo.getWcsCharge()-money);
								glBean.setAccountAmount(money);
							}else{
								glBean.setAccountAmount(wo.getWcsCharge()==null?0:wo.getWcsCharge());
								wo.setWcsCharge(0D);
							}
							saveFeeByGL(lawFee,gh,glBean,gv,wo);
						}
					}
				}
			}
		}
	}
	
	//收车费用GL事件
	public void saveRepossession(String beforeDate,Date currentDateTime,Map codeMap){
		String repossSql = "from RepossEntry where parkingFee is not null and parkingFee>0 and TO_CHAR(entryDate,'yyyy-MM-dd')= '" + beforeDate + "')";
		List<RepossEntry> repossList = HibernateTemplateEx.getInstance().find(repossSql);
		if(repossList!=null && repossList.size()>0){
			for (int j = 0; j < repossList.size(); j++) {
				RepossEntry re= repossList.get(j);
				String hql = "from Writeoffs wo where wo.contractno = '"+ re.getContractNo() +"' and wo.writeOffFlag='Y' and wo.parkingFee is not null and wo.parkingFee>0";
				List<Writeoffs> woList = HibernateTemplateEx.getInstance().find(hql);
				if(woList!=null && woList.size()>0){
					Writeoffs wo = woList.get(0);
					GlService gs = new GlService();
					GlView gv =  gs.getGlView(wo.getContractId());
					if(gv!=null){
						GlHead gh = gs.getGlHead(currentDateTime);
						GlSendBean glBean = new GlSendBean();
						glBean.setContractId(wo.getContractId());
						
						AccountEventCode eveCode = (AccountEventCode)codeMap.get(AccEventConstants.WRITEOFF_INFEE_OTHER);
						glBean.setMainEventType(eveCode.getMainEventType());
						glBean.setSubEventType(eveCode.getSubEventType());
						glBean.setAmountCode(eveCode.getAmountCode());
						glBean.setAccountAmount(re.getParkingFee());				
						if(wo.getWcsCharge()==null || "".equals(wo.getWcsCharge())){
							wo.setWcsCharge(re.getParkingFee());
						}else{
							wo.setWcsCharge(wo.getWcsCharge()+re.getParkingFee());
						}
						saveFeeByGL(null,gh,glBean,gv,wo);
					}
				}
			}
		}
	}
	
	public void saveFeeByGL(final LitigaFee lawFee,final GlHead gh,final GlSendBean glBean,final GlView gv,final Writeoffs wo){
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				Transaction t =null;
				try{
					t=session.beginTransaction();
					if(lawFee!=null){
						HibernateTemplateEx.getInstance().update(lawFee);
					}
					HibernateTemplateEx.getInstance().update(wo);
					GlService gs = new GlService();
					gs.glInterface(gh, glBean, gv);
					session.flush();
					t.commit();
				}catch(Exception e){
					logger.error("执行异常："+e.getMessage(), e);
					t.rollback();
					throw new HibernateException(e);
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

