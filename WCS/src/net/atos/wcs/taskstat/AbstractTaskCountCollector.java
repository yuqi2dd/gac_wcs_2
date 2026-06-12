package net.atos.wcs.taskstat;

import java.util.HashMap;
import java.util.Map;

import net.atos.wcs.task.assign.AssignResult;

public abstract class AbstractTaskCountCollector {
	public volatile Map<String,StatEntry> cachedCountMap = new HashMap<String, StatEntry>();

	public abstract void getherAll();
	public abstract void getherPartical();
	
	public synchronized void clear() {
		this.cachedCountMap.clear();
	}
	
	public StatEntry getStatEntry(String key){
		return cachedCountMap.get(key);
	}

	public synchronized void add(String key, String categoryId) {
		if(key == null)
			return;
		StatEntry entry = cachedCountMap.get(key);
		if(entry == null){
			entry = new StatEntry();
			entry.setKey(key);
			cachedCountMap.put(key, entry);
		}
		entry.addCount(1);
		Map<String, Integer> catMap = entry.getDetailMap();
		Integer c = catMap.get(categoryId);
		if(c == null)
			c= 0;
		catMap.put(categoryId,c + 1);
		
	}

	public synchronized void minus(String key, String categoryId) {
		
		StatEntry entry = cachedCountMap.get(key);
		if(entry != null){
			entry.minusCount(1);
			Map<String, Integer> catMap = entry.getDetailMap();
			Integer c = catMap.get(categoryId);
			if(c != null){
				Integer ii = catMap.get(categoryId) - 1;
				if(ii <0)
					ii = 0;
				catMap.put(categoryId,ii);
			}
			
		}
	}
	public Map<String, StatEntry> getCachedCountMap() {
		return cachedCountMap;
	}

}
