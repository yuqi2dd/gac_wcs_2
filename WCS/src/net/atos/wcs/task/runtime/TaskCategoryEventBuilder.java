package net.atos.wcs.task.runtime;

import java.util.Map;

public class TaskCategoryEventBuilder {
	private Map<String, ITaskCategoryEvent> eventMap;

	public Map<String, ITaskCategoryEvent> getEventMap() {
		return eventMap;
	}

	public void setEventMap(Map<String, ITaskCategoryEvent> eventMap) {
		this.eventMap = eventMap;
	}
	
	public ITaskCategoryEvent getEvent(String key){
		return eventMap.get(key);
	}
}
