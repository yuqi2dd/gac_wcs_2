package workbench.functions.common.web;

import java.util.Calendar;
import java.util.Date;

import workbench.core.web.DaoWebAction;
import workbench.core.services.EntityManager;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.security.EncryptPassWord;
import workbench.utils.DateUtils;

public class ResetPwdWebAction extends DaoWebAction{
	public Object actSearchUser(){
		String userId = request("username").stringValue();
		if (userId == null || userId.length()<=0)
			throw Exceptions.code("username_is_null_with_caller:").param(ResetPwdWebAction.class);;
		User user = (User)EntityManager.get(User.class,userId);
		if (user == null)
			setTransientVar("userid",null);
		else setTransientVar("userid",userId);
		return finish();
	}
	
	public Object actResetPwd(){
		String userId = request("userid").stringValue();
		if (userId == null || userId.length()<=0)
			throw Exceptions.code("username_is_null_with_caller:").param(ResetPwdWebAction.class);
		User user = (User)EntityManager.get(User.class,userId);
		user.setPassword(EncryptPassWord.EncryptPwd(userId,userId));
		user.setPwdDteS(DateUtils.getSysDate());
		Calendar cale = Calendar.getInstance();
		cale.setTime(DateUtils.getSysDate());
		cale.add(Calendar.MONTH, 2);
		Date PwdDteE = cale.getTime();
		user.setPwdDteE(PwdDteE);
		setTransientVar("isreset", "Y");
		return finish();
	}
	
}
