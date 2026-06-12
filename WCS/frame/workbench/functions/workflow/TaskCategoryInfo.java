package workbench.functions.workflow;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-7
 */
public class TaskCategoryInfo {
	String id;
	String name;
	String description;
	int owfStepId;
	String tag;
	boolean noTask;
	
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public int getOwfStepId() {
		return owfStepId;
	}
	public void setOwfStepId(int wfStepId) {
		this.owfStepId = wfStepId;
	}
	
	public String getTag(){
		return tag;
	}
	
	public void setTag(String tag){
		this.tag = tag;
	}
	
	public String toString(){
		return "id=" + getId() + 
				", name=" + getName() + 
				", description=" + getDescription() +
				", owfStepId=" + getOwfStepId() + 
				", tag=" + getTag();
	}
	
	public boolean isNoTask() {
		return noTask;
	}
	public void setNoTask(boolean noTask) {
		this.noTask = noTask;
	}
	
}
