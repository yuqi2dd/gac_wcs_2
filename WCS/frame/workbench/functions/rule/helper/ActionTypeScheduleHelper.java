/**
 * 
 */
package workbench.functions.rule.helper;

import workbench.functions.channel.services.IChannelBatchInfo;
import workbench.functions.channel.services.IContentTemplate;

/**
 * @author taylor
 *
 */
public class ActionTypeScheduleHelper implements IChannelBatchInfo{
	private String nextStep;
	private int actionTimes; 
	private int intervalDays; 
	private int afterDays;
	private String actionTypeID;
	public int getActionTimes() {
		return actionTimes;
	}

	public String getActionTypeID() {
		return actionTypeID;
	}

	public void setActionTypeID(String actionTypeID) {
		this.actionTypeID = actionTypeID;
	}

	public void setActionTimes(int actionTimes) {
		this.actionTimes = actionTimes;
	}

	public int getIntervalDays() {
		return intervalDays;
	}

	public void setIntervalDays(int intervalDays) {
		this.intervalDays = intervalDays;
	}


	/**
	 * 
	 */
	public ActionTypeScheduleHelper() { 
		super();
		// TODO Auto-generated constructor stub
	}
	
	public ActionTypeScheduleHelper(String taskTypeID){
		this.actionTypeID = taskTypeID;		
	}

	/**
	 * @param args
	 */
	public static void toBeDel(String[] args) {
		// TODO Auto-generated method stub

	}

	public int getAfterDays() {
		return afterDays;
	}

	public void setAfterDays(int afterDays) {
		this.afterDays = afterDays;
	}

	public String getNextStep() {
		return nextStep;
	}

	public void setNextStep(String nextStep) {
		this.nextStep = nextStep;
	}

	public IContentTemplate getContentTemplate() {
		// TODO Auto-generated method stub
		return null;
	}

	public String getTemplate() {
		// TODO Auto-generated method stub
		return null;
	}

	public String getTemplateId() {
		// TODO Auto-generated method stub
		return null;
	}
}
