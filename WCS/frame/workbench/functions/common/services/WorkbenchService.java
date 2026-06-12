/*
 * Created on 2005¦~9¤ë30¤é
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.functions.common.services;

import java.util.HashSet;

import workbench.core.auth.AuthManager;
import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.security.ActionController;
import workbench.functions.security.AuthenticateException;
import workbench.functions.security.SessionManager;

/**
 * @author Administrator
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class WorkbenchService {


	private HashSet administratorSet = new HashSet();
	
	public  static WorkbenchService getInstance(){
		return (WorkbenchService)BeanLoader.getBean("workbenchService");
	}
  
    public String  login(String userName) {
        // TODO Auto-generated method stub

    	try {

			//workbench.setSessionid(SessionManager.createsession(userName));
    		AuthManager.addUserAuth(userName);

    		if(isAdminRole(userName))
				administratorSet.add(userName);
			else
				administratorSet.remove(userName);
			
			return SessionManager.generateSessionId(userName);
			
			
		} catch (AuthenticateException e) {
			// TODO Auto-generated catch block
			throw Exceptions.code("auth.authenticate_error" + e.getMessage());
		}
    }
    /*public String  login(String userName) {
        // TODO Auto-generated method stub

    	try {

			//workbench.setSessionid(SessionManager.createsession(userName));
			auth.addUserAuth(userName);
			return SessionManager.createsession(userName);
			
			
		} catch (AuthenticateException e) {
			// TODO Auto-generated catch block
			throw Exceptions.code("auth.authenticate_error" + e.getMessage());
		}
    }*/
    /* (non-Javadoc)
     * @see workbench.core.entities.interfaces.WorkbenchInterface#logout(workbench.core.entities.Workbench, java.lang.String)
     */
/*    public void logout(String userName,String sessionId) {
        // TODO Auto-generated method stub
    	SessionManager.deletesession(sessionId);
    	auth.removeUserAuth(userName);
    }*/
    
    public void logout(String userName,String sessionId) {
        // TODO Auto-generated method stub
    	//SessionManager.deletesession(sessionId);
    	AuthManager.removeUserAuth(userName);
    }

	private boolean isAdminRole(String userId) {
		SQL sql = SQL.begin().sql("select '1' from SM_USER_POSITION up, SM_ROLE_POSITION rp where rp.POSITION_ID = up.POSITION_ID ")
		.sql(" and rp.ROLE_ID = 'AD00000000' and up.USER_ID = ?",userId)
		       		.end();
		return JdbcTemplateEx.getInstance().exists(sql);
	}
	
    public boolean isAdministrator(String userId){
     if(administratorSet.contains(userId)){
    	 return true;
     }else if(isAdminRole(userId)){
    	 administratorSet.add(userId);
    	 return true;
     }
     return false;
  	
    }
  
	public boolean changePWD(String userID,String pwd)
	{

	    SQLMapService ss=(SQLMapService)BeanLoader.getBean("sqlMapService");
	    String strsql=ss.getSQLByName("updatePWD");
	    String[]paras=new String[2];
	    paras[0]=pwd;
	    paras[1]=userID;
		try
		 {
			int i=JdbcTemplateEx.getInstance().update(strsql,paras);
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
}
