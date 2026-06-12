package workbench.entities.generated;

import java.io.Serializable;



public class TmpChannelRecord  implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8184450510349845658L;

	private String id;
	private String contentTemplateId;

	private String channelType;
	
	private String taskTypeId;

	private String caseId;

	
	public TmpChannelRecord() {
		
	}
	public TmpChannelRecord(String iCaseId, String icontentTemplateId, String icontentTypeId, String itaskTypeId) {
		caseId = iCaseId;
		contentTemplateId = icontentTemplateId;
		channelType = icontentTypeId;
		taskTypeId = itaskTypeId;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCaseId() {
		return caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getContentTemplateId() {
		return contentTemplateId;
	}

	public void setContentTemplateId(String contentTemplateId) {
		this.contentTemplateId = contentTemplateId;
	}

	
	public String getTaskTypeId() {
		return taskTypeId;
	}

	public void setTaskTypeId(String taskTypeId) {
		this.taskTypeId = taskTypeId;
	}

	public String getChannelType() {
		return channelType;
	}

	public void setChannelType(String channelType) {
		this.channelType = channelType;
	}

	

}
