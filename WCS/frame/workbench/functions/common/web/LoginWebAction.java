package workbench.functions.common.web;

import net.atos.wcs.app.common.utils.AESUtil;
import net.atos.wcs.app.common.utils.BaiduHttpApiUtil;
import net.atos.wcs.app.operation.service.TrackHandler;
import net.atos.wcs.app.operation.web.CfvMonitorJob;
import net.atos.wcs.task.TaskConstant;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheException;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;
import workbench.apps.css.entities.generated.UserAgent;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.constants.ParamConstants;
import workbench.entities.generated.*;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.common.services.WorkbenchService;
import workbench.functions.quartznew.JobTaskControlHandler;
import workbench.functions.security.EncryptPassWord;
import workbench.functions.security.SessionManager;
import workbench.functions.sys.SysParamHandler;
import workbench.functions.user.services.PositionHandler;
import workbench.utils.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author Zhang Chaoyang
 * 
 * TODO To change the template for this generated type comment go to Window -
 * Preferences - Java - Code Style - Code Templates
 */
public class LoginWebAction extends DaoWebAction implements java.io.Serializable{
//	private static Map loginMap = new HashMap();
	
	private static CacheManager m ;
	private static Cache loginMapCache;
	
	Log logger = LogFactory.getLog(getClass());
	// private String reason;
	// private static int inputtimes;
	protected LoginCheckHandler lch = new LoginCheckHandler();
	protected int PWD_HALT_TIMES = 3;
	protected int PWD_CHANGE_DAYS = 7;
	/*
	 * 修改private String RELOGIN_PAGE = "relogin.jsp";
	 * 成为private String RELOGIN_PAGE = "../relogin.jsp";
	 * 使用新制作的relogin.jsp页面。
	 * 在actLogon中所有的重新登录都统一采用RELOGIN_PAGE
	 * 曹宇, 2008-11-28
	 * */
	private String RELOGIN_PAGE = "relogin.jsp";

