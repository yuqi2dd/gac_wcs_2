/**AM
 * Created on 2005-11-09
 * 
 */
package workbench.functions.workingday.services;
/**
 * @author CN01417
 *
 */

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.entities.generated.Position;

import org.apache.commons.beanutils.ConvertUtils;

public class WorkingDayHandler extends EntityDao
{
/*
	private static WorkingDayHandler _instance=null;
	public static WorkingDayHandler getInstance()
	{
		if(_instance==null){
			_instance=(WorkingDayHandler)BeanLoader.getBean("WorkingDayUserHandler");
		}
		return _instance;
	}
	private String getOrgIdByUserId(String userId) 
	{
		
		Position position = (Position)EntityManager.get(Position.class,userId);
		return position.getOrgID();
	}
	
	private boolean validateWorkingDayUser(WorkingDayUser wdu) 
	{
		System.out.println("Validating...");
		String orgId = getOrgIdByUserId(wdu.getUserInfoName());
		WorkingDay wd =getWorkingDayByOrgId(orgId);
		
		wd.getStartTime();
		wd.getEndTime();
		if (wd.getFlag().equals("Y"))
		{
			
		}
		
		if (wdu.getStartTime().after(wdu.getEndTime()))
			return false;
		
		return true;
	}
	
	private List getWorkingDayListByOrgId(String orgId) {
		String sql = " select W.ID from CM_WORKINGDAY W "
				+ " where W.ORG_ID=? ";
		long a = System.currentTimeMillis();
		List list = getJdbcTemplate().queryForList(sql,
				new String[] { orgId });
		System.out.println("the execution time is:"
				+ (System.currentTimeMillis() - a));
		System.out.println(list);
		return list;
	}
	
	public String getWorkingDayIdByOrgId(String orgId)
	{
		List queryResult = this.getWorkingDayListByOrgId(orgId);
		Iterator iterator = queryResult.iterator();
		if (iterator.hasNext()) {
			Map map = (Map) iterator.next();
			return ConvertUtils.convert(map.get("ID"));
		}
		return null;
	}
	
	public WorkingDay getWorkingDayByOrgId(String orgId) 
	{
		String id = this.getWorkingDayIdByOrgId(orgId);
		if (id == null)
			return null;
		
		//BusinessModelManager bm = new BusinessModelManager();
		WorkingDay wd = (WorkingDay)EntityManager.get(WorkingDay.class, id);
		wd.getStartTime();
		wd.getEndTime();
		
		return wd;
	}
*/
	
}
