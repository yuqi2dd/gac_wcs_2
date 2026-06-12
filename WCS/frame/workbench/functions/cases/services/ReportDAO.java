package workbench.functions.cases.services;

import workbench.core.ext.hibernate.EntityDao;
import workbench.entities.constants.CaseConstants;
import workbench.entities.generated.Message;
import workbench.functions.message.MessageManager;
import workbench.utils.DateUtils;

public class ReportDAO extends EntityDao  {
	private MessageManager messageManager=null;
	/**
	 * 
	 * Daily procedure
	 * 
	 */
	public boolean executeTotalTaskReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="TOTAL_TASK_REPORT_PC"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeCaseCategoryReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="CASE_CATEGORY_REPORT_PC"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeEverydayWorkStatReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="EVERYDAY_WORK_STAT_REPORT_PC"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeUserActionCategoryReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="USER_ACTIONCATEGORY_REPORT_PC"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeUserGroupActionCategoryReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="POS_ACTIONCATEGORY_REPORT_PC"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeUserGroupWorkStatReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="USER_GROUPWORKSTAT_REPORT_PC"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	/**
	 * 
	 * weekly procedure
	 * 
	 */
	public boolean executeCaseDevReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="CASE_DEV_REPORT_PC"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executePlacementCaseReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="PLACEMENT_CASE_STAT_WEEKLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executePlacementAgentReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="PLACEMENT_AGENT_STAT_WEEKLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	//////-------------------
	public boolean executeTotalTaskWeeklyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="TOTAL_TASK_REPORT_WEEKLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeUserGroupWorkStatWeeklyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="USER_GROUP_WORKSTAT_WEEKLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeUserActionCategoryWeeklyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="USER_ACTIONCATEGORY_WEEKLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executePlacementCaseStatWeeklyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="PLACEMENT_CASE_STAT_WEEKLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executePlacementAgentStatWeeklyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="PLACEMENT_AGENT_STAT_WEEKLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeEveryDayWorkStatWeeklyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="EVERYDAY_WORK_STAT_PC_WEEKLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeCaseDevWeeklyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="CASE_DEV_REPORT_WEEKLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeCaseCategoryWeeklyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="CASE_CATEGORY_REPORT_WEEKLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeUserGroupActionWeeklyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="POS_ACTIONCATEGORY_WEEKLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	/**
	 * 
	 * Monthly procedure
	 * 
	 */
	public boolean executePlacementCommissionByPositionReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="PLACEMENT_AGENT_COMM_POS_PC"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executePlacementCommissionByTaskTypeReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="PLACEMENT_AGENT_COMM_TYP_PC"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	//////-----------------
	public boolean executeCaseCategoryMonthlyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="CASE_CATEGORY_REPORT_MONTHLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeCaseDevMonthlyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="CASE_DEV_REPORT_MONTHLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeEveryDayWorkStatMonthlyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="EVERYDAY_WORK_STAT_PC_MONTHLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executePlacementAgentStatMonthlyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="PLACEMENT_AGENT_STAT_MONTHLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executePlacementCaseStatMonthlyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="PLACEMENT_CASE_STAT_MONTHLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeTotalTaskMonthlyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="TOTAL_TASK_REPORT_MONTHLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeUserActionCategoryMonthlyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="USER_ACTIONCATEGORY_MONTHLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeUserGroupWorkStatMonthlyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="USER_GROUP_WORKSTAT_MONTHLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	public boolean executeUserGroupActionMonthlyReportProc(Object[] parameters)
	{
		long a = System.currentTimeMillis();
		String procedureName="POS_ACTIONCATEGORY_MONTHLY"; //存储过程名称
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
			saveMessage(procedureName,e);
			return false;
		}
	}
	private void saveMessage(String procedureName,Exception ex)
	{
		// TODO Auto-generated method stub
		String contentId = Long.toString(System.currentTimeMillis());
		String title = procedureName+" batch procedure error!";
		String body = ex.getMessage();
		String consumerType = "user";
		Message message = new Message();
		/*message.setContentId(contentId);
		message.setTitle(title);
		message.setBody(body);
		message.setMtype(consumerType);*/
//		message.setConsumer("admin");
		//m.setCreateTime(new Timestamp(System.currentTimeMillis()));
		message.setCreateTime(DateUtils.getSysTimestamp());
//		message.setSender(CaseConstants.SENDER_SYSTEM);
//		getMessageManager().insertMessage(message);
	}
	/**
	 * @return Returns the messageManager.
	 */
	public MessageManager getMessageManager() {
		return messageManager;
	}
	/**
	 * @param messageManager The messageManager to set.
	 */
	public void setMessageManager(MessageManager messageManager) {
		this.messageManager = messageManager;
	}
}