	/**
	 * 当用户点击登录按钮时判断用户是否已经登录了系统
	 * 
	 * @author:gaojing
	 * @throws CacheException 
	 * @throws IllegalStateException 
	 * @date:Dec 3, 2008
	 * @return：Y:已登录，N：未登录
	 * @funcionDescription:
	 */
	public Object actCheckUser() throws IllegalStateException, CacheException {
		String ret = "";
		String userId = request("userId").stringValue();
//		String todayStr = (String) loginMap.get(userId);
		Map loginUserMap = new HashMap();
		String todayStr = null;
		if(loginMapCache.isKeyInCache("USERLOGINFO")){
			loginUserMap = (Map) loginMapCache.get("USERLOGINFO").getValue();
			todayStr = (String)loginUserMap.get(userId);
		}
		
		
		Date today = DateUtils.getSysDate();
		String todayStr1 = DateFormatUtils.format(today, "yyyyMMdd");
		// 判断此用户当天是否登录过
		if (todayStr != null && todayStr.compareTo(todayStr1) == 0) {
			ret = "Y";
		}else{//gaojing 2008-12-31
			ret="N";
		}
		//added language property
		String language=request("language").stripedStringValue();
		getHttpSession().setAttribute("language", language);
		//end
		setTransientVar("isYes", ret);
		return success();
	}
	private boolean checkInput(String validatedValue){
		if(validatedValue.length() < 1 || validatedValue.length() > 18){
			return false;
		}
		if (!validatedValue.matches("^[a-zA-Z_0-9]+$")) {
			return false;
		}
		return true;
	}
	private boolean checkManagerAccount(String userId){
		String requestHost = getRequest().getHeader("host");
		String innerHost = TaskConstant.props.getProperty("INNER_WHITE_LIST");
		List<String> whiteList = Arrays.asList(innerHost.split(","));
		if(!whiteList.contains(requestHost)){
			String managerAccounts = SysParamHandler.getInstance().getParamValue(ParamConstants.SYS_PARAM_MANAGER_ACCOUNT);
			List<String> accountList = Arrays.asList(managerAccounts.split(","));
			if(accountList.contains(userId)){
				return false;
			}
		}

		return true;
	}
	public Object actQuietLogon() throws Exception{
		HttpSession session = this.getHttpSession();
		HttpServletRequest request = this.getRequest();
		String vildCodeFlag = (String)getHttpSession().getAttribute("vildCodeFlag");
		String requestId = (String)getHttpSession().getAttribute("requestId");

		// 会话失效		修复【会话标志固定攻击】漏洞
		session.invalidate();
		// 会话重建
		session=request.getSession(true);
		/*if(session != null){
			Enumeration<String> keys = session.getAttributeNames();
			for(;keys.hasMoreElements();){
				String k = keys.nextElement();
				if(!"requestId".equals(k) && !"vildCodeFlag".equals(k)){//短信验证码及其开关值不能清空
					session.removeAttribute(k);
				}
			}
		}*/
		getHttpSession().setAttribute("requestId", requestId);
		String actionResult="success";
		String actionMessage="OK";
		String actionType = request("actionType").stripedStringValue();
		
		User user=null;
		String id="";

		String userId = request("username").stripedStringValue();
		String password = request("password").stripedStringValue();
		String token = request("verificationCode").stripedStringValue();
		try{
			userId = AESUtil.decryptLogin(userId);
			password = AESUtil.decryptLogin(password);
		}catch(Exception e){
			e.printStackTrace();
			throw e;
		}
		
		if (actionType.equalsIgnoreCase("checkUserIn")) {
			
			String ret = "N";
			userId = request("userId").stringValue();
//			String todayStr = (String) loginMap.get(userId);
			
			Map loginUserMap = new HashMap();
			String todayStr = null;
			if(loginMapCache.isKeyInCache("USERLOGINFO")){
				loginUserMap = (Map) loginMapCache.get("USERLOGINFO").getValue();
				todayStr = (String)loginUserMap.get(userId);
			}
			
			Date today = DateUtils.getSysDate();
			String todayStr1 = DateFormatUtils.format(today, "yyyyMMdd");
			// 判断此用户当天是否登录过
			if (todayStr != null && todayStr.compareTo(todayStr1) == 0) {
				ret = "Y";
			}
			//setTransientVar("isYes", ret);	
			actionResult=ret;
			
		} else if(actionType.equalsIgnoreCase("CheckUserOut")){
			
		} else if(actionType.equalsIgnoreCase("doLogin")){
			
			if (userId==null || password==null) {
				setTransientVar("actionResult", "failure");
				setTransientVar("actionType", actionType);
				setTransientVar("actionMessage", "UserOrPWDEmtry");
				this.saveFailLogonHis(userId, "41");
				return success();
			}
			if(!checkInput(userId)){
				setTransientVar("actionResult", "failure");
				setTransientVar("actionType", actionType);
				setTransientVar("actionMessage", "inputErrorPlsCheck");
				this.saveFailLogonHis(userId, "42");
				return success();
			}
			if(!checkManagerAccount(userId)){
				setTransientVar("actionResult", "failure");
				setTransientVar("actionType", actionType);
				setTransientVar("actionMessage", "inputErrorPlsCheck");
				this.saveFailLogonHis(userId, "49");
				return success();
			}
		
			user = (User) EntityManager.get(User.class, userId);
			//Add by jayce 2010-9-6登陆时，解锁该用户所加锁的所有案件
			//taskLockAndFetchHandler.unRegisterByUser(userId);
			//TaskLockHandler.getInstance().unLockAllTaskByUserId(userId);
			
			id = (String) getHttpSession().getAttribute("username");	
			String userAvailable = lch.IsUserAvailable(user);
			if (userAvailable.compareTo("useravailable") != 0) {
				setTransientVar("actionResult", "failure");
				setTransientVar("actionType", actionType);
				setTransientVar("actionMessage", userAvailable);
				/**
				 * 判断用户是否有效。 返回值：pwdlock 密码被锁定 halt：暂停 outoftime：非x作时间
				 */
				if("nosuchuser".equals(userAvailable)){
					this.saveFailLogonHis(userId, "43");
					setTransientVar("actionMessage", "accountAndPwError");
				}else if("pwdlock".equals(userAvailable)){
					this.saveFailLogonHis(userId, "44");
				}else if("halt".equals(userAvailable)){
					this.saveFailLogonHis(userId, "45");
				}else if("outoftime".equals(userAvailable)){
					this.saveFailLogonHis(userId, "46");
				}
				return success();
			}
			String pwdExpired = lch.IsPwdExpired(user);
			if (pwdExpired.compareTo("validpwd") != 0) {

				setTransientVar("actionResult", "failure");
				setTransientVar("actionType", actionType);
				setTransientVar("actionMessage", "pwdExpired");		
				/**
				 * judge whether password expired 判断密码是否超期
				 */
				this.saveFailLogonHis(userId, "47");
				return success();
			}			
			String pwdCorrect = lch.IsPwdCorrect(userId, password, user,PWD_HALT_TIMES);
			if (pwdCorrect.compareTo("correctpwd") != 0) {

				setTransientVar("actionResult", "failure");
				setTransientVar("actionType", actionType);
				setTransientVar("actionMessage", pwdCorrect);		
				/**
				 * 判断密码是否正确。
				 * 如果输入的密码错误次数>5次则将用户Halt.设置RM_USER表中haltcode=Y,reason=30,haltdate=当前系统时间
				 */
				if("pwdlock".equals(pwdCorrect)){
					this.saveFailLogonHis(userId, "44");
				}else if("incorrectpwd".equals(pwdCorrect)){
					this.saveFailLogonHis(userId, "48");
					setTransientVar("actionMessage", "accountAndPwError");
				}
				return success();
			}

			//进行短信码验证
			if("Y".equals(vildCodeFlag) && !vildToken(actionType,userId,token)){
				return success();
			}
			
			/**
			 * 判断密码是否到了需要修改时间
			 */
			int pwdChange = lch.IsPwdtoChange(user);
			SQL sql=SQL.begin().sql("select count(*) from sm_user_password s where user_id=?",userId).end();
			int hisPsCount= JdbcTemplateEx.getInstance().findInt(sql);
			if (pwdChange <= PWD_CHANGE_DAYS || hisPsCount<=1) {//临近过期或新用户登录，都需要修改密码
				setTransientVar("days", new Integer(pwdChange));
				setTransientVar("reason", "noticePsd");
				setTransientVar("actionType", actionType);
				actionResult="noticePsd";
				actionMessage="noticePsd";
				// return forward(RELOGIN_PAGE);
			}
			/**
			 * 判断用户是否已登录,如果已经登录则将原登录用户踢出系统，调用kickOutUser GaoJing 2008-11-02
			 * 
			 */
			if (!loginOrLogout(userId, true)) {
				setTransientVar("reason", "Logined");
				kickOutUser(userId);
			}
			WorkbenchService ws = WorkbenchService.getInstance();
			/**
			 * 获得sessionid(用户名＋时间（到秒）)
			 */
			//added language property
			String language=request("language").stripedStringValue();
			getHttpSession().setAttribute("language", language);			
			//end
			String sessionid = ws.login(userId);
			getHttpSession().setAttribute("sessionid", sessionid);
			getHttpSession().setAttribute("username", userId);
			getHttpSession().setAttribute("userLocalName", user.getUserNameCn());
			user.setLstLoginTime(DateUtils.getSysTimestamp());
			try {
				LogonHis lh = new LogonHis();
				lh.setLoginTime(DateUtils.getSysTimestamp());
				lh.setSessionId(sessionid);
				lh.setClientIp(getRequest().getRemoteAddr());
				lh.setUserId(userId);
				EntityManager.getInstance().save(lh);
				getHttpSession().setAttribute("logonhis", lh);
			} catch (Exception e) {
				logger.error("record_hs_error" + userId);
			}
		}else{
			
			
		}
		//设置当前登录岗位
		List positions =PositionHandler.getInstance().findPositionsByUser(getUserId());
		//如果当前登录用户没有配置岗位,则提示该用户没有设置任何岗位
		if(positions == null || positions.size() == 0){
			setTransientVar("actionResult", "failure");
			setTransientVar("actionType", actionType);
			setTransientVar("actionMessage", "UserNoPosition");
			return success();
		}
		
		if(!validatePosition(positions)){
			return forward("index.jsp");
		}
		
		Position currPosition = (Position)positions.get(0);
		getHttpSession().setAttribute("positionId", currPosition.getPositionId());
		
		setTransientVar("actionResult", actionResult);
		setTransientVar("actionType", actionType);
		setTransientVar("actionMessage", actionMessage);
		//获取员工座席
		/*String hql = "SELECT agentId  FROM UserAgent where userId = ?";
		SQL sql = SQL.begin().sql(hql, userId).end();
		List txList = HibernateTemplateEx.getInstance().findByHQL(sql);
		String userAgentId = null;
		if(txList!= null && txList.size() > 0){
			userAgentId = (String) txList.get(0);
		}*/
		SQL sql = SQL.begin().sql(" from UserAgent ua where ua.userId = ?",userId).end();
		UserAgent ua = (UserAgent) HibernateTemplateEx.getInstance().findOneByHql(sql);
		if(ua != null){
			String ccbarToken = SysParamHandler.getInstance().getParamValue(ParamConstants.SYS_PARAM_CCBAR_TOKEN);
			ccbarToken = EncryptPassWord.EncryptPwd("",ccbarToken);
			getHttpSession().setAttribute("userAgentId",ua.getAgentId());
			getHttpSession().setAttribute("ccbarToken",ccbarToken);
			getHttpSession().setAttribute("phoneNum",ua.getPhoneNum());
		}else{
			getHttpSession().setAttribute("userAgentId",null);
		}
		//从配置文件中读取电话条初始化参数
		getHttpSession().setAttribute("host",TaskConstant.props.getProperty("HOST"));
		getHttpSession().setAttribute("entId",TaskConstant.props.getProperty("ENT_ID"));
		getHttpSession().setAttribute("loginKey",TaskConstant.props.getProperty("LOGIN_KEY"));
		getHttpSession().setAttribute("productId",TaskConstant.props.getProperty("PODUCT_ID"));

//		this.testGetdistance();
		return success();
	}

