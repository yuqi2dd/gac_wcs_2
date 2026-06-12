/**
 * Created on 2007-7-12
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
import org.springframework.util.Assert;

/**
 * 
 * Global register of task lock status, providing support 
 * for one user processing one task.
 * When one task be got by one user, the task should be registered as locked,
 * and unregistered after processed. 
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-7-12
 */

public class TaskLockRegister {
	
	protected final Log logger = LogFactory.getLog(getClass());
	
	Map taskRegister = new HashMap();
	
	/** 
	 * Check whether the taskId be registered.
	 * @param taskId
	 * @return
	 */
	public synchronized boolean isRegistered(String taskId) {
		Assert.notNull(taskId);
		RegElement value =(RegElement) taskRegister.get(taskId);
		if(value==null)
			return false;
		return true;
	}
	/** 
	 * @see workbench.functions.task.cache.ITaskLockRegister#register(java.lang.String, java.lang.String)
	 */
	public synchronized boolean register(String taskId,String userId) {
		Assert.notNull(taskId);
		Assert.notNull(userId);
		RegElement value= (RegElement) taskRegister.get(taskId);
		if(value!=null) {
			if(userId.equals(value.getLockUser())) {
				value.setLockTime(System.currentTimeMillis());
				if (logger.isDebugEnabled()) {
					logger.debug(Thread.currentThread().getName()+"Already Registered!!!, by user:"+userId+" registered taskId:"+taskId);
				}
				return true;
			}
			if (logger.isDebugEnabled()) {
				logger.debug(Thread.currentThread().getName()+"Register failed!!!,already registered taskId:"+taskId);
			}
			return false;
		}else {
			value = new RegElement();
			value.setLockUser(userId);
			value.setLockTime(System.currentTimeMillis());
			value.setTaskId(taskId);
			taskRegister.put(taskId, value);
			if (logger.isDebugEnabled()) {
				logger.debug(Thread.currentThread().getName()+"Register success!!!, registered taskId:"+taskId);
			}
			return true;
		}
	}
	
	/** 
	 * @see workbench.functions.task.cache.ITaskLockRegister#unRegisterTask(java.lang.String, java.lang.String)
	 */
	public synchronized boolean unRegisterTask(String taskId,String userId) {
		Assert.notNull(taskId);
		Assert.notNull(userId);
//		PrimaryKey key = new PrimaryKey(taskId,userId);
		RegElement element = (RegElement) taskRegister.get(taskId);
		if(element!=null) {
			if(!userId.equals(element.getLockUser())) {
				if (logger.isDebugEnabled()) {
					logger.debug(Thread.currentThread().getName()+"Unregister failed!!!, taskId:"+taskId+" locked by user:"+element.getLockUser()+" can't be unlocked by user:"+userId);
				}
				return false;
			}
			taskRegister.remove(taskId);
			if (logger.isDebugEnabled()) {
				logger.debug(Thread.currentThread().getName()+"Unregister success!!!, unRegistered taskId:"+taskId);
			}
			return true;
		}else {
			if (logger.isDebugEnabled()) {
				logger.debug(Thread.currentThread().getName()+"Unregister failed!!!, no such taskId:"+taskId);
			}
			return false;
		}
	}
	
	public synchronized List unRegisterByUser(String userId) {
		Assert.notNull(userId);
		List tobeRemovedKey = new ArrayList();
		for (Iterator iter = taskRegister.keySet().iterator(); iter.hasNext();) {
			String key = (String) iter.next();
			RegElement element = (RegElement) taskRegister.get(key);
			if(userId.equals(element.getLockUser())){
				tobeRemovedKey.add(key);
			}
		}
		for (Iterator iter = tobeRemovedKey.iterator(); iter.hasNext();) {
			String key = (String) iter.next();
			taskRegister.remove(key);
			if (logger.isDebugEnabled()) {
				logger.debug(Thread.currentThread().getName()+"Unregister success !!!, "+"by user:"+userId+" ;unRegistered taskId:"+key);
			}
		}
		return tobeRemovedKey;
	}
	
	public String getLockUser(String taskId) {
		Assert.notNull(taskId);
		RegElement element =(RegElement) taskRegister.get(taskId);
		if(element!=null) {
			return element.getLockUser();
		}else {
			return null;
		}
	}
	
	/**
	 * @param timeout
	 * @return
	 */
	public synchronized List unRegisterByTime(long timeout) {
		if(timeout<=0) {
			List list = new ArrayList(taskRegister.keySet());
			taskRegister.clear();
			if (logger.isDebugEnabled()) {
				logger.debug(Thread.currentThread().getName()+"Unregister all success !!!, "+"by timeout:"+timeout+" ms");
			}
			return list;
		}
		List tobeRemovedKey = new ArrayList();
		for (Iterator iter = taskRegister.keySet().iterator(); iter.hasNext();) {
			String key = (String) iter.next();
			RegElement element = (RegElement) taskRegister.get(key);
			long duration = (System.currentTimeMillis()-element.getLockTime());
			if(duration>=timeout)
				tobeRemovedKey.add(key);
		}
		for (Iterator iter = tobeRemovedKey.iterator(); iter.hasNext();) {
			String key = (String) iter.next();
			taskRegister.remove(key);
			if (logger.isDebugEnabled()) {
				logger.debug(Thread.currentThread().getName()+"Unregister success !!!, "+"by timeout:"+timeout+" ms ;unRegistered taskId:"+key);
			}
		}
		return tobeRemovedKey;
	}
	
	public synchronized void clear() {
		taskRegister.clear();
	}

	
	public static class RegElement{
		String taskType;
		String positionId;
		String lockUser;
		String status;
		String taskId;
		long lockTime;
		
		public long getLockTime() {
			return lockTime;
		}
		public String getLockUser() {
			return lockUser;
		}
		public String getPositionId() {
			return positionId;
		}
		public String getStatus() {
			return status;
		}
		public String getTaskId() {
			return taskId;
		}
		public String getTaskType() {
			return taskType;
		}
		public void setLockTime(long lockTime) {
			this.lockTime = lockTime;
		}
		public void setLockUser(String lockUser) {
			this.lockUser = lockUser;
		}
		public void setPositionId(String positionId) {
			this.positionId = positionId;
		}
		public void setStatus(String status) {
			this.status = status;
		}
		public void setTaskId(String taskId) {
			this.taskId = taskId;
		}
		public void setTaskType(String taskType) {
			this.taskType = taskType;
		}
	}
	
}
