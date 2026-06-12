/**
 * Created on 2007-7-24
 * Copyright Atos Origin. All rights reserved.
 *
 */
package workbench.functions.task.cache;

import java.util.List;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-7-24
 */
public interface ITaskHandler {

	public List findGroupTaskIds(String taskTypeId,String positionId,int fetchSize);
	
	public List findUserTaskIds(String taskTypeId,String positionId,String userId,int fetchSize,String virtualFlag);
	
	public void lockTask(String taskId,String userId);
	
	public void unlockTask(String taskId,String userId);
	
}
