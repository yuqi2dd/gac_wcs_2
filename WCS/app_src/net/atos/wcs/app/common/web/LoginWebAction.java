package net.atos.wcs.app.common.web;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import net.atos.wcs.app.common.utils.AESUtil;
import net.atos.wcs.app.operation.service.SensitiveHisHandler;
import net.atos.wcs.entity.appinfo.AppSensitiveConfig;
import net.atos.wcs.entity.terminalUser.TerminalUser;
import net.atos.wcs.task.TaskConstant;
import net.sf.json.JSONArray;

import net.sf.json.JSONObject;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.core.web.RequestVariant;
import workbench.core.web.util.XssShieldUtil;
import workbench.entities.generated.LogonHis;
import workbench.entities.generated.Position;
import workbench.entities.generated.SystemParam;
import workbench.entities.generated.User;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.common.services.WorkbenchService;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

import static workbench.entities.constants.ParamConstants.SYS_BAIDU_YINGYAN_TIME;

/**
 * 
 * 登陆登出结果改为返回json格式
 * @author tanglix
 *
 */
@SuppressWarnings({ "unchecked", "rawtypes" })
public class LoginWebAction extends workbench.functions.common.web.LoginWebAction{

   /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	Log logger = LogFactory.getLog(getClass());
	private boolean encrypt = false;
	public void setEncrypt(boolean encrypt){
		this.encrypt = encrypt;
	}
	public Object actLogOut() {
		Map result = new HashMap();
	
		//非正常退出
		try{
		//正常退出
			//String logonId = request("lockuser").stringValue();
			String userId = getLoginUserId();
			//result.put("userid", userId);
			LoginWebAction.loginOrLogout(userId, false);
			HttpSession htps = getHttpSession();
			htps.removeAttribute("lockTaskId");
			htps.removeAttribute("sessionid");
			htps.removeAttribute("username");
			htps.removeAttribute("perspective");
			htps.removeAttribute("logonhis");
			htps.invalidate();
			result.put("state", "001");
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "登陆异常："+e.getMessage());
		}
		paraseJson( result );
		return success(result);
	}
	
	private String getLoginUserId() {
		String userId = (String) getHttpSession().getAttribute("username");
		if (userId == null) {
			return this.request("lockuser").stringValue();
		}
		return userId;
	}

	/**
	 * 手势密码登陆
	 * 需将登陆信息放到session
	 * @return
	 */
	public Object actGestureLogin(){
		HttpSession session = this.getHttpSession();
		Map result = new HashMap();
		try{
			Map loginResult = new HashMap();
			if(session != null){
				Enumeration<String> keys = session.getAttributeNames();
				for(;keys.hasMoreElements();){
					String k = keys.nextElement();
					session.removeAttribute(k);
				}
			}
			User user=null;
			String userId = request("username").stripedStringValue();
			loginResult.put("userid", userId);
			String uuid = request("uuid").stringValue();
			if (userId==null ||uuid==null) {
				loginResult.put( "actionResult","failure" );
				loginResult.put("actionMessage", "UserOrPWDEmtry");	
				result.put("state", "001");
				result.put("data", loginResult);
				paraseJson( result );
				return success(result);
			}
			user = (User) EntityManager.get(User.class, userId);
			loginResult.put("username", userId);
			if(user!=null){
				getHttpSession().setAttribute("userLocalName", user.getUserNameCn());
			}
			String userAvailable = lch.IsUserAvailable(user);
			if (userAvailable.compareTo("useravailable") != 0) {
				loginResult.put("actionResult", "failure");
				loginResult.put("actionMessage", userAvailable);
				result.put("state", "001");
				result.put("data", loginResult);
				paraseJson( result );
					/**
					 * 判断用户是否有效。 返回值：pwdlock 密码被锁定 halt：暂停 outoftime：非x作时间
					 */
				return success(result);
			}
			//判断后台是否绑定了设备
			TerminalUser tu = lch.IsBindingUser(userId,uuid);
			//判断后台是否绑定了设备
			if(tu == null){
				loginResult.put("actionResult", "failure");
				loginResult.put("actionMessage", "notBinding");	
				result.put("state", "001");
				result.put("data", loginResult);
				paraseJson( result );
				return success(result);
			}
			
			String pwdExpired = lch.IsPwdExpired(user);
			
			if (pwdExpired.compareTo("validpwd") != 0) {
				loginResult.put("actionResult", "failure");
				loginResult.put("actionMessage", "pwdExpired");	
				result.put("state", "001");
				result.put("data", loginResult);
				paraseJson( result );
				/**
				  * judge whether password expired 判断密码是否超期
			     */
				return success(result);
			}
			int pwdChange = lch.IsPwdtoChange(user);

			if (pwdChange <= PWD_CHANGE_DAYS) {
				loginResult.put("days", new Integer(pwdChange));
				loginResult.put("reason", "noticePsd");
			}
			/**
			 * 判断用户是否已登录,如果已经登录则将原登录用户踢出系统，调用kickOutUser GaoJing 2008-11-02
			 * 
			 */
			if (!loginOrLogout(userId, true)) {
				loginResult.put("reason", "Logined");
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
			
			//设置当前登录岗位
			//设置当前登录岗位
			Position position = (Position) HibernateTemplateEx.getInstance().get(Position.class, tu.getPositionId());
			//如果当前登录用户没有配置岗位,则提示该用户没有设置任何岗位
			if(position == null  ){
				loginResult.put("actionResult", "failure");
				loginResult.put("actionMessage", "UserNoPosition");
				result.put("state", "001");
				result.put("data", loginResult);
				
				paraseJson( result );
				return success(result);
			}
			List positions = new ArrayList();
			positions.add(position);
			
			boolean validatePosition  = validatePosition(positions);
			if(!validatePosition){
				loginResult.put("actionResult", "failure");
				loginResult.put("actionMessage", "validatePosition");
				loginResult.put("validatePosition", validatePosition);
				result.put("state", "001");
				result.put("data", loginResult);
				
				paraseJson( result );
				return success(result);
				//return forward("index.jsp");
			}
			String deviceToken = request("deviceToken").stripedStringValue();
			if(StringUtils.isNullOrEmpty(tu.getDeviceToken())||!tu.getDeviceToken().equals(deviceToken)){
				if(deviceToken!= null){
					tu.setDeviceToken(deviceToken);
					HibernateTemplateEx.getInstance().save(tu);
					HibernateTemplateEx.getInstance().flush();
				}
			}
			Position currPosition = (Position)positions.get(0);
			getHttpSession().setAttribute("positionId", currPosition.getPositionId());
			
			loginResult.put("position",  currPosition.getPositionId());
			loginResult.put("parentPosition", currPosition.getParentPosition().getPositionId());
			loginResult.put("isMonitor", tu.getIsMonitor());
			loginResult.put("isLeader", tu.getIsLeader());
			loginResult.put("actionResult", "success");
			loginResult.put("actionMessage", "OK");
			String businessDate = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
			loginResult.put("businessDate", businessDate);
			
			result.put("state", "001");
			result.put("data", loginResult);
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "登陆异常："+e.getMessage());
			
		}
	
		paraseJson( result );
		return success(result);
	}

	public Object actTrackParams(){
		Map result = new HashMap();
		String trackParams = request("trackParams").stripedStringValue();
		logger.info("鹰眼启动状态：trackParams=" + trackParams);

		result.put("state", "000");
		result.put("msg", "打印成功");
		paraseJson( result );
		return success(result);
	}

	public Object actQueryContract(){
		Map result = new HashMap();
		HttpServletRequest request = (HttpServletRequest) this.getRequest();
		String tel = request.getParameter("tel");
		String json = this.queryForTel(tel);
		if(!isFromMCP(request)){
			json = "{Warning:Unauthorized access}";
		}
		logger.info("---------actQueryContract，json=" + json);

		HttpServletResponse response = this.getResponse();
		PrintWriter writer;
		try{
			writer = response.getWriter();
			writer.write(json);
			writer.flush();
			writer.close();
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * 鉴权
	 * @param request
	 * @return
	 */
	private boolean isFromMCP(HttpServletRequest request){
		boolean result = false;
		String clientId = request.getParameter("clientId");
		String ipAddress = request.getHeader("X-Forwarded-For");
		if (ipAddress == null || ipAddress.isEmpty()) {
			// 如果X-Forwarded-For不存在，尝试获取远程地址
			ipAddress = request.getRemoteAddr();
		} else {
			// X-Forwarded-For可能包含多个IP地址，通常是客户端IP和第一个代理的IP
			// 这里我们取第一个IP地址作为客户端的真实IP
			ipAddress = ipAddress.split(",")[0];
		}
		String mcpIp = TaskConstant.props.getProperty("MCP_IP");
		if("MCP".equals(clientId) && mcpIp.indexOf(ipAddress)!=-1){
			result = true;
		}

		return result;
	}
	/**
	 * 通过手机号查询：合同号（需要唯一值，如果有多个，随机返回一个;?如果没有，则返回null，其它字段也为空 ）、案件对应的员工ID（先找用户ID，如果没有找案例最新的实际处理人）、逾期应收款总计、本次逾期天数
	 * @return
	 */
	private String queryForTel(String tel){
		Map result = new HashMap();
		result.put("state", "000");
		result.put("msg", "成功");


		String userId = "null";
		//查合同
		SQL idSql = SQL.begin()
				.sql("SELECT CONTRACT_ID FROM (")
				.sql(" SELECT TO_NUMBER(CONTRACT_ID) AS CONTRACT_ID FROM BD_CMS_CUSTOMER_PHONE_INFO WHERE PHONE_NBR = ?",tel)
				.sql(" UNION SELECT TO_NUMBER(CONTRACT_ID) AS CONTRACT_ID FROM BD_WCS_CUSTOMER_PHONE_INFO WHERE PHONE_NBR = ?",tel)
				.sql(" UNION SELECT cb.CONTRACT_ID FROM contract_bp cb,bp_phone bp WHERE cb.BUSINESS_PARTNER_ID = bp.BUSINESS_PARTNER_ID AND bp.PHONE_NBR = ?",tel)
				.sql(" UNION SELECT cb.CONTRACT_ID FROM contract_bp cb,bp_relationship br,bp_phone bp WHERE cb.BUSINESS_PARTNER_ID =br.BP_PRIMARY_ID AND br.BP_SECONDARY_ID = bp.BUSINESS_PARTNER_ID AND bp.PHONE_NBR =?",tel)
				.sql(" UNION SELECT cb.CONTRACT_ID FROM contract_bp cb,bp_relationship br,bp_phone bp WHERE cb.BUSINESS_PARTNER_ID =br.BP_SECONDARY_ID AND br.BP_PRIMARY_ID = bp.BUSINESS_PARTNER_ID AND bp.PHONE_NBR =?",tel)
				.sql(" UNION SELECT cb.CONTRACT_ID FROM contract_bp cb JOIN BP_EMPLOYMENT be ON cb.BUSINESS_PARTNER_ID = be.BP_SECONDARY_ID AND be.NME IS NOT NULL WHERE cb.ROLE_CDE = '00003' AND be.PHN_NUMB = ?",tel)
				.sql(" UNION SELECT cb.CONTRACT_ID FROM contract_bp cb JOIN BP_OTHR_CNCT_PRSN bc ON cb.BUSINESS_PARTNER_ID = bc.BUSINESS_PARTNER_ID WHERE cb.ROLE_CDE = '00003' AND bc.MOBILE_NBR = ?",tel)
				.sql(" ) temp WHERE EXISTS (SELECT 1 FROM CM_CASE_SUM ccs WHERE temp.contract_id = ccs.CONTRACT_ID AND ccs.DISPLAY_FLAG ='Y')")
				.end();
		Map idMap = JdbcTemplateEx.getInstance().findFirst(idSql);
		if(idMap!=null){
			//查员工ID
			String contractId = idMap.get("CONTRACT_ID")+"";
			SQL userSql = SQL.begin().sql("SELECT tt.USER_ID, tt.HANDLER FROM TH_RU_TASK tt" +
					" LEFT JOIN CM_CONTRACT_SUM ccs ON tt.CASE_ID = ccs.CASE_ID" +
					" WHERE ccs.CONTRACT_ID = ? ORDER BY tt.CREATE_TIME DESC",contractId).end();
			List userList = JdbcTemplateEx.getInstance().find(userSql);
			if(userList!=null && userList.size()>0){
				for(Iterator<?> it = userList.iterator(); it.hasNext();){
					Map m = (Map)it.next();
					String firstUser = (String)m.get("USER_ID");
					String secondUser = (String)m.get("HANDLER");
					if(!StringUtils.isNullOrEmpty(firstUser)){
						userId = firstUser;
						break;
					}else if (!StringUtils.isNullOrEmpty(secondUser)){
						userId = secondUser;
						break;
					}
				}
				result.put("userId", userId);

			}

			//查合同号、金额、逾期天数
			SQL detailSql = SQL.begin().sql("SELECT CONTRACT_NO ,OVERDUE_DD ,TOTAL_OD_AMT FROM CM_CASE_SUM WHERE CONTRACT_ID =?",contractId).end();
			Map detailMap = JdbcTemplateEx.getInstance().findFirst(detailSql);
			if(detailMap!=null){
				result.put("contractNo", (String) detailMap.get("CONTRACT_NO"));
				result.put("totalAmt", detailMap.get("TOTAL_OD_AMT").toString());
				result.put("overdueDD", detailMap.get("OVERDUE_DD").toString());
			}else{
				result.put("state", "003");
				result.put("msg", "不存在关联合同");
			}
		}else{
			result.put("state", "003");
			result.put("msg", "不存在关联合同");

		}


		JSONObject jsonArray  = JSONObject.fromObject(result);

		return jsonArray.toString();
	}

	/**
	 * 用户密码登陆
	 * @return
	 */
	public Object actQuietLogon(){
		HttpSession session = this.getHttpSession();
		Map result = new HashMap();
		try{
		
			Map loginResult = new HashMap();
			if(session != null){
				Enumeration<String> keys = session.getAttributeNames();
				for(;keys.hasMoreElements();){
					String k = keys.nextElement();
					session.removeAttribute(k);
				}
			}
//			String actionResult="success";
//			String actionMessage="OK";
				
			//String id="";
			User user=null;
			String userId = request("username").stripedStringValue();
			loginResult.put("userid", userId);
			String password = request("password").stripedStringValue();
			password = XssShieldUtil.getInstance().stripXss(password);
			String uuid = request("uuid").stringValue();
			if (userId==null || password==null||uuid==null) {
				loginResult.put( "actionResult","failure" );
				loginResult.put("actionMessage", "UserOrPWDEmtry");	
				result.put("state", "001");
				result.put("data", loginResult);
				paraseJson( result );
				return success(result);
			}			
			user = (User) EntityManager.get(User.class, userId);
			loginResult.put("username", userId);
			if(user!=null){
				getHttpSession().setAttribute("userLocalName", user.getUserNameCn());
			}
				//Add by jayce 2010-9-6登陆时，解锁该用户所加锁的所有案件
				//taskLockAndFetchHandler.unRegisterByUser(userId);
				//TaskLockHandler.getInstance().unLockAllTaskByUserId(userId);
			//id = (String) getHttpSession().getAttribute("username");	
			String userAvailable = lch.IsUserAvailable(user);
			if (userAvailable.compareTo("useravailable") != 0) {
				loginResult.put("actionResult", "failure");
				loginResult.put("actionMessage", userAvailable.compareTo("nosuchuser")==0 ? "UserOrPWDEmtry" : userAvailable);//不对外提示“nosuchuser”，避免账号用户名枚举
				result.put("state", "001");
				result.put("data", loginResult);
				paraseJson( result );
					/**
					 * 判断用户是否有效。 返回值：pwdlock 密码被锁定 halt：暂停 outoftime：非x作时间
					 */
				return success(result);
			}
			TerminalUser tu = lch.IsBindingUser(userId,uuid);
			//判断后台是否绑定了设备
			if(tu == null){
				loginResult.put("actionResult", "failure");
				loginResult.put("actionMessage", "notBinding");	
				result.put("state", "001");
				result.put("data", loginResult);
				paraseJson( result );
				return success(result);
			}
			
			String pwdExpired = lch.IsPwdExpired(user);
			
			if (pwdExpired.compareTo("validpwd") != 0) {
				loginResult.put("actionResult", "failure");
				loginResult.put("actionMessage", "pwdExpired");	
				result.put("state", "001");
				result.put("data", loginResult);
				paraseJson( result );
				/**
				  * judge whether password expired 判断密码是否超期
			     */
				return success(result);
			}			
			String pwdCorrect = lch.IsPwdCorrect(userId, password, user,PWD_HALT_TIMES);
			if (pwdCorrect.compareTo("correctpwd") != 0) {
				loginResult.put("actionResult", "failure");
				loginResult.put("actionMessage", pwdCorrect.compareTo("incorrectpwd")==0 ? "UserOrPWDEmtry" : pwdCorrect);//不对外提示“incorrectpwd”，避免账号用户名枚举
				result.put("state", "001");
				result.put("data", loginResult);
				
				paraseJson( result );
				/**
				 * 判断密码是否正确。
				 * 如果输入的密码错误次数>5次则将用户Halt.设置RM_USER表中haltcode=Y,reason=30,haltdate=当前系统时间
				 */
				return success(result);
			}
				
				/**
				 * 判断密码是否到了需要修改时间
				 */
			int pwdChange = lch.IsPwdtoChange(user);

			if (pwdChange <= PWD_CHANGE_DAYS) {
				loginResult.put("days", new Integer(pwdChange));
				loginResult.put("reason", "noticePsd");
			}
			/**
			 * 判断用户是否已登录,如果已经登录则将原登录用户踢出系统，调用kickOutUser GaoJing 2008-11-02
			 * 
			 */
			if (!loginOrLogout(userId, true)) {
				loginResult.put("reason", "Logined");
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
			
			//设置当前登录岗位
			Position position = (Position) HibernateTemplateEx.getInstance().get(Position.class, tu.getPositionId());
			//如果当前登录用户没有配置岗位,则提示该用户没有设置任何岗位
			if(position == null  ){
				loginResult.put("actionResult", "failure");
				loginResult.put("actionMessage", "UserNoPosition");
				result.put("state", "001");
				result.put("data", loginResult);
				
				paraseJson( result );
				return success(result);
			}
			List positions = new ArrayList();
			positions.add(position);
			boolean validatePosition  = validatePosition(positions);
			if(!validatePosition){
				loginResult.put("actionResult", "failure");
				loginResult.put("actionMessage", "validatePosition");
				loginResult.put("validatePosition", validatePosition);
				result.put("state", "001");
				result.put("data", loginResult);
				
				paraseJson( result );
				return success(result);
				//return forward("index.jsp");
			}
			String deviceToken = request("deviceToken").stripedStringValue();
			if(StringUtils.isNullOrEmpty(tu.getDeviceToken())||!tu.getDeviceToken().equals(deviceToken)){
				if(deviceToken!= null){
					tu.setDeviceToken(deviceToken);
					HibernateTemplateEx.getInstance().save(tu);
					HibernateTemplateEx.getInstance().flush();
				}
			}
			Position currPosition = (Position)positions.get(0);
			getHttpSession().setAttribute("positionId", currPosition.getPositionId());
			
			loginResult.put("position", currPosition.getPositionId());
			loginResult.put("parentPosition", currPosition.getParentPosition().getPositionId());
			loginResult.put("isMonitor", tu.getIsMonitor());
			loginResult.put("isLeader", tu.getIsLeader());
			loginResult.put("actionResult", "success");
			loginResult.put("actionMessage", "OK");
			String businessDate = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
			loginResult.put("businessDate", businessDate);
			result.put("state", "001");
			result.put("data", loginResult);
			
		}catch(Exception e){
			result.put("state", "000");
			result.put("msg", "登陆异常："+e.getMessage());
			
		}
		/**
		 *实例对象 gson转换时排除不必要的转换
		 */
		
		paraseJson( result );
		return success(result);
	}
	public void paraseJson(Map result ){
		JSONArray jsonArray  = JSONArray.fromObject(result);
		String json = jsonArray.toString();
		if(encrypt){
			try{
				json =AESUtil.encrypt(json);
			}catch(Exception e){
				logger.error("加密失败："+e.getMessage(),e);
			}
			this.setTransientVar("ajaxString",json);
		}else{
			this.setTransientVar("ajaxString", json);
		}
	}
	
	public RequestVariant request(String name) {
		if(this.encrypt){
			String[] values =getRequest().getParameterValues(name);
			String[] aesValues = paramAES(values,name);
			return new RequestVariant(aesValues);
		}else{
			return super.request(name);
		}
	}
	private String[] paramAES(String[] values,String name) {
		if(values==null){
			return null;
		}
		List<String> a = new ArrayList(); 
		for (String string : values) {
			try{
				if(AESUtil.isAES(string)){
					String aes = AESUtil.decrypt(string);
					a.add(aes);
				}else{
					throw Exceptions.code("EncryptException");
				}
			}catch(Exception e){
				logger.info("参数解密失败,参数:"+name+",value:"+string,e);
				throw Exceptions.code("EncryptException");
			}
			
		}
		return (String[]) a.toArray(new String[a.size()]);
	}
	
	public Object success( ){
		try{
			doLog( null);
		}catch(Exception e){
			logger.info("敏感日志记录失败:"+e.getMessage(),e);
		}
		return super.success();
	}
	public Object finish(Map result){
		try{
			doLog( result);
		}catch(Exception e){
			logger.info("敏感日志记录失败:"+e.getMessage(),e);
		}
		return super.finish();
	}
	public Object success(Map result){
		try{
			doLog( result);
		}catch(Exception e){
			logger.info("敏感日志记录失败:"+e.getMessage(),e);
		}
		return super.success();
	}
	
	public void doLog(Map result) throws Exception{
		String objectName = super.request("objectName").stringValue();
		String objectEvent = super.request("objectEvent").stringValue();
		AppSensitiveConfig c = SensitiveHisHandler.getInstance().getSensitiveConfig(objectName,objectEvent);
		logger.info("objectName"+objectName+",objectEvent"+objectEvent+(c==null?"配置不存在":"配置存在"));
		if(c!= null){
			String taskId = null;
			String caseId  = null;
			String contractId = null;
			String contractNo = null;
			String othRecord = null;
			String userid = null;
			if(c.getRequest()!=null&&c.getRequest().equals("T")){
				taskId = SensitiveHisHandler.getInstance().getRequestValue(requestParasMap(),"taskid");
			    caseId = SensitiveHisHandler.getInstance().getRequestValue(requestParasMap(),"caseid");
			    contractId = SensitiveHisHandler.getInstance().getRequestValue(requestParasMap(),"contractid");
			    contractNo = SensitiveHisHandler.getInstance().getRequestValue(requestParasMap(),"contractno");
			    othRecord = SensitiveHisHandler.getInstance().getRequestValue(requestParasMap(),c.getOthRecord());
			}
			String resultString = "";
		    if(result!= null && result.containsKey("state")){
		    	if(result.get("state").equals("001")){
		    		 
		    		Map d = result.get("data")==null?null:(Map) result.get("data");
		    		if(d!=null){
		    			userid = d.get("userid")==null?"": (String)d.get("userid");
		    			String actionResult = d.get("actionResult")==null?null:(String)d.get("actionResult");
		    			if(actionResult.equals("success")){
		    				resultString = "success";
		    			}else{
		    				resultString = d.get("actionMessage")==null?null:(String)d.get("actionMessage");
		    			}
		    		}else{
		    			resultString = "fail";
		    		}
		    	}else{
		    		resultString = "fail";
		    	}
		    	
		    }
		    SensitiveHisHandler.getInstance().saveLog(userid, c.getModleType(), c.getOperateType(),resultString, 
		    				c.getEncrypt().equals("F")||taskId == null?taskId:AESUtil.decrypt(taskId), 
		    				c.getEncrypt().equals("F")||caseId == null?caseId:AESUtil.decrypt(caseId), 
		    				c.getEncrypt().equals("F")||contractId == null?contractId:AESUtil.decrypt(contractId), 
		    				c.getEncrypt().equals("F")||contractNo == null?contractNo:AESUtil.decrypt(contractNo),
		    				c.getEncrypt().equals("F")||othRecord == null?othRecord:AESUtil.decrypt(othRecord));
		}
	}


	public Object actBaiduYingyanTime(){
		Map result = new HashMap();
		try{
			SQL hql=SQL.begin().sql("from SystemParam sp where sp.isvalid='Y' and sp.id.paramName=?",SYS_BAIDU_YINGYAN_TIME).end();
			SystemParam sParam = (SystemParam) HibernateTemplateEx.getInstance().findOneByHql(hql);
			String[] times = sParam.getParamValue().split("_");
			Map timeMap = new HashMap();
			timeMap.put("commonPack",times[0]);
			timeMap.put("commonGather",times[1]);
			timeMap.put("uploadPack",times[2]);
			timeMap.put("uploadGather",times[3]);
			result.put("state","001");
			result.put("data",timeMap);
		}catch(Exception e ){
			e.printStackTrace();
			result.put("state", "000");
			result.put("msg", "查询鹰眼时间失败");

		}

		paraseJson( result );
		return success(result);
	}

}
