package workbench.core.auth;

import java.util.HashSet;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Set;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;

public class AuthManager {
	/*
	 * Key:userId, value:model list
	 */
	private static Map authCache = new Hashtable();
	
	public static synchronized void addUserAuth(String userId){
		SQL sql = SQL.begin().sql("select model_key from sm_model where model_id in ")
		  .sql("(select model_id from sm_role_model where role_id in")
		     .sql("(select role_id from sm_role_position where position_id in")
		       .sql("(select position_id from sm_user_position where user_id=?)))",userId)
		       		.end();
		
		List list = JdbcTemplateEx.getInstance().findScalar(sql);
		Set perspectives = new HashSet(list);
		authCache.put(userId, perspectives);
	}
	
	public static synchronized void removeUserAuth(String userId){
		authCache.remove(userId);
	}
	
	public static boolean checkAuth(String userId,String operateKey){
		if(!authCache.containsKey(userId))
			throw Exceptions.code("auth.err_invalid_user").param(userId);
		//String perspectiveName=object2Perspective(objectName);
	    Set user_access=(Set)authCache.get(userId);

	    return user_access.contains(operateKey);
	}
}
