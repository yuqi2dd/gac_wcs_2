/**
 * Created on 2007-8-6
 * Copyright Atos Origin. All rights reserved.
 *
 */
package workbench.functions.task.cache;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * DOCUMENT ME!
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a> 2007-8-6
 */
public class TaskQueue{
	private boolean fetching=false;
	private long updateTime;
//	ArrayList queue = new ArrayList();
//	Map queueMap= new HashMap();
	private Set queue= new LinkedHashSet();
	public synchronized boolean addAll(Collection collection) {
		return queue.addAll(collection);
	}
	
	public synchronized String getFrontTaskId() {
		if(queue.size()>0) {
			String taskId = (String) queue.iterator().next();
			queue.remove(taskId);
			return taskId;
		}
		return null;
	}
	
	public synchronized boolean remove(String taskId) {
		if(queue.size()>0) {
			return queue.remove(taskId);
		}
		return false;
	}
	
	public synchronized boolean add(String taskId) {
		return queue.add(taskId);
	}
	
	public synchronized void clear() {
		queue.clear();
	}
	
	public synchronized int size() {
		return queue.size();
	}
	
	public synchronized boolean isFetching() {
		return fetching;
	}
	
	public synchronized void setFetching(boolean fetching) {
		this.fetching = fetching;
	}
	
	public long getUpdateTime() {
		return updateTime;
	}
	
	public void setUpdateTime(long updateTime) {
		this.updateTime = updateTime;
	}
}