	private void testGetdistance(){
		//wusj 测试app里程计算
		String ak = (String) TrackHandler.getInstance().getValidValue(CfvMonitorJob.BAIDU_AK);// 百度鹰眼ak
		String service_id = (String) TrackHandler.getInstance().getValidValue(CfvMonitorJob.BAIDU_SERVICE_ID);// 百度鹰眼service_id
		//正式参数
		ak="tvZcl9kQfmqZXfPBgEFxYz1SMNc7gm7I";
		service_id = "126614";
		String url = "https://yingyan.baidu.com/api/v3/track/getdistance";

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		try{
		String entity_name = "jianghongjia";
		long start_time = sdf.parse("2024-07-09 11:00:00").getTime()/1000;
		long end_time = sdf.parse("2024-07-09 12:59:00").getTime()/1000;
		String params = "?ak=" + ak + "&service_id=" + service_id
				+ "&entity_name=" + entity_name + "&start_time="
				+ start_time + "&end_time=" + end_time+"&is_processed=1&process_option=denoise=1,radius_threshold=20,need_mapmatch=1,transport_mode=driving&supplement_mode=driving&mcode=com.gsafc.wcs.new";
			// 通过查询百度鹰眼API,查询用户的历史轨迹
			String jsonString = BaiduHttpApiUtil.loadJson(url + params);

			Map jsonMap = BaiduHttpApiUtil.toMap(jsonString);
			if(jsonMap.get("status").equals("0")){
				double distance = Double.valueOf((String) jsonMap
						.get("distance") == null ? "0" : (String) jsonMap
						.get("distance"));
				logger.error("距离="+distance);
			}else{
				logger.error("用户"+entity_name+",开始时间："+start_time+",结束时间："+end_time+"距离计算失败："+jsonString);
			}
		}catch(Exception e){
			logger.error("距离计算失败："+e.getMessage(), e);
		}
	}


