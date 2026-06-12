package workbench.app.cc.entities.generated;

import workbench.core.model.ds.AbstractCompositePK;

public class TmpTaskTypeAuthId extends AbstractCompositePK {

	public String contentTemplateID;

	public String taskCategoryId;

	public String getContentTemplateID() {
		return contentTemplateID;
	}

	public void setContentTemplateID(String contentTemplateID) {
		this.contentTemplateID = contentTemplateID;
	}

	public String getTaskCategoryId() {
		return taskCategoryId;
	}

	public void setTaskCategoryId(String taskCategoryId) {
		this.taskCategoryId = taskCategoryId;
	}
}
