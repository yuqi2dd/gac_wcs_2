package workbench.functions.workflow.quali;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.entities.constants.WfConstantsImpl;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.common.BaseDAO;
import workbench.functions.common.WorkbenchCommonDAO;
import workbench.utils.DateUtils;

public class QualificationManagement extends BaseDAO{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 5517488920330529688L;
	protected WorkbenchCommonDAO workbenchCommonDAO = null;
	//private static Map map=new HashMap();
	public QualificationManagement(){
		
	}
	
	
	public boolean isPermitted(String userId, String actionTypeId)
	{
	   String userMLId=EnumLoader.getInstance().loadByName("userName").getItemValue(userId,"mlId");
	   if(userMLId==null)
		   return false;
	   String actMLId=EnumLoader.getInstance().loadByName("actionType").getItemValue(actionTypeId,"mlId");
	   
	   if(actMLId==null)
		   return true;
	   
	   return Integer.parseInt(userMLId)<=Integer.parseInt(actMLId);
//		SQL sql = SQL.begin().sql("SELECT ML_ID FROM SM_USER ")
//							 .sql("WHERE USER_ID=?", userId)
//							 .end();
//		String umlCode = (String)getJdbcTemplate().findFirst(sql).get("ML_ID");
//		//boolean this.getJdbcTemplate().exists(sql);
//	
//		if (!getJdbcTemplate().exists(sql))
//			return false;
//		
//		sql = SQL.begin().sql("SELECT * FROM CT_ACTION_MANAGEMENT_LEVEL ")
//						 .sql("WHERE ACTION_TYPE_ID=?", actionTypeId)
//						 .end();
//		String amlCode = (String)getJdbcTemplate().findFirst(sql).get("ML_ID");
//		
//		if (amlCode == null)
//			return false;
//		
//		return Integer.parseInt(umlCode.trim()) <= Integer.parseInt(amlCode.trim());
	}
	
	/*
	public String getPermissibleUserId(String actionTypeId)
	{
		System.out.println("actionTypeId=" + actionTypeId);
		System.out.println("SELECT USER_ID FROM V_CT_USER_QUALIFICATION WHERE ACTION_TYPE_ID = " + actionTypeId); 
		SQL sql = SQL.begin().sql("SELECT USER_ID FROM V_CT_USER_QUALIFICATION ")
        					 .sql("WHERE ACTION_TYPE_ID = ?", actionTypeId)
                     .end();
		try{
			return getJdbcTemplate().findFirst(sql).get("USER_ID").toString();
		}catch(Exception e){
			e.printStackTrace();
			throw Exceptions.source(e);
		}
	}
	*/
	
	public String getApprovalUserId(String positionId, String userId)
	{
		SQL sql = SQL.begin().sql("SELECT USER_ID FROM SM_USER_POSITION ")
		 					 .sql("WHERE POSITION_ID IN (SELECT POSITION_ID FROM SM_POSITION_TASK_TYPE WHERE TASK_TYPE_ID=?)", positionId)
		 					 .sql(" AND USER_ID <> ?", userId)
		 					 .end();
		try{
			return getJdbcTemplate().findFirst(sql).get("USER_ID").toString();
		}catch(Exception e){
			e.printStackTrace();
			throw Exceptions.source(e);
		}
	}
	
	private String getUserML(String userId){
		SQL sql = SQL.begin().sql("SELECT ML_ID FROM SM_USERINFO ")
							 .sql("WHERE USER_ID=?", userId)
		 					 .end();
		try{
			return getJdbcTemplate().findFirst(sql).get("ML_ID").toString();
		}catch(Exception e){
			e.printStackTrace();
			throw Exceptions.source(e);
		}
	}
	
	public Object[] getApprovalUserIds(String taskTypeId, String userId)
	{
		String mlCode = getUserML(userId);
		SQL sql = SQL.begin().sql("SELECT USER_ID FROM SM_USER_POSITION ")
		 					 .sql("WHERE POSITION_ID IN (SELECT POSITION_ID FROM SM_POSITION_TASK_TYPE WHERE TASK_TYPE_ID=?)", taskTypeId)
							 .sql(" AND USER_ID IN (SELECT USER_ID FROM SM_USER_POSITION WHERE POSITION_ID IN (SELECT POSITION_ID FROM SM_POSITION_TASK_CATEGORY WHERE TASK_CATEGORY_ID=?)", 
									 WfConstantsImpl.getInstance().getTaskCategoryCaseApprove())
							 .sql(" AND USER_ID IN (SELECT USER_ID FROM SM_USERINFO WHERE ML_ID<?))", mlCode)
							 .end();
		try{
			return getJdbcTemplate().findScalar(sql).toArray();
		}catch(Exception e){
			e.printStackTrace();
			throw Exceptions.source(e);
		}
	}
	
