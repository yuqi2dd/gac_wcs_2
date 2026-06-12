package workbench.functions.workingday.services;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;

/**
 * 获取工作日管理与员工状态/员工工作日状态相关信息的辅助类
 *
 */
public class WorkingDayUserInfoHandler extends EntityDao{

	private static WorkingDayUserInfoHandler _instance=null;
	public static WorkingDayUserInfoHandler getInstance()
	{
		if(_instance==null){
			_instance=(WorkingDayUserInfoHandler)BeanLoader.getBean("WorkingDayUserInfoHandler");
		}
		return _instance;
	}
	

	/**
	 * 查询某天的不可用操作员列表
	 * @param day
	 * @return list -unavailable users list
	 */
	public List getUnAvailableUsers(Date day)
	{
		Calendar cal = Calendar.getInstance();
		cal.setTime(day);
		cal.set(Calendar.HOUR_OF_DAY,0);
		cal.set(Calendar.MINUTE,0);
		cal.set(Calendar.SECOND,0);
		cal.set(Calendar.MILLISECOND, 0);
		Timestamp startTime = new Timestamp(cal.getTimeInMillis());
		cal.add(Calendar.DAY_OF_YEAR,1);
		Timestamp endTime = new Timestamp(cal.getTimeInMillis() - 1);
		return getUnAvailableUsers(startTime, endTime);		
	}
	
	/**
	 * 查询某天的可用操作员列表
	 * @param day
	 * @return list -unavailable users list
	 */
	public List getAvailableUsers(Date day)
	{
		Calendar cal = Calendar.getInstance();
		cal.setTime(day);
		cal.set(Calendar.HOUR_OF_DAY,0);

		cal.set(Calendar.MINUTE,0);
		cal.set(Calendar.SECOND,0);
		cal.set(Calendar.MILLISECOND, 0);
		Timestamp startTime = new Timestamp(cal.getTimeInMillis());
		cal.add(Calendar.DAY_OF_YEAR,1);
		Timestamp endTime = new Timestamp(cal.getTimeInMillis() - 1);
		return getAvailableUsers(startTime, endTime);		
	}
	
	private String getOrgId(String userId){
		SQL sql = SQL.begin().sql("SELECT U.ORG_ID, SM_USERINFO U ")
							 .sql("WHERE U.USER_ID = ?", userId)
							 .end();

		Map m = getJdbcTemplateEx().findFirst(sql);
		if (m == null)
			return null;

		return m.get("ORG_ID").toString();
	}
	
	/**
	 * 判断某操作员在某个时间段中是否可用
	 * @param userId
	 * @param startTime
	 * @param endTime
	 * @return true/false
	 */
	public boolean isAvailable(String userId, Timestamp startTime, Timestamp endTime)
	{
		String orgId = getOrgId(userId);
		SQL sql = SQL.begin().sql("SELECT USER_ID FROM CM_WORKINGDAY_USER ")
							 .sql("WHERE FLAG=?", "N")
							 .sql(" AND STARTTIME<=?", startTime)
							 .sql(" AND ENDTIME>=?)", endTime)
							 .end();
		List l = getJdbcTemplateEx().find(sql);
		if (l.size() > 0)
			return true;
		else
		{
			sql = SQL.begin().sql("SELECT USER_ID FROM CM_WORKINGDAY ")
							 .sql("WHERE FLAG=?", "N")
							 .sql(" AND ORG_ID=?", orgId)
			 				 .sql(" AND STARTTIME<=?", startTime)
			 				 .sql(" AND ENDTIME>=?)", endTime)
			 				 .end();
			l = getJdbcTemplateEx().find(sql);
			if (l.size() > 0) 
				return true;
		}
		return false;
	}
	
	
	/**
	 * 查询某时间范围内的不可用操作员列表
	 * @param startTime
	 * @param endTime
	 * @return list
	 */
	public List getUnAvailableUsers(Timestamp startTime, Timestamp endTime)
	{
		SQL sql = WorkingDaySqls.allNotWorkingUser(startTime,endTime);
		return getJdbcTemplate().findScalar(sql);
	}
	
	/**
	 * 查询某时间范围内的可用操作员列表
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	public List getAvailableUsers(Timestamp startTime, Timestamp endTime)
	{
		SQL sql = WorkingDaySqls.allWorkingUser(startTime,endTime);
		return getJdbcTemplate().findScalar(sql);
	}


}
