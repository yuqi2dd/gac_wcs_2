package workbench.apps.cc.functions.job;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;

import workbench.apps.cc.functions.infmodule.creditquery.ICreditInfoQueryService;
import workbench.functions.quartznew.JobTask;

public class CreditInfoQueryUploadJob extends JobTask {

	Logger logger = Logger.getLogger(CreditInfoQueryUploadJob.class);
	
	private ICreditInfoQueryService creditInfoService;
	
	boolean isUploadSuccess = false;
	
	@Override
	public void run(JobExecutionContext context) throws Exception {
		logger.info("CreditInfoQueryUploadJob start.");
		try {
			isUploadSuccess = creditInfoService.uploadRequest();
		} catch (Exception e) {
			logger.error("CreditInfoQueryUploadJob failed: " + e.getMessage());
			addMessage(e.getMessage());
			isUploadSuccess = false;
		} 
		if (!isUploadSuccess) {
			logger.info("CreditInfoQueryUploadJob failed.");
			addMessage("CreditInfoQueryUploadJob failed.");
		} else {
			logger.info("CreditInfoQueryUploadJob executed successfully.");
			addMessage("CreditInfoQueryUploadJob executed successfully.");
		}
	}
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
	}

	public void setCreditInfoService(ICreditInfoQueryService creditInfoService) {
		this.creditInfoService = creditInfoService;
	}

}