	public String getManagerId(String taskTypeId, String userId)
	{
		
		SQL sql = SQL.begin().sql("SELECT USER_ID FROM SM_USERINFO WHERE USER_ID IN (SELECT USER_ID FROM SM_USER_POSITION ")
							 .sql("WHERE POSITION_ID IN (SELECT POSITION_ID FROM SM_POSITION_TASK_TYPE WHERE TASK_TYPE_ID=?))", taskTypeId)
							 .sql( "AND ML_ID < (SELECT ML_ID FROM SM_USERINFO WHERE USER_ID=?)", userId)
							 .sql(" AND USER_ID IN (SELECT USER_ID FROM SM_USER_POSITION WHERE POSITION_ID IN (SELECT POSITION_ID FROM SM_POSITION_TASK_CATEGORY WHERE TASK_CATEGORY_ID=?))", WfConstantsImpl.getInstance().getTaskCategoryCaseApprove())
							 .sql(" ORDER BY ML_ID")
							 .end();
		
		/*
		SQL sql = SQL.begin().sql("SELECT USER_ID FROM SM_USERINFO WHERE USER_ID IN (SELECT USER_ID FROM SM_USER_POSITION ")
		 					 .sql("WHERE POSITION_ID IN (SELECT POSITION_ID FROM SM_POSITION_TASK_CATEGORY WHERE TASK_CATEGORY_ID=?))", taskCategoryId)
		 					 .sql( "AND ML_ID < (SELECT ML_ID FROM SM_USERINFO WHERE USER_ID=?)", userId)
		 					 .sql(" AND USER_ID IN (SELECT USER_ID FROM SM_USER_POSITION WHERE POSITION_ID IN (SELECT POSITION_ID FROM SM_POSITION_TASK_CATEGORY WHERE TASK_CATEGORY_ID=?))", ApsConstants.TASK_CATEGORY_APPROVE)
		 					 .sql(" ORDER BY ML_ID")
		 					 .end();

		*/
		
		try{
			if (getJdbcTemplate().exists(sql))
				return (String)getJdbcTemplate().findFirst(sql).get("USER_ID");
		}catch(Exception e){
			e.printStackTrace();
			throw Exceptions.source(e);
		}
		return null;
	}
	
	public List getApprovalUsers(String taskTypeId, String userId)
	{
		String managerId = getManagerId(taskTypeId, userId);
		Object[] userIds = getApprovalUserIds(taskTypeId, userId);
		
		List userList = new ArrayList();
		User userInfo = null;
		for (int i=0; i<userIds.length; i++)
		{
			//UserService us = (UserService) WorkbenchContextLoaderServlet
			//		.getBean("userInfoService");
			try {
				userInfo = (User) EntityManager.get(User.class, userIds[i].toString());
			} catch (Exception e) {
				// TODO: handle exception
			}
			if ((managerId != null) && (userInfo.getUserId().equals(managerId)))
				userList.add(0, userInfo);  //将上级主管放在首位
			else
				userList.add(userInfo);
		}
		return userList;
	}
	
	/*
	public List getAvailableActions(String userId, Task taskId)
	{
		SQL sql = SQL.begin().sql("SELECT USER_ID FROM V_CT_USER_QUALIFICATION ")
		 					 .sql("WHERE ACTION_TYPE_ID = ?", actionTypeId)
		 					 .end();
		try{
			return getJdbcTemplate().findFirst(sql).toString();
		}catch(Exception e){
			e.printStackTrace();
			throw Exceptions.source(e);
		}
		return null;
	}
	*/
	
	private String getObjAuthRecordNumber(){
		SQL sql = SQL.begin().sql("select max(ID)+1 MAX_NUMBER from CM_OBJ_AUTH")
							 .end();
		try{
			if (getJdbcTemplate().findFirst(sql).get("MAX_NUMBER") != null){
				return getJdbcTemplate().findFirst(sql).get("MAX_NUMBER").toString();
			}
		}catch(Exception e){
			e.printStackTrace();
			throw Exceptions.source(e);
		}
		return "1";
	}
	public void insertIntoObjAuth(String userId, String objType, String objId,
								String operation, String description, Timestamp createTime, Timestamp expireTime){
		String id = getObjAuthRecordNumber();
		SQL sql = SQL.begin().sql("INSERT INTO CM_OBJ_AUTH(ID, USER_ID, OBJ_TYPE, OBJ_ID, OPERATION, DESCRIPTION, CREATE_TIME, EXPIRE_TIME) ")
							 .sql(" VALUES (?,", id)
							 .sql("?,", userId)
							 .sql("?,", objType)
							 .sql("?,", objId)
							 .sql("?,", operation)
							 .sql("?,", description)
							 .sql("?,", createTime)
							 .sql("?)", expireTime)
							 .end();
		try{
			getJdbcTemplate().update(sql);
		}catch(Exception e){
			e.printStackTrace();
			throw Exceptions.source(e);
		}
	}
	public boolean isObjAuthPermitted(String userId, String caseId, String operation){
		SQL sql = SQL.begin().sql("SELECT * FROM CM_OBJ_AUTH ")
							 .sql(" WHERE USER_ID=?", userId)
							 .sql(" AND OBJ_ID=?", caseId)
							 .sql(" AND OPERATION=?", operation)
		 					 .end();
		 try{
			 return getJdbcTemplate().exists(sql);
		 }catch(Exception e){
			 e.printStackTrace();
			 throw Exceptions.source(e);
		 }
	}
	
	public static void toBeDel(String[] args){
		System.out.println("BEGIN");
		//new QualificationManagement().insertIntoObjAuth("admin", "objType", "objId", 
		//		"operation", "description", new Timestamp(System.currentTimeMillis()), 
		//		new Timestamp(System.currentTimeMillis()));该为通用方法取系统时间
		new QualificationManagement().insertIntoObjAuth("admin", "objType", "objId", 
				"operation", "description", DateUtils.getSysTimestamp(), 
				DateUtils.getSysTimestamp());
		System.out.println("END");
	}
	
}
