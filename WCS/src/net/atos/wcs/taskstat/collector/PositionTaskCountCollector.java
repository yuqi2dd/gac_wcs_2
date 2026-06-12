package net.atos.wcs.taskstat.collector;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.taskstat.AbstractTaskCountCollector;
import net.atos.wcs.taskstat.StatEntry;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;

public class PositionTaskCountCollector extends AbstractTaskCountCollector{

	public synchronized void getherAll() {
		clear();
		SQL sql = SQL.begin().sql("select position_id POSID,tt.task_category_id CATID,count(0) COUNT from th_ru_task tt, th_task_category cat where tt.task_category_id=cat.task_category_id and closed_time is null group by position_id,tt.task_category_id").end();
		List<?> list = JdbcTemplateEx.getInstance().find(sql);
		for(Iterator<?> it=list.iterator();it.hasNext();){
			Map mo = (Map)it.next();
			String positionId = (String)mo.get("POSID");
			String catId = (String)mo.get("CATID");
			Integer count = ((BigDecimal)mo.get("COUNT")).intValue();
			
			StatEntry entry = cachedCountMap.get(positionId);
			if(entry ==null){
				entry = new StatEntry();
				entry.setKey(positionId);
				cachedCountMap.put(positionId, entry);
			}
			entry.addCount(count);
			entry.getDetailMap().put(catId, count);
		}
	}

	public synchronized void getherPartical() {
		clear();
		SQL sql = SQL.begin().sql("select position_id POSID,tt.task_category_id CATID,count(0) COUNT from th_ru_task tt, th_task_category cat where tt.task_category_id=cat.task_category_id and cat.hangup_flag='Y'and closed_time is null group by position_id,tt.task_category_id").end();
		List<?> list = JdbcTemplateEx.getInstance().find(sql);
		for(Iterator<?> it=list.iterator();it.hasNext();){
			Map mo = (Map)it.next();
			String positionId = (String)mo.get("POSID");
			String catId = (String)mo.get("CATID");
			Integer count = ((BigDecimal)mo.get("COUNT")).intValue();
			
			StatEntry entry = cachedCountMap.get(positionId);
			if(entry ==null){
				entry = new StatEntry();
				entry.setKey(positionId);
				cachedCountMap.put(positionId, entry);
			}
			entry.addCount(count);
			entry.getDetailMap().put(catId, count);
		}
	}

}
