package net.atos.wcs.batch.writeoff;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import com.atos.batch.BatchRunListener;

import net.atos.wcs.CommonUtils;
import net.atos.wcs.batch.GacBatchConstants;
import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

/**
 *	该批次用于更新已经申请核销的案件，但是还没有核销的案件。
 *	更新这类案件的还款计划等记录
 */
public class BeforeWriteOffAmtJob  extends JobTask implements GacBatchConstants{
	static Logger logger = Logger.getLogger(BeforeWriteOffAmtJob.class);
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void beforeWriteOffAmtJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2206);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_BEFORE_WRITEOFF_AMT);
		this.setTaskName(GacBatchConstants.JOB_BEFORE_WRITEOFF_AMT);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_BEFORE_WRITEOFF_AMT,
				SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_BEFORE_WRITEOFF_AMT,
				SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	@Override
	public void run(JobExecutionContext context) throws Exception {
		this.addMessage("开始核销前还款记录更新跑批...");
		logger.info("开始核销前还款记录更新跑批...");

		Date bizDate, preBizDate;
		if(CommonUtils.isWebApp()){
			bizDate = getBizDate();
			preBizDate = getPreBizDate();
		}
		else{
		   bizDate = getBizDate("0001");
		   preBizDate = getPreBizDate("0001");
		}
		//查询出核销记录表中，已经发起核销申请且未核销的案件
		SQL sql = SQL.begin().sql("select b.contract_id from bd_writeoffs b where b.write_off_flag in ('W','B','P')").end();
		List list = JdbcTemplateEx.getInstance().find(sql);
		if(list!=null && list.size()>0){
			logger.info("查询核销案件成功...");
			for (int i = 0; i < list.size(); i++) {
				Map map = (Map) list.get(i);
				BigDecimal contractId=(BigDecimal) map.get("contract_id");
				String sqldelte1="delete from rental_amortization where contract_id='"+contractId+"'";
				String sqldelte2="delete from rental_overdue_wcs where contract_id='"+contractId+"'";
				String sqldelte3="delete from rental_trans_wcs where contract_id='"+contractId+"'";
				String sqldelte4="delete from repayment_plan_wcs where contract_id='"+contractId+"'";
				String sqldelte5="delete from ctr_charge_receivable_wcs where contract_id='"+contractId+"'";
				
				String sqlinsert1="INSERT INTO RENTAL_AMORTIZATION " +
						"(contract_id,agreement_seq,rental_id,receipt_id,principal_amt,dealer_receipt_id,interest_amt,interest_outstanding_amt,principal_outstanding_amt,execution_dte,inserted_by,capital_repayment_amt,rebate_amt,interest_repayment_amt,dealercapital_repayment_amt,capital_repaymentvat_amt,monthly_interest_amt,compound_interest_amt,source_code,etl_date) " +
						"SELECT " +
						"contract_id,agreement_seq,rental_id,receipt_id,principal_amt,dealer_receipt_id,interest_amt,interest_outstanding_amt,principal_outstanding_amt,execution_dte,inserted_by,capital_repayment_amt,rebate_amt,interest_repayment_amt,dealercapital_repayment_amt,capital_repaymentvat_amt,monthly_interest_amt,compound_interest_amt,'CMS',sysdate " +
						"FROM RENTAL_AMORTIZATION_SCHEDULE WHERE CONTRACT_ID = '"+contractId+"'";

				String sqlinsert2="INSERT INTO RENTAL_OVERDUE_WCS " +
						"(contract_id,agreement_seq,rental_id,rental_overdue_seq,receipt_id,overdue_dd,overdue_rte,rental_overdue_amt,net_overdue_amt,charge_waive_ind,charge_waive_pct,charge_waive_amt,waive_dte,settle_amt,execution_dte,inserted_by,waived_by,from_overdue_dte,to_overdue_dte,adjusted_amt,adjustment_sts,refund_amt,tax_amt,tax_settled_amt,overdue_amt,monthend_posted_amt,overdue_amt_posted,proposal_id,pboc_ind,source_code,etl_date) " +
						"SELECT " +
						"contract_id,agreement_seq,rental_id,rental_overdue_seq,receipt_id,overdue_dd,overdue_rte,rental_overdue_amt,net_overdue_amt,charge_waive_ind,charge_waive_pct,charge_waive_amt,waive_dte,settle_amt,execution_dte,inserted_by,waived_by,from_overdue_dte,to_overdue_dte,adjusted_amt,adjustment_sts,refund_amt,tax_amt,tax_settled_amt,overdue_amt,monthend_posted_amt,overdue_amt_posted,proposal_id,pboc_ind,source_code,etl_date " +
						"FROM RENTAL_OVERDUE WHERE CONTRACT_ID = '"+contractId+"'";

				String sqlinsert3="INSERT INTO RENTAL_TRANS_WCS " +
						"(contract_id,agreement_seq,rental_id,transaction_seq,receipt_id,receipt_amt,execution_dte,inserted_by,sd_settle_amt,gst_settle_amt,fid_settle_amt,sdgst_settle_amt,refund_amt,insurance_settled_amt,registration_settled_amt,interest_settled_amt,principal_settled_amt,wht_settle_amt,execution_from,pboc_ind) " +
						"SELECT " +
						"contract_id,agreement_seq,rental_id,transaction_seq,receipt_id,receipt_amt,execution_dte,inserted_by,sd_settle_amt,gst_settle_amt,fid_settle_amt,sdgst_settle_amt,refund_amt,insurance_settled_amt,registration_settled_amt,interest_settled_amt,principal_settled_amt,wht_settle_amt,execution_from,pboc_ind " +
						"FROM RENTAL_TRANS WHERE CONTRACT_ID = '"+contractId+"'";

				String sqlinsert4="INSERT INTO REPAYMENT_PLAN_WCS " +
						"(contract_id,agreement_seq,rental_id,due_dte,rental_amt,settle_amt,subsidy_amt,adjusted_amt,actual_due_dte,inserted_by,execution_dte,sd_amt,fid_amt,gst_amt,sd_gst_amt,sd_settle_amt,gst_settle_amt,fid_settle_amt,sdgst_settle_amt,adjustment_sts,subsidy_settle_amt,insurance_adjustment_amt,insurance_adjustment_sts,registration_adjustment_amt,registration_adjustment_sts,insurance_amt,registration_amt,insurance_settled_amt,registration_settled_amt,interest_settled_amt,principal_settled_amt,cmp_receivable_amt,guarantee_amt,guarantee_settle_amt,guarantee_adjustment_amt,guarantee_adjustment_sts,source_code,etl_date,deffered_odi_rental,deffered_odi_rental_due_dte) " +
						"SELECT " +
						"contract_id,agreement_seq,rental_id,due_dte,rental_amt,settle_amt,subsidy_amt,adjusted_amt,actual_due_dte,inserted_by,execution_dte,sd_amt,fid_amt,gst_amt,sd_gst_amt,sd_settle_amt,gst_settle_amt,fid_settle_amt,sdgst_settle_amt,adjustment_sts,subsidy_settle_amt,insurance_adjustment_amt,insurance_adjustment_sts,registration_adjustment_amt,registration_adjustment_sts,insurance_amt,registration_amt,insurance_settled_amt,registration_settled_amt,interest_settled_amt,principal_settled_amt,cmp_receivable_amt,guarantee_amt,guarantee_settle_amt,guarantee_adjustment_amt,guarantee_adjustment_sts,'CMS',sysdate,deffered_odi_rental,deffered_odi_rental_due_dte " +
						"FROM REPAYMENT_PLAN WHERE CONTRACT_ID = '"+contractId+"'";

				String sqlinsert5="INSERT INTO CTR_CHARGE_RECEIVABLE_WCS " +
						"(contract_id,agreement_seq,charge_cde,charge_seq,charge_rte,receipt_id,due_dte,tax_amt,charge_amt,total_charge_amt,settle_amt,financed_ind,execution_dte,inserted_by,charge_waived_ind,waived_dte,waived_by,charge_waive_pct,charge_waive_amt,adjusted_amt,tax_settle_amt,adjustment_sts,itc_chargeclaim_amt,priority_rnk,withhold_tax_amt,withhold_taxsettled_amt,proposal_id,charge_activation_ind,shortfall_amt,rental_id,source_code,etl_date) " +
						"SELECT " +
						"contract_id,agreement_seq,charge_cde,charge_seq,charge_rte,receipt_id,due_dte,tax_amt,charge_amt,total_charge_amt,settle_amt,financed_ind,execution_dte,inserted_by,charge_waived_ind,waived_dte,waived_by,charge_waive_pct,charge_waive_amt,adjusted_amt,tax_settle_amt,adjustment_sts,itc_chargeclaim_amt,priority_rnk,withhold_tax_amt,withhold_taxsettled_amt,proposal_id,charge_activation_ind,shortfall_amt,rental_id,source_code,etl_date " +
						"FROM CTR_CHARGE_RECEIVABLE WHERE CONTRACT_ID = '"+contractId+"'";
				try{
				JdbcTemplateEx.getInstance().execute(sqldelte1);
				JdbcTemplateEx.getInstance().execute(sqlinsert1);
				JdbcTemplateEx.getInstance().execute(sqldelte2);
				JdbcTemplateEx.getInstance().execute(sqlinsert2);
				JdbcTemplateEx.getInstance().execute(sqldelte3);
				JdbcTemplateEx.getInstance().execute(sqlinsert3);
				JdbcTemplateEx.getInstance().execute(sqldelte4);
				JdbcTemplateEx.getInstance().execute(sqlinsert4);
				JdbcTemplateEx.getInstance().execute(sqldelte5);
				JdbcTemplateEx.getInstance().execute(sqlinsert5);
				}
				catch(Exception e){
					logger.error("还款记录更新失败"+e.getMessage(), e);
					logger.info("还款记录更新失败");
					throw e;
				}
			}
		}
		this.addMessage("核销前案件还款记录批处理完成...");
		logger.info("核销前案件还款记录批处理完成...");		
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}
	

}
