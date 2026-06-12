package workbench.functions.common.web;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpSession;

import net.sf.ehcache.Element;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.web.WebContext;
import workbench.entities.generated.LogonHis;
import workbench.functions.user.LogonHsHandler;
import workbench.utils.DateUtils;

/**
 * @author Zhang Chaoyang
 * 
 * TODO To change the template for this generated type comment go to Window -
 * Preferences - Java - Code Style - Code Templates
 */
public class LogoutWebAction extends WebContext {
	Log logger = LogFactory.getLog(getClass());
	private String targetPage = "index.jsp";

	public String getTargetPage() {
		return targetPage;
	}

	public void setTargetPage(String targetPage) {
		this.targetPage = targetPage;
	}

	private void updateLogonHS(String logoutType, String userId) {
		LogonHis lh = (LogonHis) getHttpSession().getAttribute("logonhis");
		LogonHsHandler log = LogonHsHandler.getInstance();
		lh = log.findLogonHsByUserId(userId, DateUtils.getSysDate());
		if (lh != null) {
			lh.setLogoutTime(DateUtils.getSysTimestamp());
			lh.setLogoutType(logoutType);
			log.updateLogonHs(lh);
		}
		

		Map loginUserMap = new HashMap();
		if(LoginWebAction.getLoginMapCache().isKeyInCache("USERLOGINFO")){
			loginUserMap = (Map) LoginWebAction.getLoginMapCache().get("USERLOGINFO").getValue();
			if(loginUserMap.containsKey(userId)){
				loginUserMap.remove(userId);
				Element obj = new Element("USERLOGINFO",loginUserMap);
				LoginWebAction.getLoginMapCache().put(obj);
			}
		}
		
//		
//		if (LoginWebAction.getLoginMapCache().get(userId) != null) {
//			LoginWebAction.getLoginMapCache().remove(userId);
//			
//		}
	}

	private void removeAttr() {
		try {
			HttpSession htps = getHttpSession();
			htps.removeAttribute("lockTaskId");
			htps.removeAttribute("sessionid");
			htps.removeAttribute("username");
			htps.removeAttribute("perspective");
			htps.removeAttribute("logonhis");
			htps.invalidate();
		} catch (Exception e) {
			logger.error("session is invalid");
		}
	}

	public Object actLogOut() {
		String logonId = request("lockuser").stringValue();
		//非正常退出
		if (getHttpSession().getAttribute("sessionid") == null) {
			if (logoutAfterKick()) { //被踢出时退出系统
				return success();
			} else { //超时退出系统
				updateLogonHS("20",logonId);
				removeAttr();
				return success();
			}
		}
		//正常退出
		updateLogonHS("10",logonId);
		String userId = getLoginUserId();
		logout(userId);
		removeAttr();
		/*
		 * 设定重新登录页面为新框架下的重登录页面 ../relogin.jsp 等不再跳转到目标页面，而是返回成功退出，接着输出上述页面
		 * 注释掉原有的//return forward(getTargetPage()); 曹宇，2008-11-28
		 */
		setTargetPage("../index.jsp");
		return success();
	}
	
	//如果用户是被踢出，LOGOUT_TYPE已修改为30，点击“退出系统”时不再修改LOGOUT_TYPE
	private boolean logoutAfterKick() {
		LogonHis his = (LogonHis)getHttpSession().getAttribute("logonhis");
		if (his == null) {
			return false;
		}
		LogonHsHandler log = LogonHsHandler.getInstance();
		his = log.findLogonHisBySessionId(his.getSessionId());
		if (his != null && "30".equals(his.getLogoutType())) {
			removeAttr();
			return true;
		}
		return false;
	}
	
	private void logout(String userId) {
		LoginWebAction.loginOrLogout(userId, false);
	}

	private String getLoginUserId() {
		String userId = (String) getHttpSession().getAttribute("username");
		if (userId == null) {
			return this.request("lockuser").stringValue();
		}
		return userId;
	}


}
