package workbench.functions.common.web;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import net.atos.wcs.entity.terminalUser.TerminalUser;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.common.services.WorkbenchService;
import workbench.functions.security.ActionController;
import workbench.functions.security.EncryptPassWord;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

public class LoginCheckHandler {
	static Log logger = LogFactory.getLog(LoginCheckHandler.class);
	private static Map wrongInputTimes = new HashMap();
	private static Integer loginState=null;
	public LoginCheckHandler() {
		super();
		// TODO Auto-generated constructor stub
	}
	public static Integer getLoginState() {
		if(loginState == null) {
			try {
				loginState = new Integer(Integer.parseInt(SysParamHandler.getInstance().getParamValue("LOGIN_CTL")));
			} catch (Exception e) {
				logger.error("No such parameter: LOGIN_CTL", e);
				loginState = new Integer(0);
			}
		}
		return loginState;
	}

	public static void setLoginState(Integer IloginState) {
		loginState = IloginState;
	}

	public String IsPwdCorrect(String userId,String pwd,User user,int times){
		if (EncryptPassWord.EncryptPwd(userId, pwd).compareTo(user.getPassword())!=0)
		{
			if (wrongInputTimes.get(userId)==null)
				wrongInputTimes.put(userId, new Integer(1));
			else{
				int i = ((Integer)wrongInputTimes.get(userId)).intValue();
				i++;
				wrongInputTimes.put(userId, new Integer(i));
				if(i>times){
					user.setHaltCode("Y");
		    		user.setHaltReason("30");
		    		user.setHaltDate(DateUtils.getSysDate());				
					return "pwdlock";
				}
			}
			return "incorrectpwd";
		}
		else{
			wrongInputTimes.remove(userId);
			return "correctpwd";
		}
	}
	
	public void WrongInputTimesClear(){
		wrongInputTimes.clear();
	}
	
	public String IsUserAvailable(User user){
		if (user==null){
    		return "nosuchuser";
    	}
    	if ("Y".equals(user.getHaltCode())){
    		if ("30".equals(user.getHaltReason()))
    			return "pwdlock";
    		else return "halt";
    	}
    	if(!DateUtils.isWorkTime(user.getLoginS().intValue(),user.getLoginE().intValue())){
    	    return "outoftime";
    	}
    	return "useravailable";
	}
	public void filterLogon(String objectName,String userId){
		if(getLoginState().intValue() == 0)
			doCheckJobStatus(objectName,userId);
		else if(getLoginState().intValue() < 0) {
			if(!WorkbenchService.getInstance().isAdministrator(userId))
				throw Exceptions.code("AdminForbidLogin").param(getLoginState());
		}
	}
	public void doCheckJobStatus(String objectName,String userId){
		String jobName = ActionController.getInstance().isJobRunning();
		if(jobName!=null)
			return;
		if(objectName != null && "LOGOUT".equals(objectName)) return;
		if(!WorkbenchService.getInstance().isAdministrator(userId)) throw Exceptions.code("JobIsRunning").param(jobName);
	}
	public String IsPwdExpired(User user){
		if (user.getPwdDteE().before(DateUtils.getSysDate())){
    		return "invalidpwd";
    	}
    	return "validpwd";
	}
	
	public int IsPwdtoChange(User user){
		Date expiry = user.getPwdDteE();
    	return LoginWebAction.dateDiff(expiry,DateUtils.getSysDate());
	}
	public TerminalUser IsBindingUser(String userId, String uuid) {
		SQL sql= SQL.begin().sql(" from TerminalUser t where t.isValid = 'Y' and user_id = ? and terminal_id = ? ",userId,uuid).end();
		 
		Object u = HibernateTemplateEx.getInstance().findOneByHql(sql);
		 
		 return  u == null? null:(TerminalUser) u;
	}

	/**
	 * 用户登录日志查询
	 * @param userId
	 * @param clientIp
	 * @param loginState
	 * @param loginTime1
	 * @param loginTime2
	 * @return
	 */
	public SQL getViewList(String userId, String clientIp,
						   String loginState, String loginTime1, String loginTime2) {
		SqlBuilder sql = SQL.begin().sql("select o from LogonHis o where 1>0 ");
		if(!StringUtils.isNullOrEmpty(userId)){
			sql.sql(" and o.userId = ? ",userId);
		}
		if(!StringUtils.isNullOrEmpty(clientIp)){
			sql.sql(" and o.clientIp = ? " ,clientIp);
		}
//		if(!StringUtils.isNullOrEmpty(loginState)){
//			sql.sql(" and o.loginState = ? " ,loginState);
//		}
		if(!StringUtils.isNullOrEmpty(loginTime1)){
			sql.sql(" and to_char(o.loginTime,'YYYY-MM-DD HH24:mi:SS') >= ? " ,loginTime1);
		}
		if(!StringUtils.isNullOrEmpty(loginTime2)){
			sql.sql(" and to_char(o.loginTime,'YYYY-MM-DD HH24:mi:SS') <= ? " ,loginTime2);
		}
		sql.sql(" order by o.loginTime desc");
		return sql.end();
	}
}
