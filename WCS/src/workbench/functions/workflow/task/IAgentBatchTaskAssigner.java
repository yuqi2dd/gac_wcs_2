/**
 * 
 */
package workbench.functions.workflow.task;

import java.util.List;


/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-3-22
 */
public interface IAgentBatchTaskAssigner {
	
	public List doAssign(List agentPreAssignList);
	
}
