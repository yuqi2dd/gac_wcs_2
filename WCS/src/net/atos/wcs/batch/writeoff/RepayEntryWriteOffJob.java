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
import net.atos.wcs.entity.repayentrywriteoff.RepayEntryDetail;
import net.atos.wcs.entity.repayentrywriteoff.RepayEntryWriteOff;
import net.atos.wcs.entity.writeoff.Writeoffs;
import net.atos.wcs.entity.batchImportEntry.BatchImportEntry;
import net.atos.wcs.gl.service.GlService;
import net.atos.wcs.writeoff.bean.GlSendBean;
import net.atos.wcs.writeoff.service.WriteoffDetailHandelr;
import net.atos.wcs.writeoff.service.WriteoffsHisHandler;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.db.SQL;
import workbench.entities.generated.SystemParam;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

/**
 * 核销还款入账JOB
 */
public class RepayEntryWriteOffJob extends JobTask implements GacBatchConstants{

	static Logger logger = Logger.getLogger(JobTask.class);

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void repayEntryWriteOffJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2208);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_END);
		this.setTaskKey(GacBatchConstants.JOB_REPAY_ENTRY_WRITEOFF);
		this.setTaskName(GacBatchConstants.JOB_REPAY_ENTRY_WRITEOFF);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_REPAY_ENTRY_WRITEOFF,
				SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_REPAY_ENTRY_WRITEOFF,
				SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#run(org.quartz.JobExecutionContext)
	 */
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("开始核销还款入账跑批...");
		logger.info("开始核销还款入账跑批...");
		
		//获取会计事件配置map
		AccEventCodeService eveCodeService = new AccEventCodeService();
		Map codeMap = eveCodeService.getAccEventCodeDb();
				
		Date bizDate;
		if(CommonUtils.isWebApp()){
			bizDate = getBizDate();
		}
		else{
			bizDate = getBizDate("0001");
		}
		
		String paramHql = "from SystemParam sp WHERE sp.id.paramName in('packagePrincipal','packageInterest','wcsInterest','packageCharge','wcsCharge') AND sp.isvalid = 'Y' ORDER BY sp.paramValue";
		List<SystemParam> spList = HibernateTemplateEx.getInstance().find(paramHql);
		if(spList!=null && spList.size()>0){
			String reHql = "from RepayEntryWriteOff ro where ro.entryFlag='P'";
			List<RepayEntryWriteOff> rwList = HibernateTemplateEx.getInstance().find(reHql);
			if(rwList!=null && rwList.size()>0){
				for (int i = 0; i < rwList.size(); i++) {
					RepayEntryWriteOff rwo = rwList.get(i);
					String hql = "from Writeoffs wo where wo.contractno = '"+ rwo.getContractNo() +"' and wo.writeOffFlag='Y'";
					List<Writeoffs> woList = HibernateTemplateEx.getInstance().find(hql);
					if(woList!=null && woList.size()>0){
						Writeoffs wo = woList.get(0);
						GlService gs = new GlService();
						GlView gv =  gs.getGlView(wo.getContractId());
						if(gv!=null){
							GlHead gh = gs.getGlHead(bizDate);
							GlSendBean glBean = new GlSendBean();
							glBean.setContractId(wo.getContractId());
//							glBean.setMainEventType("88902");
							glBean.setPaymentMode(rwo.getRepaymenttype());
							glBean.setBankAccountNumber(rwo.getRepaymentaccount());
							glBean.setTransactionSequence(rwo.getEntryId());

							actAccounted(spList,wo,rwo,glBean,gv,gh,codeMap);
						}
					}
				}
			}
		}
		this.addMessage("核销还款入账跑批完成...");
		logger.info("核销还款入账跑批完成...");
	}
	
	//冲账方法（还款入账）
	public void actAccounted(final List<SystemParam> spList,final Writeoffs wo,final RepayEntryWriteOff rwo,final GlSendBean glBean,final GlView gv,final GlHead gh,final Map codeMap){
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				//记录入账前的值-Start
				String contractno = wo.getContractno();
				double packagePrincipal = wo.getPackagePrincipal();
				double packageInterest = wo.getPackageInterest();
				double packageCharge = wo.getPackageCharge();
				double wcsInterest = wo.getWcsInterest();
				double wcsCharge = wo.getWcsCharge();
				Long contractId = wo.getContractId();
				//记录入账前的值-End
				WriteoffsHisHandler.getInstance().saveRepayWriteoffsHis(rwo.getCaseId(), "SystemPatch",rwo.getEntryId(),contractno,packagePrincipal,packageInterest,packageCharge,wcsInterest,wcsCharge,contractId);//保存入账前信息到核销记录历史表中
				
				Double remain = rwo.getRepaymentAmt();
				Double money = 0D;			//冲减金额
				GlService gs = new GlService();
				
				for (int j = 0; j < spList.size(); j++) {
					SystemParam sp = spList.get(j);
					if(remain>0){
						//冲打包本金
						if("packagePrincipal".equals(sp.getId().getParamName())){
							if(remain>=wo.getPackagePrincipal()){
								money = wo.getPackagePrincipal();
								wo.setPackagePrincipal(0D);
							}else{
								money = remain;
								wo.setPackagePrincipal(wo.getPackagePrincipal()-remain);
							}
							
							AccountEventCode eveCode = (AccountEventCode)codeMap.get(AccEventConstants.PACKAGEPRINCIPAL);
							glBean.setMainEventType(eveCode.getMainEventType());
							glBean.setSubEventType(eveCode.getSubEventType());
							glBean.setAmountCode(eveCode.getAmountCode());
							glBean.setAccountAmount(money);
							gs.glInterface(gh,glBean,gv);
							remain = remain - money;
						}
						//冲打包利息
						else if("packageInterest".equals(sp.getId().getParamName())){
							Double remainNew= remain;//记录剩余的金额
							if(remain>=wo.getPackageInterest()){
								money = wo.getPackageInterest();
								wo.setPackageInterest(0D);
							}else{
								money = remain;
								wo.setPackageInterest(wo.getPackageInterest()-remain);
							}
							AccountEventCode eveCode = (AccountEventCode)codeMap.get(AccEventConstants.PACKAGEINTEREST);
							glBean.setMainEventType(eveCode.getMainEventType());
							glBean.setSubEventType(eveCode.getSubEventType());
							glBean.setAmountCode(eveCode.getAmountCode());
							glBean.setAccountAmount(money);
							gs.glInterface(gh,glBean,gv);
							remain = remain - money;
							
							//冲打包利息的，同时冲减关于打包利息的明细
							WriteoffDetailHandelr.saveinterestDetail(remainNew,wo);
						}
						//冲WCS利息
						else if("wcsInterest".equals(sp.getId().getParamName())){
							if(wo.getWcsInterest()!=null && !"".equals(wo.getWcsInterest())){
								if(remain>=wo.getWcsInterest()){
									money = wo.getWcsInterest();
									wo.setWcsInterest(0D);
								}else{
									money = remain;
									wo.setWcsInterest(wo.getWcsInterest()-remain);
								}
								AccountEventCode eveCode = (AccountEventCode)codeMap.get(AccEventConstants.WCSINTEREST);
								glBean.setMainEventType(eveCode.getMainEventType());
								glBean.setSubEventType(eveCode.getSubEventType());
								glBean.setAmountCode(eveCode.getAmountCode());
								glBean.setAccountAmount(money);
								gs.glInterface(gh,glBean,gv);
								remain = remain - money;
							}
						}
						//冲打包费用
						else if("packageCharge".equals(sp.getId().getParamName())){
							if(wo.getPackageCharge()!=null && !"".equals(wo.getPackageCharge())){
								Double remainNew= remain;//记录剩余的金额
								if(remain>=wo.getPackageCharge()){
									money = wo.getPackageCharge();
									wo.setPackageCharge(0D);
								}else{
									money = remain;
									wo.setPackageCharge(wo.getPackageCharge()-remain);
								}
								AccountEventCode eveCode = (AccountEventCode)codeMap.get(AccEventConstants.PACKAGECHARGE);
								glBean.setMainEventType(eveCode.getMainEventType());
								glBean.setSubEventType(eveCode.getSubEventType());
								glBean.setAmountCode(eveCode.getAmountCode());
								glBean.setAccountAmount(money);
								gs.glInterface(gh,glBean,gv);
								remain = remain - money;
								//冲打包费用的，同时冲减关于打包的明细
								WriteoffDetailHandelr.saveFeeDetail(remainNew,wo);
								
								
							}
						}
						//冲WCS费用
						else if("wcsCharge".equals(sp.getId().getParamName())){
							if(wo.getWcsCharge()!=null && !"".equals(wo.getWcsCharge())){
								if(remain>=wo.getWcsCharge()){
									money = wo.getWcsCharge();
									wo.setWcsCharge(0D);
								}else{
									money = remain;
									wo.setWcsCharge(wo.getWcsCharge()-remain);
								}
								AccountEventCode eveCode = (AccountEventCode)codeMap.get(AccEventConstants.WCSCHARGE);
								glBean.setMainEventType(eveCode.getMainEventType());
								glBean.setSubEventType(eveCode.getSubEventType());
								glBean.setAmountCode(eveCode.getAmountCode());
								glBean.setAccountAmount(money);
								gs.glInterface(gh,glBean,gv);
								remain = remain - money;
							}
						}
						
						//保存入账明细记录-Start
						RepayEntryDetail repayEntryDetail = new RepayEntryDetail();
						repayEntryDetail.setCaseId(wo.getCaseId());
						repayEntryDetail.setEntryId(rwo.getEntryId());
						repayEntryDetail.setMemo("SystemJob");
						repayEntryDetail.setRepaymentAmt(money);
						repayEntryDetail.setRepaymentType(sp.getParamValue());
						repayEntryDetail.setCreateTime(DateUtils.getBusinessDate("0001"));
						HibernateTemplateEx.getInstance().saveOrUpdate(repayEntryDetail);
						//保存入账明细记录-End
					}
				}
				if(remain>0){
					//全部冲账完成还有其它剩余
					AccountEventCode eveCode = (AccountEventCode)codeMap.get(AccEventConstants.OTHER);
					glBean.setMainEventType(eveCode.getMainEventType());
					glBean.setSubEventType(eveCode.getSubEventType());
					glBean.setAmountCode(eveCode.getAmountCode());
					glBean.setAccountAmount(remain);
					gs.glInterface(gh,glBean,gv);
				}
				rwo.setEntryFlag("Y");

				// 更新批量入账表的入账结果状态
				updateBatchImportEntryResult(rwo.getRemark(), session);

				HibernateTemplateEx.getInstance().update(rwo);
				HibernateTemplateEx.getInstance().update(wo);
				return null;
			}
		});
	}


	/**
	 * 更新批量入账表的入账结果状态
	 * 注意：此方法不应该是单独一个事务，而应该是和冲账方法（还款入账）整个的一个事务
	 * 因此移除了runInTransaction包装，让调用方控制事务边界
	 *
	 * @param remark 还款登记ID
	 * @param session Hibernate会话（由调用方传入，确保在同一事务中）
	 */
	private void updateBatchImportEntryResult(final String remark, Session session) {
		try {
			String updateSQL =  "UPDATE BatchImportEntry SET entryResult = :entryResult, remark = :remark, updateTime = :updateTime " +
					"WHERE remittanceTimeSeqNo = :remittanceTimeSeqNo AND submitResult = :submitResult";
			int num = session.createQuery(updateSQL)
					.setParameter("entryResult", "Y")
					.setParameter("remark", "payment success")
					.setParameter("updateTime", DateUtils.getSysTimestamp())
					.setParameter("remittanceTimeSeqNo", remark)
					.setParameter("submitResult", 'Y')
					.executeUpdate();
			logger.info("更新入账结果汇款时间+流水号: " +remark+",条数："+num);
		} catch (Exception e) {
			logger.error("更新批量入账表入账结果失败："+remark + e.getMessage(), e);
			throw new RuntimeException("更新批量入账表入账结果失败"+remark, e);
		}
	}

	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#rollBack(org.quartz.JobExecutionContext)
	 */
	public void rollBack(JobExecutionContext context) throws Exception {

	}
}

