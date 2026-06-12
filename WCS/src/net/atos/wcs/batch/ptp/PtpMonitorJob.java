package net.atos.wcs.batch.ptp;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;
import net.atos.wcs.collectioncode.handler.CollectionHandler;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CustCollection;
import net.atos.wcs.entity.collectioncode.PtpCollection;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import com.atos.batch.BatchRunListener;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.CutOver;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

/**
 * 承诺还款处理
 *
 */
public class PtpMonitorJob extends JobTask implements GacBatchConstants {

	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	
	public void ptpMonitor(ApplicationContext ctx) throws Exception{
		this.setSeq(2086);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_PTP_MONITOR);
		this.setTaskName(GacBatchConstants.JOB_PTP_MONITOR);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_PTP_MONITOR,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_PTP_MONITOR,
				  SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		//Date bizDate = this.getBizDate();此日期带时间
		CutOver wcsCutOver = GacBatchHandler.getWcsCutOver();
		Date bizDate = wcsCutOver.getCurrDate();//此日期不带时间
		/*DateFormat dd=new SimpleDateFormat("yyyy-MM-dd");
		Date bizDate=null;
		bizDate = dd.parse("2014-08-15");//仅用于调试
*/		// 汇总PTP状态到案件上 ，改到直接设置到casesum 上去
		//summaryPTPStatus(bizDate);
		
		
		if(GacBatchHandler.isHoliday()){
	 			this.addMessage("今日为节假日，不执行该批次任务！");
		}	
		else{
			this.addMessage("开始承诺还款处理！");
		//2014-08-21 修改了sql、sqlcase、sqlPay三条SQL语句，在每条语句中添加了pc.collectionResult= cc.collectionResult条件
		SQL sql = SQL.begin().sql("select cc,pc from CustCollection cc, PtpCollection pc where cc.collectionId=pc.collectionId and pc.collectionResult= cc.collectionResult")
			.sql(" and cc.ptpFlag=?","Y")
			.sql(" and pc.collectionResult=?",CollectionHandler.PTP_STATUS_PENDING)
			.sql(" and pc.commitDate<?",bizDate)
			.end();
		
		List<?> ptpList = HibernateTemplateEx.getInstance().findByHQL(sql);
		
		SQL sqlCase = SQL.begin().sql("select cs from CaseSumNew cs, CustCollection cc, PtpCollection pc where cs.caseId=cc.caseId and cc.collectionId=pc.collectionId ")
			.sql(" and cc.ptpFlag=?","Y")
			.sql(" and pc.collectionResult=?",CollectionHandler.PTP_STATUS_PENDING)
			.sql(" and pc.commitDate<?",bizDate)
			.end();
	
		List<?> caseSumList = HibernateTemplateEx.getInstance().findByHQL(sqlCase);
		
		Map<String, CaseSumNew> casesMap = new HashMap<String, CaseSumNew>();
		for(Iterator<?> it=caseSumList.iterator();it.hasNext();){
			CaseSumNew caseSum = (CaseSumNew)it.next();
			casesMap.put(caseSum.getCaseId(), caseSum);
		}
		caseSumList.clear();
		//还款信息 
		//2014-08-22 修改了sqlpay @yuqi
		SQL sqlPay = SQL.begin().sql("SELECT  cc.case_id CASEID,sum(receipt_amt) PAYAMOUNT FROM receivable_paid rp, ")
				.sql("CONTRACT_RECEIVABLE_PAID crp,cm_contract_sum ccs, bd_cust_collection cc, bd_ptp_collection pc WHERE rp.RECEIPT_ID = crp.RECEIPT_ID")
				.sql(" AND crp.contract_id = ccs.contract_id and ccs.case_id = cc.case_id AND cc.collection_id = pc.collection_id")
				.sql(" AND rp.receipt_dte BETWEEN to_date(cc.create_datetime) AND to_date(cc.commit_date) AND rp.RECEIPT_STS <> 'U'")
				.sql(" AND cc.ptp_Flag = 'Y' AND pc.collection_Result = cc.collection_Result  ")
				.sql(" AND pc.collection_result = ?",CollectionHandler.PTP_STATUS_PENDING)
				.sql(" AND to_date(cc.commit_Date) < ?",bizDate)
				.sql(" group by cc.case_id")
				.end();
		
		List<?> paymentList = JdbcTemplateEx.getInstance().find(sqlPay);
		
		Map<String, BigDecimal> paymentMap = new HashMap<String, BigDecimal>();
		for(Iterator<?> it=paymentList.iterator();it.hasNext();){
			Map o = (Map)it.next();
			paymentMap.put((String)o.get("CASEID"), (BigDecimal)o.get("PAYAMOUNT"));
		}
		paymentList.clear();
		
		this.checkPTP(ptpList, paymentMap,casesMap);
		
		HibernateTemplateEx.getInstance().clear();
		ptpList.clear();
		paymentMap.clear();
		casesMap.clear();
		this.addMessage("承诺还款处理结束！");
		}
	}
	
	private void summaryPTPStatus(Date bizDate){
		
		SQL sqlCase = SQL.begin().sql("select cs from CaseSumNew cs, CustCollection cc, PtpCollection pc where cs.caseId=cc.caseId and cc.collectionId=pc.collectionId pc.collectionResult= cc.collectionResult")
			.sql(" and cc.ptpFlag=?","Y")
			.sql(" and pc.collectionResult=?",CollectionHandler.PTP_STATUS_PENDING)
			.sql(" and pc.commitDate>?",bizDate)
			.end();
		
          
		final List<?> caseList = HibernateTemplateEx.getInstance().findByHQL(sqlCase);
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			@Override
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator<?> it=caseList.iterator();it.hasNext();){
					CaseSumNew caseSum = (CaseSumNew)it.next();
					caseSum.setPtpStatus("Y");
					HibernateTemplateEx.getInstance().update(caseSum);
				}
				return null;
			}
		});
		caseList.clear();
	}

	private void checkPTP(final List<?> ptpList, final Map<String, BigDecimal> paymentMap,final Map<String, CaseSumNew> casesMap){
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			
			public Object doInHibernate(Session session) throws HibernateException {
				for(Iterator<?> it=ptpList.iterator();it.hasNext();){
					Object[] objs = (Object[]) it.next();
					CustCollection custCollection = (CustCollection)objs[0];
					PtpCollection ptpCollection = (PtpCollection)objs[1];
					
					BigDecimal payAmount = paymentMap.get(custCollection.getCaseId());
					
					BigDecimal commitAmount = custCollection.getCommitAmount();
					if(payAmount!=null && payAmount.compareTo(commitAmount)>-1){
						custCollection.setCollectionResult(CollectionHandler.PTP_STATUS_SATISFY);
					}else{
						custCollection.setCollectionResult(CollectionHandler.PTP_STATUS_BROKEN);
					}
					custCollection.setCloseDatetime(DateUtils.getBusinessTimestamp("0001"));
					custCollection.setPaymentAmount(payAmount);
					
					ptpCollection.setCollectionResult(custCollection.getCollectionResult());
					ptpCollection.setPaymentAmount(custCollection.getPaymentAmount());
					
					//update CaseSumNew
					CaseSumNew caseSum = casesMap.get(custCollection.getCaseId());
					caseSum.setPtpResult(custCollection.getCollectionResult());
					caseSum.setPtpStatus(CollectionHandler.PTP_STATUS_N);
					
					HibernateTemplateEx.getInstance().update(custCollection);
					HibernateTemplateEx.getInstance().update(ptpCollection);
					HibernateTemplateEx.getInstance().update(caseSum);
				}
				return null;
			}
		});
	}
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}

}
