/**
 * 
 */
package workbench.functions.rule.helper;

/**
 * @author Wang Tao (wangtao.pkuss@gmail.com)
 *
 */
public class TaskTypeRuleHelper {


	private String taskCategoryId;

	private String taskTypeId;

	public String getTaskCategoryId() {
		//System.out.println("getTaskCategoryId"+taskCategoryId);
		return taskCategoryId;
	}

	public void setTaskCategoryId(String taskCategoryId) {
		this.taskCategoryId = taskCategoryId;
		
	}

	public String getTaskTypeId() {
		return taskTypeId;
	}

	public void setTaskTypeId(String taskTypeId) {
		this.taskTypeId = taskTypeId;
		//System.out.println("setTaskTypeId"+taskTypeId);
	}
	

}
