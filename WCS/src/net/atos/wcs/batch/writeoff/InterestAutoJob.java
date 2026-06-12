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
import net.atos.wcs.entity.writeoff.Interest;
import net.atos.wcs.gl.service.GlService;
import net.atos.wcs.writeoff.bean.GlSendBean;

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
import workbench.entities.constants.ParamConstants;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

/**
 * 利息计算批处理
 *
 */
public class InterestAutoJob extends JobTask implements GacBatchConstants{

	static Logger logger = Logger.getLogger(InterestAutoJob.class);
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void interestAutoJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2206);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_INTEREST_AUTO);
		this.setTaskName(GacBatchConstants.JOB_INTEREST_AUTO);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_INTEREST_AUTO,
				SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_INTEREST_AUTO,
				SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#run(org.quartz.JobExecutionContext)
	 */
	public void run(JobExecutionContext context) throws Exception {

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
		
		String rowHql = "SELECT DW.WRITEOFF_ID,dw.CASE_ID,dw.CONTRACT_ID,dw.CONTRACTNO,dw.PACKAGE_PRINCIPAL,dw.PACKAGE_INTEREST,dw.PACKAGE_CHARGE,decode(dw.WCS_INTEREST,NULL,0,DW.WCS_INTEREST) AS WCS_INTEREST,decode(dw.CMS_PACKAGE_INTEREST,NULL,0,DW.CMS_PACKAGE_INTEREST) AS CMS_PACKAGE_INTEREST,decode(dw.APPLY_INTEREST,NULL,0,DW.APPLY_INTEREST) AS APPLY_INTEREST,cs.overdue_DD,decode(fa.ACTUAL_RTE,NULL,0,fa.ACTUAL_RTE) AS interest_rte,decode(dw.LIMIT_INTEREST,NULL,0,DW.LIMIT_INTEREST) AS LIMIT_INTEREST from BD_WRITEOFFS dw LEFT JOIN FINANCIAL_AGREEMENT fa ON dw.CONTRACT_ID = fa.CONTRACT_ID LEFT JOIN CM_CASE_SUM cs ON dw.case_id = cs.case_id WHERE cs.DISPLAY_FLAG!='N' and dw.WRITE_OFF_FLAG='Y' AND dw.NCA_WRITEOFF_FLAG='N' AND DW.CASE_ID NOT IN (SELECT CASE_ID FROM BD_INTEREST WHERE to_char(WCS_DATE, 'yyyy-mm-dd') = '"+beforeDate+"')";
		
		SQL sql = SQL.begin().sql(rowHql).end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		if(list!=null && list.size()>0){
			logger.info("查询核销案件成功...");
			for (int i = 0; i < list.size(); i++) {
				Map map = (Map) list.get(i);
				String caseId = map.get("CASE_ID").toString();
				String writeoffId = map.get("WRITEOFF_ID").toString();
				Long contractId = Long.parseLong(map.get("CONTRACT_ID").toString());
				Long overdueDD = Long.parseLong(map.get("overdue_DD").toString());
				String contractNo = map.get("CONTRACTNO").toString();
				Double packagePrincipal = Double.parseDouble(map.get("PACKAGE_PRINCIPAL").toString());
				Double packageInterest =Double.parseDouble(map.get("PACKAGE_INTEREST").toString());//冲账后利息
				Double packageCharge = Double.parseDouble(map.get("PACKAGE_CHARGE").toString());
				Double interestRte = Double.parseDouble(map.get("interest_rte")+"");
				Double oldWcsInterest = Double.parseDouble(map.get("WCS_INTEREST")+"");
				Double cmsPackageInterest = Double.parseDouble(map.get("CMS_PACKAGE_INTEREST").toString());//CMS核销利息
				Double applyInterest = Double.parseDouble(map.get("APPLY_INTEREST").toString());//核销前利息
				Double limitInterest = Double.parseDouble(map.get("LIMIT_INTEREST")+"");//上限利息
				if(overdueDD>0){
					interestRte = interestRte*1.5;
				}
				
				//获取该单前一天的利息
				SQL lastInterestSql = SQL.begin().sql("SELECT WCS_INTEREST,WCS_BEFOREINTEREST FROM BD_INTEREST WHERE contract_id = ? order by WCS_DATE desc",contractId).end();
				Map m = JdbcTemplateEx.getInstance().findFirst(lastInterestSql);
				Double lastInterest = new Double(0);
				Double lastBeforeInterest = new Double(0);
				if(m != null && m.size() > 0){
				lastInterest = Double.parseDouble(m.get("WCS_INTEREST").toString());
				lastBeforeInterest = Double.parseDouble(m.get("WCS_BEFOREINTEREST").toString());
				}		
				
				/*
				 * 假设：1，核销后，打包利息为200；2，打包本金为1000；3，利率为：10%
				 * 计算WCS产生的利息
				 * 第一天：（1000+200）x 10% = 120
				 * 第二天：120 x 10%  + （1000+200）x 10% = 132
				 * 第三天：132 x10% + （1000+200）x 10%  = 133.2
				 * 。。。
				 * wcs产生利息为每一天累加
				 */
//					取消复利，并改为：WCS产生利息 = 前一天累积利息+（冲账后本金+（核销前利息-已偿还冲账利息））* 年利率 * 1.5 / 360。
//					若（核销前利息-已偿还冲账利息）<0，则取0。注：其中已偿还冲账利息=CMS核销利息-冲账后利息	2021-8-23	wusj
				Double newWcsInterest = new Double(0);
				Double payInterest = cmsPackageInterest - packageInterest;//已偿还冲账利息
				Double theRestIns = applyInterest - payInterest;//剩余利息
				newWcsInterest = oldWcsInterest + (packagePrincipal + (theRestIns>0?theRestIns:0))*interestRte/36000;
				/*if(oldWcsInterest.doubleValue()==0){
					newWcsInterest = (packagePrincipal + packageInterest)*interestRte/36000;
				} else {
				    newWcsInterest = oldWcsInterest + lastInterest*interestRte/36000 + (packagePrincipal + packageInterest)*interestRte/36000;
				}*/

				//更新用于监管的上限利息
				SQL limitRateSql = SQL.begin().sql("SELECT PARAM_VALUE FROM SM_SYSTEM_PARAM WHERE PARAM_NAME ='SETTLE_LIMIT_RATE' AND ISVALID ='Y'").end();
				Map rateMap = JdbcTemplateEx.getInstance().findFirst(limitRateSql);
				String limitRate = rateMap.get("PARAM_VALUE").toString();
				limitInterest = limitInterest + packagePrincipal*Double.parseDouble(limitRate)/360;

				Double wcsBeforeInterest = oldWcsInterest;
				
				Interest interest = new Interest();
				interest.setCaseId(caseId);
				interest.setContractId(contractId);
				interest.setPackageCharge(packageCharge);
				interest.setPackageInterest(packageInterest);
				interest.setPackagePrincipal(packagePrincipal);
				interest.setWcsInterest(newWcsInterest);
				interest.setWcsDate(preBizDate);
				interest.setWcsBeforeinterest(wcsBeforeInterest);
				String updSql = "UPDATE BD_WRITEOFFS SET WCS_INTEREST="+ newWcsInterest +",LIMIT_INTEREST="+ limitInterest +" WHERE contract_Id = '"+ contractId +"'";
				
				GlService gs = new GlService();
				GlView gv =  gs.getGlView(contractId);
				if(gv!=null){
					GlHead gh = gs.getGlHead(bizDate);
					GlSendBean glBean = new GlSendBean();
					glBean.setContractId(contractId);
					AccountEventCode eveCode = (AccountEventCode)codeMap.get(AccEventConstants.WRITEOFF_INTEREST);
					glBean.setMainEventType(eveCode.getMainEventType());
					glBean.setSubEventType(eveCode.getSubEventType());
					glBean.setAmountCode(eveCode.getAmountCode());
					glBean.setAccountAmount(newWcsInterest-oldWcsInterest);
					glBean.setTransactionSequence(writeoffId);
					
					saveInterest(interest,updSql,gh, glBean, gv);
				}
			}
		}
		this.addMessage("核销利息计算跑批完成...");
		logger.info("核销利息计算跑批完成...");
	}
	
	public void saveInterest(final Interest interest,final String updSql,final GlHead gh,final GlSendBean glBean,final GlView gv) throws Exception{
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				JdbcTemplateEx.getInstance().execute(updSql);
				HibernateTemplateEx.getInstance().save(interest);
				GlService gs = new GlService();
				gs.glInterface(gh, glBean, gv);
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

