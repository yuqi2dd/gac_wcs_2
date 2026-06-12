package workbench.functions.quartz.sysbatch;

import workbench.functions.quartz.job.AbstractJob;
import workbench.functions.user.services.UserAvailabilityHandler;

/**
 * 更新操作员可用状态的批处理任务
 */
public class UpdateUserAvailabilityJob extends AbstractJob{

	public void run(){
		UserAvailabilityHandler.getInstance().syncUserUnAvailabilityWithWorkingDay();
		UserAvailabilityHandler.getInstance().syncUserAvailabilityWithWorkingDay();		
	}
}
