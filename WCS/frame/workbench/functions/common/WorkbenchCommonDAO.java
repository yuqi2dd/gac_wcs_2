package workbench.functions.common;

import java.util.List;

import workbench.core.ext.hibernate.EntityDao;



public class WorkbenchCommonDAO extends EntityDao {
	
	public List executeQuery(String strSQL) 
	{
		return this.getJdbcTemplate().queryForList(strSQL);
	}
	public List executeQuery(String strSQL,Object[]paras) 
	{
		return this.getJdbcTemplate().queryForList(strSQL,paras);
	}
	public boolean executeUpdate(String strSQL) 
	{
		int i=this.getJdbcTemplate().update(strSQL);
		if(i>0)
		return true;
		else 
	    return false;
	}
}
