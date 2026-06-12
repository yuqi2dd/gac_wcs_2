/**AM
 * Created on 2005-11-09
 * 
 */
package workbench.functions.workingday.services;
/**
 * @author CN01417
 *
 */

import java.sql.Timestamp;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;

import org.apache.commons.beanutils.ConvertUtils;

public class WorkingDayUserHandler extends EntityDao
{
/*
	public static WorkingDayUserHandler _instance=null;
	public static WorkingDayUserHandler getInstance()
	{
		if(_instance==null){
			_instance=(WorkingDayUserHandler)BeanLoader.getBean("WorkingDayUserHandler");
		}
		return _instance;
	}
	
	private List getWorkingDayUserListByUserName(String userName) {
		String sql = " select W.ID from CM_WORKINGDAY_USER W "
				+ " where W.USER_NAME=? ";
		long a = System.currentTimeMillis();
		List list = getJdbcTemplate().queryForList(sql,
				new String[] { userName });
		System.out.println("the execution time is:"
				+ (System.currentTimeMillis() - a));
		System.out.println(list);
		return list;
	}
	
	public String getWorkingDayUserIdByUserName(String userName)
	{
		List queryResult = this.getWorkingDayUserListByUserName(userName);
		Iterator iterator = queryResult.iterator();
		if (iterator.hasNext()) {
			Map map = (Map) iterator.next();
			return ConvertUtils.convert(map.get("ID"));
		}
		return null;
	}
	

	
	public WorkingDayUser getWorkingDayUserByUserName(String userId) 
	{
		WorkingDayUser wdu = (WorkingDayUser)EntityManager.get(WorkingDayUser.class, userId);
		
		return wdu;
	}
	
	public List getCasesByUserName(String userName) {
		this.getSession().flush();
		String sql = "Select * from cm_case_user where USER_NAME=?";
		long a = System.currentTimeMillis();
		List list = getJdbcTemplate().queryForList(sql, new Object[]{userName});
		logger.debug("list:"+list.size());
		logger.debug("find by jdbc:"+(System.currentTimeMillis()-a));
		return list;
	}
	
	//for zhang jie to call
	public List getUnAvailableUsers(Date day)
	{
		return null;
	}
	
	private String getOrgId(String userId){
		SQL sql = SQL.begin().sql("SELECT U.ORG_ID, SM_USERINFO U ")
							 .sql("WHERE AND U.USER_ID = ?", userId)
							 .end();

		Map m = getJdbcTemplateEx().findFirst(sql);
		if (m == null)
			return null;

		return m.get("ORG_ID").toString();
	}
	
	public boolean isAvailable(String userId, Timestamp startTime, Timestamp endTime)
	{
		String orgId = getOrgId(userId);
		SQL sql = SQL.begin().sql("SELECT USER_ID FROM CM_WORKINGDAY_USER ")
							 .sql("WHERE FLAG=?", "N")
							 .sql(" AND STARTTIME<=?", startTime)
							 .sql(" AND ENDTIME>=?)", endTime)
							 .end();
		List l =getJdbcTemplateEx().find(sql);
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
	
	public List getUnAvailableUsers(Timestamp startTime, Timestamp endTime)
	{
		SQL sql = SQL.begin().sql("SELECT USER_ID FROM CM_WORKINGDAY_USER ")
							 .sql("WHERE FLAG=?", "N")
							 .sql(" AND STARTTIME<=?", startTime)
							 .sql(" AND ENDTIME>=?)", endTime)
							 .end();
		List l = getJdbcTemplateEx().find(sql);
		if (l.size() > 0)
			return l;
		else
		{
			sql = SQL.begin().sql("SELECT USER_ID FROM CM_WORKINGDAY ")
							 .sql("WHERE FLAG=?", "N")
			 				 .sql(" AND STARTTIME<=?", startTime)
			 				 .sql(" AND ENDTIME>=?)", endTime)
			 				 .end();
			l = getJdbcTemplateEx().find(sql);
			return l;
		}
	}
	
	public List getCasesByUserId(String userId) {
		this.getSession().flush();
		String sql = "Select * from CM_CASE_USER where USER_ID=?";
		long a = System.currentTimeMillis();
		List list = getJdbcTemplate().queryForList(sql, new Object[]{userId});
		logger.debug("list:"+list.size());
		logger.debug("find by jdbc:"+(System.currentTimeMillis()-a));
		return list;
	}
	
	public List getCasesByOrgId(String orgId) {
		this.getSession().flush();
		String sql = "Select * from V_CM_WORKINGDAY_USER_ORG where ORG_ID=?";
		long a = System.currentTimeMillis();
		List list = getJdbcTemplate().queryForList(sql, new Object[]{orgId});
		logger.debug("list:"+list.size());
		logger.debug("find by jdbc:"+(System.currentTimeMillis()-a));
		return list;
	}
*/	
}
