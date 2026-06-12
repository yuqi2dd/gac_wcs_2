package workbench.functions.quartz.sysbatch;

import workbench.functions.quartz.job.AbstractJob;

/*
 * Auto transmit Case to another step of workflow,   
 */
public class CaseAutoTransmitJob extends AbstractJob {
	private String nextStep;
	private String userID;
	private String ccID;
	private String taskID;
	

	public String getNextStep() {
		return nextStep;
	}

	public void setNextStep(String nextStep) {
		this.nextStep = nextStep;
	}

	public void run() {
		// TODO Auto-generated method stub
		/*Debug.check(ccID);
		Debug.check(userID);
		Debug.check(nextStep);
		Debug.check(taskID);

		SimpleWorkflowManager swm= (SimpleWorkflowManager) WorkbenchContextLoaderServlet.getBean("workflowManager");
		WorkflowProgressAware wfpa = new WorkflowProgressAware();
		wfpa.setWfActionId(CaseConstants.WF_ACTION_ID_MONITOR);//the ID from Collection.xml Monitor_Action;
		Action action = swm.newAction(CaseConstants.ACTION_TYPE_ID_REQUEST_TRANSMIT);
		action.setUser(CaseConstants.SYSTEM_DEFAULT_USER);
		
		//CollectionCase cc = this.getCollectionCase(ccID);
		Task task = this.getTask(taskID);
		action.setTask(task);
		
		//wfpa.setCaseEntity(cc);
		wfpa.setTask(task);
//		wfpa.setUserId(CaseConstants.SYSTEM_DEFAULT_USER);
		wfpa.setSystemDecideAssignMethod(true);
		wfpa.addParam("taskType",nextStep);
		wfpa.addParam("taskID",taskID);
		wfpa.addParam("distributionMethod",CaseConstants.WF_DISTRIBUTION_SPECIAL);
		swm.doWorkflowAction(wfpa);*/
	}
	//private CollectionCase getCollectionCase(String caseID){
		//CollectionCaseService ccs = (CollectionCaseService) WorkbenchContextLoaderServlet.getBean("collectionCaseService");
		//CollectionCase cc=null;
		//try {
		//	cc= (CollectionCase) ccs.get("CollectionCase",caseID);
		//} catch (OperationExecutionException e) {
			// TODO Auto-generated catch block
		//	throw Exceptions.source(e);
		//}
		//return cc;
	//}
	
	public CaseAutoTransmitJob() {
		super();
		// TODO Auto-generated constructor stub
	}

	public String getCcID() {
		return ccID;
	}

	public void setCcID(String ccID) {
		this.ccID = ccID;
	}

	public String getTaskID() {
		return taskID;
	}

	public void setTaskID(String taskID) {
		this.taskID = taskID;
	}

	public String getUserID() {
		return userID;
	}

	public void setUserID(String userID) {
		this.userID = userID;
	}
}
