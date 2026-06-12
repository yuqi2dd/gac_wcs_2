/**
 * 
 */
package workbench.functions.quartz.sysbatch;



import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;


import workbench.functions.quartz.job.AbstractJob;

/**
 * @author Wang Tao
 */

/**
 *TODO discuss with zcy ,zj about the business logic.
 * check the tasks,whoes dueTime reached, should do some actions here,
 * don't know what to do yet, But to agent tasks, the tasks should be withdrawed
 * and reassgined to another agent task type, 
 */

public class CheckTaskDueTimeJob extends AbstractJob {
	static final Log logger = LogFactory.getLog(CheckTaskDueTimeJob.class);
	
	public boolean isTransactional(){
		return true;
	}
	
	public void run() {
		//what to do here,  get all activetasks, 
		/*TaskService taskService = (TaskService) BeanLoader.getBean(TaskService.class);
		List overDueTaskList =taskService.findOverDueActiveTasks();
		logger.info(" The overdue tasks list size"+ overDueTaskList.size());
		for(Iterator it= overDueTaskList.iterator();it.hasNext();){
			Task task = (Task) it.next();
			taskService.handleOverDueTask(task);
		}*/
	}
}