	public Object actLogOn() throws CacheException {
		String userId = request("userId").stripedStringValue();

		String password = request("password").stripedStringValue();
		User user = (User) EntityManager.get(User.class, userId);
		getHttpSession().setAttribute("username", userId);

		String id = (String) getHttpSession().getAttribute("username");

		/*
		 * if (!IsUserAvailable(user)){ setTransientVar("reason",reason); return
		 * forward("relogin.jsp"); }
		 */
		/**
		 * 判断用户是否有效。 返回值：pwdlock 密码被锁定 halt：暂停 outoftime：非工作时间
		 */
		String userAvailable = lch.IsUserAvailable(user);
		if (userAvailable.compareTo("useravailable") != 0) {
			setTransientVar("reason", userAvailable);
			//return forward(RELOGIN_PAGE);
			return redirect("relogin.jsp");
			
		}
		/*
		 * if (!IsPwdAvailable(user)){
		 * setTransientVar("username",user.getUserId()); return
		 * forward("relogin.jsp"); }
		 */
		/**
		 * judge whether password expired 判断密码是否超期
		 */
		String pwdExpired = lch.IsPwdExpired(user);
		if (pwdExpired.compareTo("validpwd") != 0) {
			setTransientVar("reason", pwdExpired);
			setTransientVar("username", user.getUserId());
			//return forward(RELOGIN_PAGE);
			return redirect("relogin.jsp");
		}
		/*
		 * if (!IsPwdCorrect(user,userId,password)){
		 * setTransientVar("reason",reason);
		 * 
		 * if (inputtimes>5){ user.setHaltCode("Y"); user.setHaltReason("30");
		 * user.setHaltDate(DateUtils.getSysDate());
		 * setTransientVar("reason","pwdlock"); } return forward("relogin.jsp"); }
		 */
		/**
		 * 判断密码是否正确。
		 * 如果输入的密码错误次数>5次则将用户Halt.设置RM_USER表中haltcode=Y,reason=30,haltdate=当前系统时间
		 */
		String pwdCorrect = lch.IsPwdCorrect(userId, password, user,
				PWD_HALT_TIMES);
		if (pwdCorrect.compareTo("correctpwd") != 0) {
			setTransientVar("reason", pwdCorrect);
			return redirect("relogin.jsp");
		}
		/*
		 * if (IsPwdtoChange(user)<=7){ setTransientVar("days",new
		 * Integer(IsPwdtoChange(user)).toString());
		 * setTransientVar("reason","noticePsd"); }
		 */
		/**
		 * 判断密码是否到了需要修改时间
		 */
		int pwdChange = lch.IsPwdtoChange(user);
		if (pwdChange <= PWD_CHANGE_DAYS) {
			setTransientVar("days", new Integer(pwdChange));
			setTransientVar("reason", "noticePsd");
			// return forward(RELOGIN_PAGE);
		}
		/**
		 * 判断用户是否已登录,如果已经登录则将原登录用户踢出系统，调用kickOutUser GaoJing 2008-11-02
		 * 
		 */
		if (!loginOrLogout(userId, true)) {
			setTransientVar("reason", "Logined");
			kickOutUser(userId);
			// LogonHs
			// lhs=LogonHsHandler.getInstance().findLogonHsByUserId(userId,DateUtils.getSysDate());
			// setTransientVar("IP",lhs.getClientIp());
			// setTransientVar("loginTime:",lhs.getLoginTime());
			// return forward("relogin.jsp");
		}
		WorkbenchService ws = WorkbenchService.getInstance();
		/**
		 * 获得sessionid(用户名＋时间（到秒）)
		 */
		String sessionid = ws.login(userId);
		getHttpSession().setAttribute("sessionid", sessionid);
		getHttpSession().setAttribute("username", userId);
		user.setLstLoginTime(DateUtils.getSysTimestamp());
		try {
			LogonHis lh = new LogonHis();
			lh.setLoginTime(DateUtils.getSysTimestamp());
			lh.setSessionId(sessionid);
			lh.setClientIp(getRequest().getRemoteAddr());
			lh.setUserId(userId);
			EntityManager.getInstance().save(lh);
			getHttpSession().setAttribute("logonhis", lh);
		} catch (Exception e) {
			logger.error("record_hs_error" + userId);
		}

		// log.addLogonHs(lh);
		/*替换返回成重定向到home页面
		 * 曹宇，2008-12-4
		 * 
		 * */
    	//return success();
    	return redirect("home.jsp?objectName=Home&objectEvent=Home");

	}

