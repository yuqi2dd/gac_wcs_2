package workbench.app.cc.entities.generated;

import net.atos.wcs.entity.task.TaskCategory;
import workbench.entities.generated.ContentTemplate;

public class TmpTaskTypeAuth {

	private String id;

	private String taskCategoryId;
	private String contentTemplateId;
	private String contentTypeId;

	private ContentTemplate contentTemplate;
	private TaskCategory taskCategory;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTaskCategoryId() {
		return taskCategoryId;
	}

	public void setTaskCategoryId(String taskCategoryId) {
		this.taskCategoryId = taskCategoryId;
	}

	public String getContentTemplateId() {
		return contentTemplateId;
	}

	public void setContentTemplateId(String contentTemplateId) {
		this.contentTemplateId = contentTemplateId;
	}

	public String getContentTemplateName() {
		if (contentTemplate == null) {
			return null;
		}
		return contentTemplate.getContentTemplateName();
	}

	public ContentTemplate getContentTemplate() {
		return contentTemplate;
	}

	public void setContentTemplate(ContentTemplate contentTemplate) {
		this.contentTemplate = contentTemplate;
	}

	public TaskCategory getTaskCategory() {
		return taskCategory;
	}

	public void setTaskCategory(TaskCategory taskCategory) {
		this.taskCategory = taskCategory;
	}

	public String getTaskCategoryNameCn() {
		if (taskCategory == null) {
			return null;
		}
		return taskCategory.getTaskCategoryNameCn();
	}

	public void setTaskCategoryNameCn(String taskCategoryNameCn) {
		if (taskCategory == null) {
			taskCategory = new TaskCategory();
		}
		taskCategory.setTaskCategoryNameCn(taskCategoryNameCn);
	}

	public String getContentTypeId() {
		return contentTypeId;
	}

	public void setContentTypeId(String contentTypeId) {
		this.contentTypeId = contentTypeId;
	}
}
