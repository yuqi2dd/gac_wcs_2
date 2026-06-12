package net.atos.wcs.batch.commission;

import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.entity.agentcommission.PmAgentCommission;

import org.apache.commons.collections.map.ListOrderedMap;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;
import workbench.utils.DateUtils;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 佣金结算任务(关门批)
 *
 */
public class AgentCommissionStatJob extends JobTask implements GacBatchConstants{

	AgentCommissionHandler commissionHandler = null;
	
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void agentCommissionStatJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2049);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_END);
		this.setTaskKey(GacBatchConstants.JOB_COMMISSION_STAT);
		this.setTaskName(GacBatchConstants.JOB_COMMISSION_STAT);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_COMMISSION_STAT,
				  SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_END, GacBatchConstants.JOB_COMMISSION_STAT,
				  SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {

	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
		addMessages("开始佣金结算...");
		//是否月初
		Date currDt = DateUtils.getBusinessDate("0001");
		Calendar cal=Calendar.getInstance();
		cal.setTime(currDt);
		int day = cal.get(Calendar.DAY_OF_MONTH);
		if(day != 1){
			addMessages("非月初不需要进行佣金结算");
			return;
		}
		commissionHandler = AgentCommissionHandler.getInstance();
		//上一月
		String previousMonth = commissionHandler.getPreviousMonth(cal);
		List commissionList = commissionHandler.getAgentCommission(previousMonth);
		for (Iterator iter = commissionList.iterator(); iter.hasNext();) {
			ListOrderedMap orderedMap = (ListOrderedMap) iter.next();
			//orderedMap.put(orderedMap.get("PARAM_NAME").toString(), orderedMap.get("PARAM_VALUE").toString());
			PmAgentCommission agentCommission = new PmAgentCommission();
			agentCommission.setAgentId(orderedMap.get("AGENT_CODE").toString());
			agentCommission.setCommissionMonth(previousMonth);
			agentCommission.setCollectionAmt(Double.valueOf(orderedMap.get("RECEIPT_AMT").toString()));
			agentCommission.setStatDt(currDt);
			agentCommission.setCommission(orderedMap.get("COMMISSION") == null ? 0:Double.valueOf(orderedMap.get("COMMISSION").toString()));
			HibernateTemplateEx.getInstance().save(agentCommission);
		}
		addMessages("佣金结算完毕...");
	}

}
