package workbench.apps.cc.functions.job;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;

import workbench.apps.cc.functions.infmodule.creditquery.ICreditInfoQueryService;
import workbench.functions.quartznew.JobTask;

public class CreditInfoQueryDownloadJob extends JobTask {

	Logger logger = Logger.getLogger(CreditInfoQueryDownloadJob.class);
	
	private ICreditInfoQueryService creditInfoService;
	
	boolean isDownloadSuccess = false;

	@Override
	public void run(JobExecutionContext context) throws Exception {
		logger.info("CreditInfoQueryDownloadJob start.");
		try {
			isDownloadSuccess = creditInfoService.downloadResponse();
		} catch (Exception e) {
			logger.error("CreditInfoQueryDownloadJob failed: " + e.getMessage());
			addMessage(e.getMessage());
			isDownloadSuccess = false;
		}
		try {
			creditInfoService.cleanData();
		} catch (Exception e) {
			logger.error("Attentation: Date clean task failed: " + e.getMessage());
			addMessage("Attentation: Date clean task failed.");
			addMessage(e.getMessage());
		}
		if (!isDownloadSuccess) {
			logger.info("CreditInfoQueryDownloadJob failed.");
			addMessage("CreditInfoQueryDownloadJob failed.");
		} else {
			logger.info("CreditInfoQueryDownloadJob executed successfully.");
			addMessage("CreditInfoQueryDownloadJob executed successfully.");
		}
	}
	
	@Override
	public void rollBack(JobExecutionContext context) throws Exception {
	}

	public void setCreditInfoService(ICreditInfoQueryService creditInfoService) {
		this.creditInfoService = creditInfoService;
	}

}
