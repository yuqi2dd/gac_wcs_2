package workbench.functions.cases.services;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.criterion.DetachedCriteria;

import workbench.core.ext.hibernate.EntityDao;

public class CaseDAO extends EntityDao  {

	public List find(String entityClassName, DetachedCriteria criteria) {
		// TODO
		List results = new ArrayList();
		List objs = getHibernateTemplate().findByCriteria(criteria);
		for (int i = 0; i < objs.size(); i++)
		{}
		return results;
	}
	public boolean backupCaseInfos(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="savetohistory"; //存储过程名称
		String paras="(?,?)";                 //参数个数
		try
		{
			getJdbcTemplate().update("{call "+procedureName+paras+"}", parameters);//调用存储过程
			System.out.println("namedquery:"+(System.currentTimeMillis()-a));
			return true;
		}
		catch(Exception e)
		{
			e.printStackTrace();
			return false;
		}
		
		
	}
	public boolean backupCaseInfos1(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="savetohistory"; //存储过程名称
		String paras="(?)";                 //参数个数
		try
		{
			this.getJdbcTemplate().callProc(procedureName,null);
			//getJdbcTemplate().update("{call "+procedureName+paras+"}", parameters);//调用存储过程
			System.out.println("namedquery:"+(System.currentTimeMillis()-a));
			return true;
		}
		catch(Exception e)
		{
			e.printStackTrace();
			return false;
		}
	}
	public boolean countKPI(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="countKPI"; //存储过程名称
		//String paras="(?)";                 //参数个数
		try
		{
			this.getJdbcTemplate().callProc(procedureName,null);
			//getJdbcTemplate().update("{call "+procedureName+paras+"}", parameters);//调用存储过程
			System.out.println("namedquery:"+(System.currentTimeMillis()-a));
			return true;
		}
		catch(Exception e)
		{
			e.printStackTrace();
			return false;
		}
	}
}
