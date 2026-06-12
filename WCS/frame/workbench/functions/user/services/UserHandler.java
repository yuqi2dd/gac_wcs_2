package workbench.functions.user.services;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.security.EncryptPassWord;
import workbench.functions.user.helper.PositionHelper;

public class UserHandler extends EntityDao{


	public static UserHandler getInstance(){
		 if(BeanLoader.containsBean(UserAvailabilityHandler.class)){
				return (UserHandler)BeanLoader.getBean(UserHandler.class);
		   }else{
				return new UserHandler();
			}
		
	}
   public boolean changePWD(String userID,String pwd)
   {
	    String newPWD=EncryptPassWord.EncryptPwd(pwd,userID);
	    String sql="update sm_user set password='"+newPWD+"' where user_id='"+userID+"'";
		try
		 {
			int i=this.getJdbcTemplate().update(sql);
			if(i>0)
				return true;
		 }
		catch(Exception e)
		{
			e.printStackTrace();
			return false;
		}
	    return false;
   }
   public List findMyselfAndChildPositionsId(String userID)
	{
	 
		List paras=new ArrayList();		
		paras.add(userID);
		paras.add(userID);
		
		//CodeTableService service=(CodeTableService) this.getBean("codeTableService");
		
		List strList   =  new ArrayList();
		try{
			SQL sql=SQLMapService.getSQLClassByName("positionSet",paras);
			String sqlstr=SQL.SQLToString(sql);
			SQL newsql=new SQL(sqlstr);
			List arrayList=this.getJdbcTemplateEx().find(newsql);
			//List arrayList =  service.executeSQL(SQL.SQLToString(this.getSQL("positionSet",paras)));
			for(int i =0; i < arrayList.size();i++)	
			{
			  String[]  strArray =  (String[])arrayList.get(i);	  
			  strList.add(strArray[0]);	
			}
			
			return strList;
		
		}catch(Exception e)
		{
			e.printStackTrace();
			throw Exceptions.code("UserInfo.getMyselfAndPositionsId:error!");
		}
     
	    
	}
	 public static boolean checkUserPassword(String userId,String password)
	 {
	     
	     if(userId==null)
	    	 return false;
	   
	     SQL sql=SQL.begin().sql("select 1 from sm_user where user_id=? and password=?",
	    		 userId,EncryptPassWord.EncryptPwd(userId,password)).end();
	     return JdbcTemplateEx.getInstance().exists(sql);
//	     User user=(User)EntityManager.get(User.class,userId);
//	     return EncryptPassWord.EncryptPwd(userId,password).compareTo(user.getPassword())==0;
	}
	 
	public static boolean checkUserPosition(String userId,String positionId) {
		SQL sql=SQL.begin().sql("select 1 from sm_user_position ")
				.sql(" where user_id=?",userId)
				.sql(" and position_id=?",positionId)
				.end();
		return JdbcTemplateEx.getInstance().exists(sql);

	}
	
	public static boolean checkPwdToHistry(String userId,String password)
	{	
	    String  pwd=EncryptPassWord.EncryptPwd(userId,password);
	    System.out.println(pwd);
		if(userId==null)
			return false;
		SQL sql=SQL.begin().sql("select 1 from sm_user ")
				.sql(" where user_id=?",userId)
				.sql(" and ")
				.sql(" ( ")
				.sql("   (  (select h1.histrypwd1 from sm_user h1 where h1.user_id=?",userId)
				.sql("    	 )=?",pwd)
				.sql("   )or( (select h2.histrypwd2 from  sm_user h2 where h2.user_id=?",userId)
				.sql("      )=?",pwd)
				.sql("    )or((select h3.histrypwd3 from  sm_user h3 where h3.user_id=?",userId)
				.sql("      )=?",pwd)
				.sql("    ) )")
				.end();
		
		return JdbcTemplateEx.getInstance().exists(sql);
	}
	
	public List findAllSubUsers(String positionId, String userId) {
		Position position=(Position)EntityManager.get(Position.class,positionId);
		List children = PositionHelper.getInstance().getChildren(position);
		User user = (User) EntityManager.get(User.class, userId);
//		children.add(position);
		Set users = new HashSet();
		for (Iterator iterator = children.iterator(); iterator.hasNext();) {
			Position subPosition = (Position) iterator.next();
			users.addAll(subPosition.getUsers());
		}
		users.add(user);
		return new ArrayList(users);
	}

	////////////////////guiling 11.12.30
	
	//added by jayce 20120228 for TMF
	public String getAgentIdByUser(String userId){
		SQL sql = SQL.begin().sql("select agent_id as agentId from sm_user_agent where user_id=? ",userId).end();
		
		List rs = JdbcTemplateEx.getInstance().find(sql);
		if(rs == null || rs.size() ==0) {
			return null;
		}
		return (String) ((Map) rs.get(0)).get("agentId");
	}
	
	public String getDNIdByIp(String ipAddress){
		SQL sql = SQL.begin().sql("select PHONE_NUM as DNId from CT_PHONE_IP where IP_ADDRESS=? ",ipAddress).end();
		
		List rs = JdbcTemplateEx.getInstance().find(sql);
		if(rs == null || rs.size() ==0) {
			return null;
		}
		return (String) ((Map) rs.get(0)).get("DNId");
	}
}
