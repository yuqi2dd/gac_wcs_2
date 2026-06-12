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
public class UserModeCache {
	
	protected final Log logger = LogFactory.getLog(getClass());
	
	private Map userModequeueMap = new HashMap();
	
	public  TaskQueue getTaskQueue(String taskTypeId,String positionId,String userId) {
		UserModePrimaryKey key = new UserModePrimaryKey(taskTypeId,positionId,userId);
		synchronized (userModequeueMap) {
			TaskQueue queue = (TaskQueue) this.userModequeueMap.get(key);
			if(queue==null) {
				queue= new TaskQueue();
				userModequeueMap.put(key, queue);
			}
			if (logger.isDebugEnabled()) {
				logger.debug(Thread.currentThread().getName()+" got taskQueue:"+key);
			}
			return queue;
		}
	}
	
	public void refreshAll() {
		synchronized(userModequeueMap) {
			for (Iterator iter = this.userModequeueMap.keySet().iterator(); iter.hasNext();) {
				UserModePrimaryKey key = (UserModePrimaryKey) iter.next();
				TaskQueue queue = (TaskQueue) this.userModequeueMap.get(key);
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
		synchronized(userModequeueMap) {
			for (Iterator iter = this.userModequeueMap.keySet().iterator(); iter.hasNext();) {
				UserModePrimaryKey key = (UserModePrimaryKey) iter.next();
				TaskQueue queue = (TaskQueue) this.userModequeueMap.get(key);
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
	
	boolean removeTask(String taskId,String taskTypeId,String positionId,String userId) {
		TaskQueue queue= this.getTaskQueue(taskTypeId, positionId,userId);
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

	private class UserModePrimaryKey{
		
		private String taskTypeId;
		private String positionId;
		private String userId;
		
		public UserModePrimaryKey(String taskTypeId,String positionId,String userId) {
			this.taskTypeId=taskTypeId;
			this.positionId=positionId;
			this.userId= userId;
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
		public String getUserId() {
			return userId;
		}
		public void setUserId(String userId) {
			this.userId = userId;
		}
		public boolean equals(Object obj) {
			if ( (this == obj ) ) return true;
			if ( (obj == null ) ) return false;
			if ( !(obj instanceof UserModePrimaryKey) ) return false;
			UserModePrimaryKey key = (UserModePrimaryKey)obj;
			return 
			((this.getTaskTypeId()==key.getTaskTypeId())
					|| ( this.getTaskTypeId()!=null && key.getTaskTypeId()!=null && this.getTaskTypeId().equals(key.getTaskTypeId()) ) )
					&& ( (this.getPositionId()==key.getPositionId()) 
							|| ( this.getPositionId()!=null && key.getPositionId()!=null && this.getPositionId().equals(key.getPositionId()))
							&& ( (this.getPositionId()==key.getPositionId()) 
									|| ( this.getPositionId()!=null && key.getPositionId()!=null && this.getPositionId().equals(key.getPositionId()))));
		}
		public int hashCode() {
			int result = 17;
			result = 37 * result + (getTaskTypeId() == null ? 0 : getTaskTypeId().hashCode() );
			result = 37 * result + ( this.getPositionId() == null ? 0 : this.getPositionId().hashCode() );
			result = 37 * result + ( this.getUserId() == null ? 0 : this.getUserId().hashCode() );
			return result;
		}
		public String toString() {
			if(this.taskTypeId==null&&this.positionId==null&&this.userId==null)
				return null;
			return this.taskTypeId+":"+this.positionId+":"+this.userId;
		}
	}

	/**
	 * @param taskTypeId
	 */
	public void refresh(String taskTypeId) {
		if(taskTypeId==null)
			return;
		List keySet;
		synchronized (userModequeueMap) {
			keySet = new ArrayList(userModequeueMap.keySet());
		}
		for (Iterator iterator = keySet.iterator(); iterator.hasNext();) {
			UserModePrimaryKey key = (UserModePrimaryKey) iterator.next();
			if(key.getTaskTypeId().equals(taskTypeId)) {
				synchronized (userModequeueMap) {
					TaskQueue taskQueue=(TaskQueue) userModequeueMap.get(key);
					if(taskQueue!=null)
						taskQueue.clear();
				}
			}
		}
		
	}
	
}
