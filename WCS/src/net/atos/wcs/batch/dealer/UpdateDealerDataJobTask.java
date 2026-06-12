package net.atos.wcs.batch.dealer;

import net.atos.wcs.batch.GacBatchConstants;
import net.atos.wcs.batch.GacBatchHandler;
import net.atos.wcs.dealer.DealerHandler;

import org.quartz.JobExecutionContext;
import org.springframework.context.ApplicationContext;

import com.atos.batch.BatchRunListener;

import workbench.apps.css.job.TfsBatchConstants;
import workbench.apps.css.job.agent.AgentConstants;
import workbench.functions.quartznew.JobTask;
import workbench.functions.quartznew.SchedulerConstant;

/**
 * @author Challenger 2015-05-08
 * @DESC 批量更新经销商数据JOB
 */
public class UpdateDealerDataJobTask extends JobTask implements AgentConstants, GacBatchConstants {

	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	public void updateData(ApplicationContext ctx) throws Exception {
//		System.out.println("Start updateData");
		this.setSeq(2032);
		this.setJobFullName(TfsBatchConstants.BATCH_DAY_OPEN);
		this.setTaskKey(GacBatchConstants.JOB_UPDATE_DEALER);
		this.setTaskName(GacBatchConstants.JOB_UPDATE_DEALER);

//		System.out.println("22222222Start updateData2");

		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_UPDATE_DEALER, SchedulerConstant.JOB_STATUS_RUNNING, "1");

//		System.out.println("333333Start updateData3");
		run(null);

		BatchRunListener.updateJobTaskStatus(TfsBatchConstants.BATCH_DAY_OPEN, GacBatchConstants.JOB_UPDATE_DEALER, SchedulerConstant.JOB_STATUS_STOPPED, "2");
	}

	@Override
	public void run(JobExecutionContext context) throws Exception {
//		System.out.println("Start runing...");
		if (GacBatchHandler.isHoliday()) {
//			System.out.println("今日为节假日，不执行该任务！");
			this.addMessage("今日为节假日，不执行该任务！");
			return;
		}

//		System.out.println("不是节假日，开始执行操作");
		try {
			DealerHandler.getInstance2().batchUpdateDealer();// 批量更新经销商数据,从bp_相关表中提取数据到bd_dealer中,AddByChaiLinglu20150508
//			System.out.println("数据更新完成");
			this.addMessage("批量更新经销商数据成功！");
		} catch (Exception e) {
//			System.out.println("********************e:" + e.getMessage());
			e.printStackTrace();
//			System.out.println("####################e:" + e.getMessage());
			this.addMessage("批量更新经销商数据出错，错误内容：" + e.getMessage());
			throw e;
		}

//		System.out.println("Finsh update");
	}

}
