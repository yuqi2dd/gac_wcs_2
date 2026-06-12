package net.atos.wcs.taskstat.collector;

import java.util.Iterator;
import java.util.Map;

import net.atos.wcs.taskstat.AbstractTaskCountCollector;
import net.atos.wcs.taskstat.StatEntry;

public class PreAssignTempCollector extends AbstractTaskCountCollector{
	
	@Override
	public void getherAll() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void getherPartical() {
		// TODO Auto-generated method stub
		
	}
	
	public static PreAssignTempCollector copy(AbstractTaskCountCollector collector){
		PreAssignTempCollector preCollector = new PreAssignTempCollector();
		Map<String, StatEntry> cachedMap = collector.getCachedCountMap();
		for(Iterator<String> it=cachedMap.keySet().iterator();it.hasNext();){
			String key = it.next();
			StatEntry entry = cachedMap.get(key);
			
			StatEntry preEntry = new StatEntry();
			preEntry.setKey(entry.getKey());
			preEntry.setCount(entry.getCount());
			
			for(Iterator<String> it2=entry.getDetailMap().keySet().iterator();it2.hasNext();){
				String k = it2.next();
				preEntry.getDetailMap().put(k, entry.getDetailMap().get(k));
				
			}
			preCollector.cachedCountMap.put(key, preEntry);
		}
		
		return preCollector;
	}

}
