package net.atos.wcs.batch.risk;

import java.util.ArrayList;
import java.util.Iterator;

import net.atos.wcs.batch.GacBatchConstants;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

import com.atos.batch.BatchRunListener;

/**
 * 
 * 风险分类作业
 *
 */
public class RiskClassifyJob extends JobTask implements GacBatchConstants {
	protected final Log logger = LogFactory.getLog(getClass());
	
	private int maxThread = 4;
	public RiskCaseQueue queue = null;
	private ArrayList<RiskClassifyWorkerThread> threadList = null;
	
	/**
	 * 非web应用调用此函数开始任务
	 * @param ctx
	 * @throws Exception
	 */
	public void riskClassifyJob(ApplicationContext ctx) throws Exception{
		this.setSeq(2082);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_RISK_CLASSIFY);
		this.setTaskName(GacBatchConstants.JOB_RISK_CLASSIFY);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_RISK_CLASSIFY,
				 SchedulerConstant.JOB_STATUS_RUNNING,"1");
		run(null);
		
		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_RISK_CLASSIFY,
				 SchedulerConstant.JOB_STATUS_STOPPED,"2");
	}
	
	@Override
	public void run(JobExecutionContext context) throws Exception {
		this.queue = new RiskCaseQueue();
		
		threadList = new ArrayList<RiskClassifyWorkerThread>();
		this.addMessage("开始风险分类主流程...");
		logger.info("开始风险分类主流程...");
		
		//end
		for (int i = 0; i < maxThread; i++) {
			String threadName = "RiskClassifyJob" + i;
			RiskClassifyWorkerThread thread = new RiskClassifyWorkerThread(threadName, queue);
			logger.info("Initilize RiskClassifyJob..... " + thread.getName());
			thread.setRiskClassifyJob(this);
			thread.start();
			threadList.add(thread);
		}
		
		int queueSize = queue.getQueueSize();
		int tempCount = 0;
		Throwable ex = null;
		RiskClassifyWorkerThread thread  = null;
		this.addMessage("需要处理的案件数量:"+ queueSize);
		while(true){
			boolean flag = true;
			for (int i = 0; i < maxThread; i++) {
				thread = (RiskClassifyWorkerThread) threadList.get(i);
				flag = flag && !(thread.isAlive());
				if(ex == null)
					ex = thread.getEx();
			}
			
			if (ex != null)
				for (int i = 0; i < maxThread; i++) {
					thread = (RiskClassifyWorkerThread) threadList.get(i);
					thread.setTerminateFlag(true);
				}
			this.addMessage("当前处理的案件数量:" + queue.getProcessed());
			
			if(flag) {
				break;
			}
			
			logger.info("[Risk Classify] Queue:" + queueSize + " Remain:" + (queueSize - queue.getProcessed()) + " Speed:" + (queue.getProcessed() - tempCount) + "/25s");
			tempCount = queue.getProcessed();			
			
			Thread.sleep(25000L);
		}
		this.addMessage("案件风险分类主流程:" + (ex == null ? "成功完成" : "异常结束"));
		
		
		//this.setCutMsg(false);
		if(ex != null) {
			Iterator it = threadList.iterator();
			while (it.hasNext()) {
				RiskClassifyWorkerThread t = (RiskClassifyWorkerThread) it.next();
				Throwable e = t.getEx();
				if (e != null) {
					this.addMessage("Risk Classify failed! " + e.getMessage());
				}
			}
			
		}
		
		if(ex!=null){
			throw Exceptions.source(ex);
		}
		
	}

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}

}
