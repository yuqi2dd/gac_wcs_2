package net.atos.wcs.taskstat;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.CommonUtils;

import com.atos.batch.ApplicationInstance;

import org.apache.log4j.Logger;
import workbench.core.services.BeanLoader;


public class TaskDataStatManager {
	static Logger logger = Logger.getLogger(TaskDataStatManager.class);
	protected List<AbstractTaskCountCollector> taskStats;
	
	static Object obj = new Object();
	static TaskDataStatManager instance;
	
	public static TaskDataStatManager getInstance(){
			synchronized (obj) {
				if(instance==null){
				if (CommonUtils.isWebApp()) {
					instance = (TaskDataStatManager) BeanLoader
							.getBean(TaskDataStatManager.class);
				} else {
					instance = (TaskDataStatManager) ApplicationInstance.ctx
							.getBean("taskDataStatManager");
				}
				}
			}
		
		return instance;
	}
	
	public void initial(){
		this.getherAll();
	}
	public void getherAll(){
		for(Iterator<AbstractTaskCountCollector> it=taskStats.iterator();it.hasNext();){
			it.next().getherAll();
		}
	}
	
	public void getherPartical(){
		for(Iterator<AbstractTaskCountCollector> it=taskStats.iterator();it.hasNext();){
			it.next().getherPartical();
		}
	}
	
	public void clear(){
		for(Iterator<AbstractTaskCountCollector> it=taskStats.iterator();it.hasNext();){
			it.next().clear();
		}
	}
	
	public AbstractTaskCountCollector getCollector(Class clazz){
		for(Iterator<AbstractTaskCountCollector> it=taskStats.iterator();it.hasNext();){
			AbstractTaskCountCollector collector = it.next();
			if(collector.getClass().getName().equals(clazz.getName())){
				return collector;
			}
		}
		return null;
	}
	
	public List<AbstractTaskCountCollector> getTaskStats() {
		return taskStats;
	}

	public void setTaskStats(List<AbstractTaskCountCollector> taskStats) {
		this.taskStats = taskStats;
	}
	
	public void print(){
		logger.info("==============");
		for(Iterator<AbstractTaskCountCollector> it=taskStats.iterator();it.hasNext();){
			AbstractTaskCountCollector collector = it.next();
			logger.info(collector.getClass().getName());
			Map<String, StatEntry> m = collector.getCachedCountMap();
			
			for(Iterator<StatEntry> it2=m.values().iterator();it2.hasNext();){
				StatEntry entry = it2.next();
				logger.info("\t------"+entry.getKey() + "\t\t" + entry.getCount());
//				logger.info("\tDetails");
				Map<String, Integer> m2 = entry.getDetailMap();
				for(Iterator<String> it3 = m2.keySet().iterator();it3.hasNext();){
					String k = it3.next();
					logger.info("\t\t"+k +"\t" + m2.get(k));
				}
			}
		}
	}
	
}
