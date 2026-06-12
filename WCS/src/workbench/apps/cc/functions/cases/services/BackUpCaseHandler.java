package workbench.apps.cc.functions.cases.services;

import java.sql.Date;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;
import workbench.utils.DateUtils;

public class BackUpCaseHandler extends EntityDao {


    /**
	 * 
	 */
	private static final long serialVersionUID = -4419321322804653067L;
	public static BackUpCaseHandler getInstance(){
    	if(BeanLoader.containsBean(BackUpCaseHandler.class))
    		return (BackUpCaseHandler)BeanLoader.getBean(BackUpCaseHandler.class);
    	else
    		return new BackUpCaseHandler();
    }
	//backupCaseInfos(String contentID, String actionID)
	/*
	 * parameters:new String[]{contentID,actionID}
	 */
	public void backupCaseInfos(Object[] parameters) throws Exception
	{
		long a = System.currentTimeMillis();
		String procedureName="savetohistory"; //存储过程名称
		String paras="(?,?)";                 //参数个数
		
			getJdbcTemplate().update("{call "+procedureName+paras+"}", parameters);//调用存储过程
			System.out.println("namedquery:"+(System.currentTimeMillis()-a));	
	}
	public void backupCaseInfos1(Object[] parameters)throws Exception
	{
		long a = System.currentTimeMillis();
		String procedureName=CCaseConstants.PROC_SAVE_TO_HISTORY; //存储过程名称
//		String paras="(?)";                 //参数个数
		
			this.getJdbcTemplate().callProc(procedureName,parameters);
			//getJdbcTemplate().update("{call "+procedureName+paras+"}", parameters);//调用存储过程
			System.out.println("namedquery:"+(System.currentTimeMillis()-a));
	}
//	/*
//	 * parameters:null
//	 */
//	public boolean countKPI(Object[] parameters) 
//	{
//		//long a = System.currentTimeMillis();
//		String procedureName=CCaseConstants.PROC_COUNTKPI; //存储过程名称
//		//String paras="(?)";                 //参数个数
//		try
//		{
//			this.getJdbcTemplateEx().callProc(procedureName,null);
//			//getJdbcTemplate().update("{call "+procedureName+paras+"}", parameters);//调用存储过程
//			//System.out.println("namedquery:"+(System.currentTimeMillis()-a));
//			return true;
//		}
//		catch(Exception e)
//		{
//			e.printStackTrace();
//			return false;
//		}
//	}
	/*
	 * parameters:null
	 */
	public boolean kpiDataClear(Object[] parameters)
	{
		//long a = System.currentTimeMillis();
		String procedureName=CCaseConstants.PROC_KPI_DAILY_SUMMARY_CLEAR; //存储过程名称

		try
		{
			this.getJdbcTemplateEx().callProc(procedureName,parameters);
			//getJdbcTemplate().update("{call "+procedureName+paras+"}", parameters);//调用存储过程
			//System.out.println("namedquery:"+(System.currentTimeMillis()-a));
			return true;
		}
		catch(Exception e)
		{
			e.printStackTrace();
			return false;
		}
	}
	
	/*
	 * parameters:null
	 */
	public boolean runKPIReport(Object[] parameters) 
	{
		//long a = System.currentTimeMillis();
		String procedureName=CCaseConstants.PROC_RUN_KPIREPORT; //存储过程名称
		//String paras="(?)";                 //参数个数
		try
		{
			this.getJdbcTemplateEx().callProc(procedureName,parameters);
			//getJdbcTemplate().update("{call "+procedureName+paras+"}", parameters);//调用存储过程
			//System.out.println("namedquery:"+(System.currentTimeMillis()-a));
			return true;
		}
		catch(Exception e)
		{
			e.printStackTrace();
			return false;
		}
	}
	/*
	 * parameters:null
	 */
	public boolean runKPIReportDataClear(Object[] parameters) 
	{
		//long a = System.currentTimeMillis();
		String procedureName=CCaseConstants.PROC_RUN_KPIREPORT; //存储过程名称
		//String paras="(?)";                 //参数个数
		try
		{
			this.getJdbcTemplateEx().callProc(procedureName,parameters);
			//getJdbcTemplate().update("{call "+procedureName+paras+"}", parameters);//调用存储过程
			//System.out.println("namedquery:"+(System.currentTimeMillis()-a));
			return true;
		}
		catch(Exception e)
		{
			e.printStackTrace();
			return false;
		}
	}
	/*
	 * parameters:null
	 */
	public boolean runProc(String procedureName,Object[] parameters)  throws Exception
	{
		
			this.getJdbcTemplateEx().callProc(procedureName,parameters);
		
	        return true;
	}
}
