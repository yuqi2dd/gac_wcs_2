
package workbench.apps.cc.functions.rules;

import workbench.functions.channel.services.IChannelBatchInfo;


/**
 * 
 *
 * Creation Date : Oct 14, 2006
 * @author : <a href="mailto:gtivan@gmail.com">Ivan Yang</a>
 * 
 */
public class AutoCollectionInfo implements IChannelBatchInfo{

	private String taskType;
	private String origTaskType;
	private String template;
	private String templateId;
	private int actionTimes; 
	private int intervalDays; 
	private int expDays;
	
	public AutoCollectionInfo(String origTaskType) {
		super();
		this.origTaskType = origTaskType;
	}
	
	public int getActionTimes() {
		return actionTimes;
	}
	public void setActionTimes(int actionTimes) {
		this.actionTimes = actionTimes;
	}
	public int getExpDays() {
		return expDays;
	}
	public void setExpDays(int expDays) {
		this.expDays = expDays;
	}
	public int getIntervalDays() {
		return intervalDays;
	}
	public void setIntervalDays(int intervalDays) {
		this.intervalDays = intervalDays;
	}
	public String getOrigTaskType() {
		return origTaskType;
	}
	public void setOrigTaskType(String origTaskType) {
		this.origTaskType = origTaskType;
	}
	public String getTaskType() {
		return taskType;
	}
	public void setTaskType(String taskType) {
		this.taskType = taskType;
	}
	public String getTemplate() {
		return template;
	}
	public void setTemplate(String template) {
		this.template = template;
	}

	public String getTemplateId() {
		return templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	} 
	
	
}