	/**
	 * 如果用户已登录，则设置前一个登录记录的退出时间。
	 * 
	 * @author:CN02150
	 * @date:Dec 3, 2008
	 * @param userId
	 * @funcionDescription:
	 */
	public void kickOutUser(String userId) {
		Object[] objs = null;
		// 获取最后一次登录的Sessionid
		String hql = "SELECT sessionId  FROM LogonHis where userId=? and  logoutTime is null and logoutType is null";
		SQL sql = SQL.begin().sql(hql, userId).end();
		List txList = HibernateTemplateEx.getInstance().findByHQL(sql);
		if (txList.size() > 0) {
			for (Iterator iter = txList.iterator(); iter.hasNext();) {
				String sessionId = (String) iter.next();
				// 修改表SM_LOGON_HIS中登录记录的状态。
				updateLogonHs(sessionId);
			}
		}
	}

	/**
	 * 设置SM_LOGON_HIS表中的退出时间，退出类型 30：被踢出
	 * 
	 * @author:CN02150
	 * @date:Dec 3, 2008
	 * @param sessionId
	 * @return
	 * @funcionDescription:
	 */
	public int updateLogonHs(String sessionId) {
		SQL hql = SQL
				.begin()
				.sql(
						"update LogonHis  set logoutTime=?,logoutType='30' where sessionId=?",
						DateUtils.getSysTimestamp(), sessionId).end();
		return HibernateTemplateEx.getInstance().executeUpdate(hql);
	}

	public static int dateDiff(Date d1, Date d2) {
		int i = (int) ((d1.getTime() - d2.getTime()) / 86400000);
		return i;
	}

	public Object actGetReason() {
		String reason = request("reason").stringValue();
		String days = request("days").stringValue();
		setTransientVar("days", days);
		setTransientVar("reason", reason);
		return success();
	}

	public synchronized static boolean unlockAllUserExcept(List list) throws CacheException, IllegalStateException, IOException {
		Date today = DateUtils.getSysDate();
		String todayStr = DateFormatUtils.format(today, "yyyyMMdd");
		Map map = new HashMap();
		Map loginMap = new HashMap();
		
		//分布式缓存改造，初始化分布式缓存，
//		 m = CacheManager.create();
//		 loginMapCache = m.getCache("LoginWebAction.loginMap");


		if(loginMapCache.isKeyInCache("USERLOGINFO")){
			loginMap = (Map) loginMapCache.get("USERLOGINFO").getValue();
		}
		map.putAll(loginMap);
		
//		map.putAll((Map) loginMapCache);
		//清除分布式缓存
		loginMap.clear();
//		loginMap.clear();
		if (list == null) {
			return true;
		}
		Iterator it = list.iterator();
		while (it.hasNext()) {
			String key = (String) it.next();
			if (map.containsKey(key)) {
				loginMap.put(key, todayStr);
				//获取分布式缓存
//				loginMap.put(key, todayStr);
			}
		}

		Element  obj = new Element("USERLOGINFO",loginMap); 
		loginMapCache.put(obj);
		return true;
	}

	/*
	 * 如果用户当前的操作是登录系统，则'isLogin'=true,系统记录当前用户id到一个持久化对象loginMap
	 * 如果用户当前的操作退出系统，则将userid从loginMap中移去。
	 */
	public synchronized static boolean loginOrLogout(String userId,
			boolean isLogin) throws CacheException {
		//分布式缓存改造，初始化分布式缓存，
		if(m==null){
			m = CacheManager.create();
		}
		if(!m.cacheExists("userCache")){
			m.addCache("userCache"); 
		}
		loginMapCache = m.getCache("userCache");

		Map loginUserMap = new HashMap();
		if(loginMapCache.isKeyInCache("USERLOGINFO")){
			loginUserMap = (Map) loginMapCache.get("USERLOGINFO").getValue();
		}
		
		
		if (isLogin) {
			String todayStr;
			Date today = DateUtils.getSysDate();
			if ( !loginUserMap.containsKey(userId)) {
				todayStr = DateFormatUtils.format(today, "yyyyMMdd");
//				loginMap.put(userId, todayStr);
				//获取分布式缓存
//				Element  obj = new Element(userId,todayStr); 
//				
//				loginMapCache.put(obj);
				loginUserMap.put(userId, todayStr);
//				Element cache_obj = loginMapCache.get(userId);
//				String value =(String) cache_obj.getValue();

			} else {
				// String
				// loginDateStr=DateFormatUtils.format(loginDate,"yyyyMMdd");
				todayStr = (String) loginUserMap.get(userId);
				String todayStr1 = DateFormatUtils.format(today, "yyyyMMdd");
				if (todayStr.compareTo(todayStr1) == 0) {// 今天已登录过
					return false;
				} else {
					todayStr = DateFormatUtils.format(today, "yyyyMMdd");
//					loginMap.put(userId, todayStr);

					loginUserMap.put(userId, todayStr);
				}
			}
		} else {
//			if (loginMap.containsKey(userId)) {
			if(loginUserMap.get(userId)!=null){
//				loginMap.remove(userId);
				loginUserMap.remove(userId);
			}
		}
		Element obj = new Element("USERLOGINFO",loginUserMap);
		loginMapCache.put(obj);
		 return true;
	}
	
