/**
 * Created on 2007-8-6
 * Copyright Atos Origin. All rights reserved.
 *
 */
package workbench.functions.task.cache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-8-6
 */
public class GroupModeCache {
	
	protected final Log logger = LogFactory.getLog(getClass());
	
	private Map groupModequeueMap = new HashMap();
	
	public  TaskQueue getTaskQueue(String taskTypeId,String positionId) {
		GroupModePrimaryKey key = new GroupModePrimaryKey(taskTypeId,positionId);
		synchronized (groupModequeueMap) {
			TaskQueue queue = (TaskQueue) this.groupModequeueMap.get(key);
			if(queue==null) {
				queue= new TaskQueue();
				groupModequeueMap.put(key, queue);
			}
			if (logger.isDebugEnabled()) {
				logger.debug(Thread.currentThread().getName()+" got taskQueue:"+key);
			}
			return queue;
		}
	}
	
	public void refreshAll() {
		synchronized(groupModequeueMap) {
			for (Iterator iter = this.groupModequeueMap.keySet().iterator(); iter.hasNext();) {
				GroupModePrimaryKey key = (GroupModePrimaryKey) iter.next();
				TaskQueue queue = (TaskQueue) this.groupModequeueMap.get(key);
				synchronized (queue) {
					queue.clear();
					if (logger.isDebugEnabled()) {
						logger.debug(Thread.currentThread().getName()+"queue cleared:"+key);
					}
				}
			}
		}
	}
	
	public void refresh(long timeout) {
		synchronized(groupModequeueMap) {
			for (Iterator iter = this.groupModequeueMap.keySet().iterator(); iter.hasNext();) {
				GroupModePrimaryKey key = (GroupModePrimaryKey) iter.next();
				TaskQueue queue = (TaskQueue) this.groupModequeueMap.get(key);
				synchronized (queue) {
					if ((System.currentTimeMillis() - queue.getUpdateTime()) > timeout) {
						queue.clear();
						if (logger.isDebugEnabled()) {
							logger.debug(Thread.currentThread().getName()
									+ "queue cleared:" + key);
						}
					}
				}
			}
		}
	}
	
	boolean removeTask(String taskId,String taskTypeId,String positionId) {
		TaskQueue queue= this.getTaskQueue(taskTypeId, positionId);
		synchronized(queue) {
			if(queue.size()<=0) {
				if (logger.isDebugEnabled()) {
					logger.debug(Thread.currentThread().getName()+"no such task:"+taskId+" unable to remove task from queue:"+taskTypeId+":"+positionId);
				}
				return false;
			}else {
				if (logger.isDebugEnabled()) {
					logger.debug(Thread.currentThread().getName()+"removed task:"+taskId+" from queue:"+taskTypeId+":"+positionId);
				}
				return queue.remove(taskId);
			}
		}
	}
	
	

	
	private class GroupModePrimaryKey{
		
		private String taskTypeId;
		private String positionId;
		
		public GroupModePrimaryKey(String taskTypeId,String positionId) {
			this.taskTypeId=taskTypeId;
			this.positionId=positionId;
		}
		public String getPositionId() {
			return positionId;
		}
		public String getTaskTypeId() {
			return taskTypeId;
		}
		public void setPositionId(String positionId) {
			this.positionId = positionId;
		}
		public void setTaskTypeId(String taskTypeId) {
			this.taskTypeId = taskTypeId;
		}
		public boolean equals(Object obj) {
			if ( (this == obj ) ) return true;
			if ( (obj == null ) ) return false;
			if ( !(obj instanceof GroupModePrimaryKey) ) return false;
			GroupModePrimaryKey key = (GroupModePrimaryKey)obj;
			return 
			((this.getTaskTypeId()==key.getTaskTypeId())
					|| ( this.getTaskTypeId()!=null && key.getTaskTypeId()!=null && this.getTaskTypeId().equals(key.getTaskTypeId()) ) )
					&& ( (this.getPositionId()==key.getPositionId()) 
							|| ( this.getPositionId()!=null && key.getPositionId()!=null && this.getPositionId().equals(key.getPositionId()) ) );
		}
		public int hashCode() {
			int result = 17;
			result = 37 * result + (getTaskTypeId() == null ? 0 : getTaskTypeId().hashCode() );
			result = 37 * result + ( this.getPositionId() == null ? 0 : this.getPositionId().hashCode() );
			return result;
		}
		public String toString() {
			if(this.taskTypeId==null&&this.positionId==null)
				return null;
			return this.taskTypeId+":"+this.positionId;
		}
	}
	
}
