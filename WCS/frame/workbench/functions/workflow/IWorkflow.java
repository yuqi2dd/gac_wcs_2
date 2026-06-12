package workbench.functions.workflow;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public interface IWorkflow {
	public String getWfId();
	
	public String getWfName();
	
	public Object getTaskVar(String taskId, String varName);
	
	public void setTaskVar(String taskId, String varName, Object value);
	
	public void removeTaskVar(String taskId, String varName);
	
	public Object getGlobalVar(String name);
	
	public void setGlobalVar(String name, Object value);
	
	public void removeGlobalVar(String name);
	
	//public boolean removeWorkFlowInstance(String wfId);
}