	public static Cache getLoginMapCache(){
		return loginMapCache;
	}
	
	protected boolean validatePosition(List positions) {
		SystemParamId id = new SystemParamId();
		id.setParamName(ParamConstants.SYS_LOGIN_CTL);
		SystemParam loginCtl = (SystemParam) EntityManager.get(
				SystemParam.class, id);
		boolean validateResult = true;
		// 如果登陆控制为禁止登陆
		if (loginCtl.getParamValue().equals("2")) {
			//判断是否有批次在运行中
			if (JobTaskControlHandler.getInstance().isAnyJobTasksRunning()) {
				// 判断当天岗位是否能够登陆
				validateResult = false;
				Properties props = PropertiesFileUtil.loadProperties(
						"Interface.properties", 5);
				String passPositions = props
						.getProperty("LOGIN_CONTROL_POSITION");
				String[] positionArray;
				// 如果interface没有配置当前用户的职位,则拒绝当前用户登录
				if (passPositions != null) {
					positionArray = passPositions.split(",");
					for (int i = 0; i < positionArray.length; i++) {
						for (int j = 0; j < positions.size(); j++)
							if (((Position) positions.get(j)).getPositionId()
									.equals(positionArray[i])) {
								validateResult = true;
							}
					}
				}
			}
		}
		if (!validateResult)
			setTransientVar("validateResult", "false");
		return validateResult;
	}

	public Object actViewList() {
		String userId = request("userId").stringValue();
		String clientIp = request("clientIp").stringValue();
		String loginState = request("loginState").stringValue();
		String loginTime1 = request("loginTime1").stringValue();
		String loginTime2 = request("loginTime2").stringValue();

		SQL sql = lch.getViewList(userId,clientIp,loginState,loginTime1,loginTime2);
		this.makePager(sql);
		Map loginResultMap = EnumLoader.getInstance().loadByName("loginResult").getDataMap();
		setTransientVar("loginResultMap",loginResultMap);
		this.setTransientVar("userId", userId);
		this.setTransientVar("clientIp", clientIp);
		this.setTransientVar("loginState", loginState);
		this.setTransientVar("loginTime1", loginTime1);
		this.setTransientVar("loginTime2", loginTime2);
		return success();
	}

	/**
	 *
	 * @param userId
	 * @param logoutType 登出/失败 类型
	 *                   10：正常退出	--正常点击注销退出
	 *                   20：超时退出	--超时后点击注销退出（期间没被其他机器踢出）
	 *                   30：被踢退出	--在另一台机器登录时，该机器当前的登录被踢出（包括登录状态的和超时不手动退出的）
	 *                   41：UserOrPWDEmtry
	 *                   42：inputErrorPlsCheck
	 *                   43：nosuchuser
	 *                   44：pwdlock
	 *                   45：halt
	 *                   46：outoftime
	 *                   47：pwdExpired
	 *                   48：incorrectpwd
	 *                   49：禁止管理员账号在外网登录系统
	 *                   1001088：发送验证码接口调用失败
	 *                   1001099：验证验证码接口调用失败
	 *                   1001000：未知错误，请联系系统管理员查询
	 *                   1001001：出错了，请稍候重试，如问题持续，请联系IT服务台
	 *                   1001002：您输入的动态令牌有误或已过期
	 *                   1001003：您的账号没有绑定动态令牌，请绑定后再重试
	 *                   1001004：校验失败，请重新绑定动态令牌
	 *                   1001005：OriginKey或者OriginSecret不存在，请联系系统管理员配置
	 *                   1001006：OriginKey已被禁用，请联系系统管理员配置
	 *                   1001007：动态令牌无须发送令牌
	 *                   1001008：没有找到指定的短信供应商或者供应商已被禁用
	 *                   1001009：短信发送失败
	 *                   1001010：短信验证码错误或已失效
	 *                   1001011：供应商短信接口调用出错
	 *                   1001012：没有找到指定的短信API接口
	 */
	private LogonHis saveFailLogonHis(String userId, String logoutType){
		try {
			LogonHis lh = new LogonHis();
			lh.setLoginTime(DateUtils.getSysTimestamp());
			lh.setClientIp(getRequest().getRemoteAddr());
			lh.setUserId(userId);
			lh.setLogoutType(logoutType);
			lh.setSessionId(SessionManager.generateSessionId(userId));
			EntityManager.getInstance().save(lh);
			return lh;
		} catch (Exception e) {
			logger.error("record_fail_hs_error" + userId);
			return null;
		}
	}

