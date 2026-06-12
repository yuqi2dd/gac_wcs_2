package workbench.apps.cc.functions.job;



import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.cc.entity.constants.MainFrameConstants;
import workbench.functions.infmodule.BatchManager;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

public class SendCCFlagFileToMFJob extends JobTask implements MainFrameConstants{

	Logger logger = Logger.getLogger(SendCCFlagFileToMFJob.class );
	String caseTypeId=CCaseConstants.BUSINESS_TIME_ID;
	public  void run(JobExecutionContext context) throws Exception{
		System.out.println("-== SendCCFlagFileToMFJob start ==-");
		BatchManager.getInstance().sendInterfaceFile(CCFLAG_FILE_TYPE_NAME,DateUtils.getBusinessTimestamp(caseTypeId));		
		System.out.println("-== SendCCFlagFileToMFJob stop ==-");
	}
	public void rollBack(JobExecutionContext context) throws Exception{
		
	}

	
	
}
