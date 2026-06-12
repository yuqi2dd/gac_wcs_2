package net.atos.wcs.taskstat.collector;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.taskstat.AbstractTaskCountCollector;
import net.atos.wcs.taskstat.StatEntry;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;

public class UserTaskCountCollector extends AbstractTaskCountCollector{

	public synchronized void getherAll() {
		clear();
		SQL sql = SQL.begin().sql("select user_id USERID,tt.task_category_id CATID,count(0) COUNT from th_ru_task tt, th_task_category cat where tt.task_category_id=cat.task_category_id and closed_time is null and user_id is not null group by user_id,tt.task_category_id").end();
		List<?> list = JdbcTemplateEx.getInstance().find(sql);
		for(Iterator<?> it=list.iterator();it.hasNext();){
			Map mo = (Map)it.next();
			String userId = (String)mo.get("USERID");
			String catId = (String)mo.get("CATID");
			Integer count = ((BigDecimal)mo.get("COUNT")).intValue();
			
			StatEntry entry = cachedCountMap.get(userId);
			if(entry ==null){
				entry = new StatEntry();
				entry.setKey(userId);
				cachedCountMap.put(userId, entry);
			}
			entry.addCount(count);
			entry.getDetailMap().put(catId, count);
		}
	}

	public synchronized void getherPartical() {
		clear();
		SQL sql = SQL.begin().sql("select user_id USERID,tt.task_category_id CATID,count(0) COUNT from th_ru_task tt, th_task_category cat where tt.task_category_id=cat.task_category_id and cat.hangup_flag='Y' and closed_time is null and user_id is not null group by user_id,tt.task_category_id").end();
		List<?> list = JdbcTemplateEx.getInstance().find(sql);
		for(Iterator<?> it=list.iterator();it.hasNext();){
			Map mo = (Map)it.next();
			String userId = (String)mo.get("USERID");
			String catId = (String)mo.get("CATID");
			Integer count = ((BigDecimal)mo.get("COUNT")).intValue();
			
			StatEntry entry = cachedCountMap.get(userId);
			if(entry ==null){
				entry = new StatEntry();
				entry.setKey(userId);
				cachedCountMap.put(userId, entry);
			}
			entry.addCount(count);
			entry.getDetailMap().put(catId, count);
		}
	}

}