	/**
	 * 获取、发送并缓存短信验证码
	 * @return
	 * @throws Exception
	 */
	public Object actGetVildCode() throws Exception{
		String userId = request("username").stripedStringValue();
		User user = (User) HibernateTemplateEx.getInstance().get(User.class, userId);
		//String randomNum = (int)((Math.random()*9+1)*100000) + "";验证码改为由短信平台产生并保存
		String sendUrl = TaskConstant.props.getProperty("SEND_VALIDCODE_URL");
		List params= new ArrayList();
		String results = "";

		try{
			JSONObject paramsJson = new JSONObject();
			paramsJson.put("mfaType",0);//多因子登录方式,0-短信 1-动态令牌 2-邮件 （暂只支持 0）
			paramsJson.put("mobileNumber",user.getPhoneNum());//当用户选择mfaType=0时为必填项目
			paramsJson.put("smsType",0);//0-文本 1-语音短信，当用户选择mfaType=0时为必填项目
			params.add(paramsJson.toString());
			results = HttpUtils.getInstance().postJSONString(sendUrl, params);
		/*JSONObject objResult = new JSONObject();
		JSONObject objCode = new JSONObject();
		objCode.put("requestId","123456");
		objResult.put("code","0");
		objResult.put("message","ok");
		objResult.put("data",objCode);
		String results = objResult.toString();*/
			JSONObject object = new JSONObject(results);
			String code = object.getString("code");
			if("0".equals(code)){//成功
				JSONObject data = object.getJSONObject("data");
				String requestId = data.getString("requestId");
				getHttpSession().setAttribute("requestId", requestId);
				this.setTransientVar("ajaxString", "Y");
			}else{
				LogonHis lh = this.saveFailLogonHis(userId,code);
				logger.error("【发送验证码接口】返回错误码。sessionId="+ lh.getSessionId() +",url=" + sendUrl + ",param=" + params + ",results=" + results);
				this.setTransientVar("ajaxString", "N");
			}
		}catch (Exception e){
			LogonHis lh = this.saveFailLogonHis(userId,"1001088");
			logger.error("【发送验证码接口】调用异常：sessionId="+ lh.getSessionId() +",url=" + sendUrl + ",param=" + params + ",results=" + results);
			this.setTransientVar("ajaxString", "N");
			e.printStackTrace();
		}

		return finish();
	}

	/**
	 * 清除缓存的验证码
	 * @return
	 * @throws Exception
	 */
	public Object actRemoveVildCode() throws Exception{
		getHttpSession().removeAttribute("requestId");
		this.setTransientVar("ajaxString", "");
		return finish();
	}

	/**
	 * 获取短信验证码启用开关，在把开关值返回给前端的同时，缓存至session，登录时会用到。
	 * @return
	 * @throws Exception
	 */
	public Object actGetVildCodeFlag() throws Exception{
		String requestHost = getRequest().getHeader("host");
		String innerHost = TaskConstant.props.getProperty("INNER_WHITE_LIST");
		List<String> whiteList = Arrays.asList(innerHost.split(","));
//		logger.info("---wusj--RequestURL=" + getRequest().getRequestURL());

		if(whiteList.contains(requestHost)){
			this.setTransientVar("ajaxString", "N");
			getHttpSession().setAttribute("vildCodeFlag", "N");
		}else{
			String flag = SysParamHandler.getInstance().getParamValue(ParamConstants.SYS_PARAM_VILDCODE_FLAG);
			this.setTransientVar("ajaxString", StringUtils.isBlank(flag) ? "N" : flag);
			getHttpSession().setAttribute("vildCodeFlag", StringUtils.isBlank(flag) ? "N" : flag);
		}
		return finish();
	}

	/**
	 * 验证验证码
	 * @param actionType
	 * @param userId
	 * @param token
	 * @return
	 */
	private boolean vildToken(String actionType, String userId,String token){
		boolean result = true;
		String requestId = (String)getHttpSession().getAttribute("requestId");
		if(StringUtils.isBlank(requestId)){
			setTransientVar("actionResult", "failure");
			setTransientVar("actionType", actionType);
			setTransientVar("actionMessage", "vildCodeIsNull");
			result = false;
		}else{
			String checkUrl = TaskConstant.props.getProperty("CHECK_VALIDCODE_URL");
			List params= new ArrayList();
//			params.add(new BasicNameValuePair("mfaType","0"));//多因子登录方式,0-短信 1-动态令牌 2-邮件 （暂只支持 0）
//			params.add(new BasicNameValuePair("requestId",requestId));//发送验证码接口返回的系统流水号
//			params.add(new BasicNameValuePair("token",token));//用户输入的验证码
			String results = "";
			try{
				JSONObject paramsJson = new JSONObject();
				paramsJson.put("mfaType",0);
				paramsJson.put("requestId",requestId);
				paramsJson.put("token",token);
				params.add(paramsJson.toString());
				results = HttpUtils.getInstance().postJSONString(checkUrl, params);
				JSONObject object = new JSONObject(results);
				String code = object.getString("code");
				if(!"0".equals(code)){//如果输入的验证码有误，需要重新获取新的验证码
					LogonHis lh = this.saveFailLogonHis(userId,code);
					logger.error("【验证验证码接口】返回错误码：sessionId="+ lh.getSessionId() +",url=" + checkUrl + ",param=" + params + ",results=" + results);
					setTransientVar("actionResult", "failure");
					setTransientVar("actionType", actionType);
					if("1001002".equals(code) || "1001004".equals(code) || "1001010".equals(code)){
						setTransientVar("actionMessage", "vildCodeError");
					}else{
						setTransientVar("actionMessage", "tokenValidError");
					}
					getHttpSession().removeAttribute("requestId");
					result = false;
				}
			}catch(Exception e){
				LogonHis lh = this.saveFailLogonHis(userId,"1001099");
				logger.error("【验证验证码接口】返回异常：sessionId="+ lh.getSessionId() +",url=" + checkUrl + ",param=" + params + ",results=" + results);
				setTransientVar("actionResult", "failure");
				setTransientVar("actionType", actionType);
				setTransientVar("actionMessage", "tokenValidError");
				getHttpSession().removeAttribute("requestId");
				e.printStackTrace();
				result = false;
			}
		}

		return result;
	}


