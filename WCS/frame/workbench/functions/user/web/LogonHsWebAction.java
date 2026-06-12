package workbench.functions.user.web;


import java.util.HashMap;
import java.util.Map;

import workbench.core.web.DaoWebAction;
import workbench.entities.generated.LogonHis;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.common.web.LoginWebAction;
import workbench.functions.security.SessionManager;
import workbench.functions.user.LogonHsHandler;
import workbench.functions.user.services.UserHandler;
import workbench.utils.DateUtils;
/**
 * @author OuYang Tao
 *
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class LogonHsWebAction extends DaoWebAction {
	public Object actPreUnlock(){
		String operatorId=request("operator").stringValue();
		String password=request("password").stringValue();
		if (!UserHandler.checkUserPassword(operatorId,password)){
            setTransientVar("reason","incorrectpwd");
    		return success();
    	}
    	
		String userId=request("userId").stringValue();
		if(userId!=null){
			
			Map loginUserMap = new HashMap();
			if(LoginWebAction.getLoginMapCache().isKeyInCache("USERLOGINFO")){
				loginUserMap = (Map) LoginWebAction.getLoginMapCache().get("USERLOGINFO").getValue();
			}
			
			
		  if(loginUserMap.containsKey(userId)){
			  LogonHis lhs=LogonHsHandler.getInstance().findLogonHsByUserId(userId,DateUtils.getSysDate());
			  setTransientVar("logonHis",lhs);
		  }
		}
		return success();
	}
	public Object actUnlock(){
		String userId=request("userId").stringValue();
		if(userId==null){
			throw Exceptions.code("userId_is_null");
		}
		Map loginUserMap = new HashMap();
		if(LoginWebAction.getLoginMapCache().isKeyInCache("USERLOGINFO")){
			loginUserMap = (Map) LoginWebAction.getLoginMapCache().get("USERLOGINFO").getValue();
		}
		if(loginUserMap.containsKey(userId)){
			LoginWebAction.loginOrLogout(userId,false);
//			SessionManager.deleteSession(userId);
			
		}
		setTransientVar("result","Y");
		return success();
	}
}
