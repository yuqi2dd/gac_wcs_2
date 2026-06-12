package workbench.apps.cc.functions.job;

import workbench.functions.quartz.job.AbstractJob;
import workbench.functions.user.services.UserAvailabilityHandler;

public class UpdateUserAvailabilityJob extends AbstractJob{

	public void run(){
		UserAvailabilityHandler.getInstance().syncUserUnAvailabilityWithWorkingDay();
		UserAvailabilityHandler.getInstance().syncUserAvailabilityWithWorkingDay();		
	}
}