	public Object actGetKeyIv() throws Exception{
		this.setTransientVar("ajaxString", "com.worldline.wc-0102030405060708");
		return finish();
	}

	/**
	 * 号码状态变更接口（CC系统）
	 * @return
	 * @throws Exception
	 */
	public Object actCcInterfaceBind() throws Exception{
		this.validateAuth();
		String tel = request("tel").stripedStringValue()+"";
		String bind = request("bind").stripedStringValue();
		String sendUrl = TaskConstant.props.getProperty("HOST") + "/cc-api-gq/bind";
		List params= new ArrayList();
		String results = "";

		try{
			JSONObject paramsJson = new JSONObject();
			paramsJson.put("tel",tel);
			paramsJson.put("bind",bind);//bind-号码线路占用；unbind-号码线路解除占用
			params.add(paramsJson.toString());
			results = HttpUtils.getInstance().postJSONString(sendUrl, params);
//			results = HttpUtilByUrl.sendPost(sendUrl,new HashMap<String, String>(), params.get(0).toString(), "application/json","UTF-8").getResult();

			this.setTransientVar("ajaxString", results);
			logger.error("【ccbar-bind接口】url=" + sendUrl + ",param=" + params + ",results=" + results);
		}catch (Exception e){
			logger.error("【ccbar-bind接口】调用异常。url=" + sendUrl + ",param=" + params  + ",results=" + results);
			this.setTransientVar("ajaxString", "N");
			e.printStackTrace();
		}

		return finish();
	}

	/**
	 * 查询号码归属地接口（CC系统）
	 * @return
	 * @throws Exception
	 */
	public Object actCcInterfaceQuery() throws Exception{
		this.validateAuth();
		String iphone = request("iphone").stripedStringValue();
		String sendUrl = TaskConstant.props.getProperty("HOST") + "/cc-api-gq/query";
		List params= new ArrayList();
		String results = "";

		try{
			JSONObject paramsJson = new JSONObject();
			paramsJson.put("iphone",iphone);
			params.add(paramsJson.toString());
			results = HttpUtils.getInstance().postJSONString(sendUrl, params);
//			results = HttpUtilByUrl.sendPost(sendUrl,new HashMap<String, String>(), params.get(0).toString(), "application/json","UTF-8").getResult();
//			results = "{code:'20000',tels:'13812345678，广州，广东',message:'成功'}";
//			JSONObject object = new JSONObject(results);
//			String tels = object.getString("tels");

			this.setTransientVar("ajaxString", results);
			logger.error("【ccbar-query接口】url=" + sendUrl + ",param=" + params + ",results=" + results);
		}catch (Exception e){
			logger.error("【ccbar-query接口】调用异常。url=" + sendUrl + ",param=" + params + ",results=" + results);
			this.setTransientVar("ajaxString", "N");
			e.printStackTrace();
		}

		return finish();
	}

	/**
	 * 合同号传输接口（CC系统）
	 * @return
	 * @throws Exception
	 */
	public Object actCcInterfaceCallEx() throws Exception{
		this.validateAuth();
		String serialId = request("serialId").stripedStringValue()+"";
		String contractNo = request("contractNo").stripedStringValue()+"";
		String sendUrl = TaskConstant.props.getProperty("HOST") + "/cx-mix/api/callEx";
		List params= new ArrayList();
		String results = "";

		try{
//            logger.info("wusj----contractNo = " + contractNo);
			JSONObject paramsJson = new JSONObject();
			paramsJson.put("command","callExService");
			paramsJson.put("serialId",serialId);
			paramsJson.put("contractNumber",contractNo);
//            logger.info("wusj----paramsJson = " + paramsJson);
//            logger.info("wusj----paramsJson.toString() = " + paramsJson.toString());
			params.add(paramsJson.toString());
			results = HttpUtils.getInstance().postJSONString(sendUrl, params);
//			results = HttpUtilByUrl.sendPost(sendUrl,new HashMap<String, String>(), params.get(0).toString(), "application/json","UTF-8").getResult();

			this.setTransientVar("ajaxString", results);
			logger.error("【ccbar-callEx接口】url=" + sendUrl + ",param=" + params + ",results=" + results);
		}catch (Exception e){
			logger.error("【ccbar-callEx接口】调用异常。url=" + sendUrl + ",param=" + params  + ",results=" + results);
			this.setTransientVar("ajaxString", "N");
			e.printStackTrace();
		}

		return finish();
	}

	private void validateAuth(){
		if(getHttpSession().getAttribute("userAgentId") == null){
			try {
				this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问[ccbar接口]</font></b>");
				throw Exceptions.code("越权访问-[ccbar接口]！");
			} catch (IOException e) {
				e.printStackTrace();
				success();
			}
		}

	}
}
