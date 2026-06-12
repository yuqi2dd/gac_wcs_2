package workbench.apps.cc.functions.ss;

import org.quartz.JobExecutionContext;

import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartznew.JobTask;

public class FetchData4SASTask extends JobTask {

	private FetchData4SASService fetchDataService;

	public void rollBack(JobExecutionContext context) throws Exception {
		try {
			fetchDataService.cleanData(getBizDate());
		} catch (Exception ex) {
			addMessage("clean ss data failed! " + ex.getMessage());
			throw Exceptions.source(ex);
		}
	}

	public void run(JobExecutionContext context) throws Exception {
		try {
			String[] result = fetchDataService.generateData(getBizDate());
			if (result != null && result.length > 0) {
				for (int i = 0; i < result.length; i++) {
					addMessage(result[i]);
				}
			}
		} catch (Exception ex) {
			addMessage("generate ss data failed! " + ex.getMessage());
			throw Exceptions.source(ex);
		}
	}

	public void setFetchDataService(FetchData4SASService fetchDataService) {
		this.fetchDataService = fetchDataService;
	}

	public FetchData4SASService getFetchDataService() {
		return fetchDataService;
	}

}
