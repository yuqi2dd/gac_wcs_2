package workbench.core.web;

import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.aopalliance.intercept.MethodInterceptor;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.FactoryBean;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.core.java.util.GenericBean;
import workbench.core.model.view.AbstractTablePageViewer;
import workbench.core.model.view.Pager;
import workbench.core.services.IServiceContext;
import workbench.core.web.exception.DuplicateFileException;
import workbench.core.web.spi.ActionMethodInvocation;
import workbench.exceptions.global.exceptions.CommonException;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.common.Perspective;
import workbench.functions.common.services.TokenProcessorNew;
import workbench.functions.common.services.WorkbenchService;
import workbench.functions.common.web.CheckEditWebAction;
import workbench.functions.security.ActionController;
import workbench.functions.security.AuthenticateException;
import workbench.functions.sys.SysParamHandler;

import com.oreilly.servlet.MultipartRequest;

public class WebContext implements IServiceContext, WebConstants, FactoryBean {
	protected static Log logger = LogFactory.getLog(WebContext.class);

	public static final String ROLE_ID_ADMIN = "AD00000000";
	public static final String POSITION_ID_ADMIN = "GDB01A0000";
	public static final String SSO_USER_ID_ATTR_NAME = "sessionUserId";

	private transient HttpServletRequest request;
	private transient HttpServletResponse response;

	private transient Writer out;

	protected transient WebObject thisObj;

	protected IWebflow webflow = DefaultWebflow.SINGLETON;

	protected transient String objectEvent;

	private boolean inited;

	private static Integer loginState;

	protected boolean checkAuth = false;

	protected boolean checkEditAuth = false;

	private List interceptors;

	public int pageSize = 100;
	
	protected  TokenProcessorNew token=TokenProcessorNew.getInstance();

	
	private static Map localMap=new HashMap();
	// ====================== FactoryBean ========================
	public boolean isSingleton() {
		return false;
	}

	public Class getObjectType() {
		return this.getClass();
	}

	public Object getObject() {
		return new GenericBean(this).cloneInstance(false);
	}

	public Object checkAccessValid() {
		Perspective perspective = (Perspective) getHttpSession().getAttribute(
				"perspective");
		if (perspective == null) {

			return forward("/workbench");
		}
		return null;
	}

	public Object execute() {

		try {
			String sessionId = (String) getHttpSession().getAttribute(
					"sessionid");
			// getRequest().getSession().getId();
			// logger.trace("sessionId="+sessionId);
			afterInit();
			if ((sessionId != null) && (!sessionId.equals(""))) {
				checkLoginStat(sessionId);
			}
			/*
			if (getLoginState().intValue() == 0) {// 0:controlled by System
				if (!isSignAction()) {
					doCheckJobStatus();
				}
			}
			else if (getLoginState().intValue() < 0) {// -1:non-admin user can not login;1:everybody can log in
				if (!isSignAction()) {
						if (!WorkbenchService.getInstance().isAdministrator(
								getUserId4CheckJobStatus())) {
							throw Exceptions.code("AdminForbidLogin").param(
									getLoginState());
						}
					}
			}
			*/
			/*if(sessionId==null){
				generateTokenLogin();
			}*/
			//doCheckAuth();
			if (getCheckEditAuth()) {
				//doCheckEditAuth();
			}
			Object result = onBeforeAction();
			if (result != null)
				return result;
			//logger.info("Invoking WebAction ["+getObjectName()+"].["+getObjectEvent()+"]");
			result = invokeAction();
			//logger.info("Invoked WebAction ["+getObjectName()+"].["+getObjectEvent()+"]");
			return onAfterAction(result);
		} catch (Throwable t) {
			System.out.println(t);
			logger.error("Unhandled Exception", t);
			if (t.getClass().equals(CommonException.class)) {
				getRequest().setAttribute("ex", t);
				return forward("/base/error.jsp");
			}else{
				getRequest().setAttribute("ex", t);
			}
			try {
				return onError(t);
			} catch (Exception e) {
				getRequest().setAttribute("ex", e);
				return forward("/base/error.jsp");
			}
		}
	}
	/**
	 * 验证是否SSO登录，如果是通过SSO登录，后台登录，前台可以访问任何url，无需通过登录界面
	 * @return
	 */
	private boolean generateTokenLogin(){
		String ip = this.getRequest().getRemoteAddr();
		String whiteList = SysParamHandler.getInstance().getParamValue("SSO_WEBSEAL_LIST");
		//System.out.println("websealIP:"+ip);
		if(whiteList!=null&&whiteList.contains(ip)){
			
		}else{
			return false;
		}
		Cookie []cookies = this.getRequest().getCookies();
		Cookie cookieIter = null;
		String ssoToken = null;
		if(cookies!=null){
			for(int i=0;i<cookies.length;i++){
				cookieIter = cookies[i];
				if("LtpaToken".equals(cookieIter.getName())){
					ssoToken = cookieIter.getValue();
					getHttpSession().setAttribute("token", ssoToken);
					//System.out.println("SSO测试Token:"+ssoToken);
				}
			}
		}
		String token = (String)getHttpSession().getAttribute("token");
		//正式环境需要切换
		if(ssoToken==null&&token==null){
			
			return false;
		}
		return true;
	}
	/**
	 * 判断是否login、logout操作 该操作不受登录控制
	 * @return
	 */
	private boolean isSignAction() {
		if( "Home".equals(this.getObjectName()) && "Home".equals(this.getObjectEvent())||("Home".equals(this.getObjectName()) && "ChangeLanguage".equals(this.getObjectEvent())))
		{
			String ssoUserId = (String)request.getSession().getAttribute(SSO_USER_ID_ATTR_NAME);
			return StringUtils.isBlank(ssoUserId) ? true : false;
		}
		if( "Login".equals(this.getObjectName()) && ("QuietLogon".equals(this.getObjectEvent())) || "CheckUser".equals(this.getObjectEvent()))
		{
			return true;
		}
		if( "Logout".equals(this.getObjectName()) && "LogOut".equals(this.getObjectEvent()))
		{
			return true;
		}
		return false;
	}
	
	/**
	 * 检查用户状态
	 * @author:GAOJING
	 * @date: 2008-11-04
	 * @param sessionId
	 * @funcionDescription:
	 */
	private void checkLoginStat(String sessionId) {
		String hql = "FROM LogonHis where sessionId = ? and logoutTime is not null and logoutType is not null";
		SQL sql = SQL.begin().sql(hql, sessionId).end();
		List txList = HibernateTemplateEx.getInstance().findByHQL(sql);
		if (txList.size() > 0) {
			removeAttr();
		}
	}
	/**
	 * 注销用户session
	 * @author:gaojing
	 * @date:Dec 4, 2008
	 * @funcionDescription:
	 */
	private void removeAttr() {
		try {
			HttpSession htps = getHttpSession();

			htps.removeAttribute("lockTaskId");
			htps.removeAttribute("sessionid");
			htps.removeAttribute("username");
			htps.removeAttribute("perspective");
//			htps.removeAttribute("logonhs");
//			htps.invalidate();
		} catch (Exception e) {
			logger.error("session is invalid");
		}
	}

	public Writer getOut() {
		if (out == null) {
			try {
				out = response.getWriter();
			} catch (Exception e) {
				throw Exceptions.source(e);
			}
		}
		return out;
	}

	public void setOut(Writer out) {
		this.out = out;
	}

	public WebObject getThisObj() {
		return thisObj;
	}

	public List getInterceptors() {
		return interceptors;
	}

	public void setInterceptors(List interceptors) {
		this.interceptors = interceptors;
	}

	public void setInterceptor(MethodInterceptor interceptor) {
		this.interceptors = new ArrayList(1);
		this.interceptors.add(interceptor);
	}

	public Object invokeAction() throws Throwable {
		return new ActionMethodInvocation(this, getObjectEvent(),
			getInterceptors()).proceed();
	}

	/*public void doCheckAuth() {
		if (checkAuth) {
			if(!AuthManager.checkAuth(getUserId(), getObjectName()))
				throw Exceptions.code("auth.err_no_priority").param(
						getObjectName()).param(getObjectEvent());
		}

	}*/

	public void doCheckEditAuth() {
		boolean isOk = CheckEditWebAction.checkOk(getUserId(),
				getPerspectiveId(), getObjectEvent());
		if (!isOk)
			throw Exceptions.code("auth.err_no_op_priority").param(
					getObjectName()).param(getObjectEvent());

	}

	public void setCheckAuth(boolean checkAuth) {
		this.checkAuth = checkAuth;
	}

	public void doCheckJobStatus() {
		String jobName = ActionController.getInstance().isJobRunning();
		if (jobName == null)
			return;
		if (getObjectName() != null
				&& "LOGOUT".equals(getObjectName().toUpperCase()))
			return;
		if (!WorkbenchService.getInstance().isAdministrator(
				getUserId4CheckJobStatus()))
			throw Exceptions.code("JobIsRunning").param(jobName);
	}

	public void setInited(boolean inited) {
		this.inited = inited;
	}

	public boolean isInited() {
		return inited;
	}

	public Log getLogger() {
		return logger;
	}

	public String getUserId4CheckJobStatus() {
		String userId = (String) request.getSession().getAttribute("username");
		if (userId == null)
			userId = request("userId").stringValue();
		if (userId == null)
			userId = (String)request.getSession().getAttribute(SSO_USER_ID_ATTR_NAME);
		if (userId == null)
			if(!"Home".equals(this.getObjectName())){
				throw new AuthenticateException("auth.err_invalid_user");
			}
			
		return userId;
	}

	public String getUserId() {
		String userId = (String) request.getSession().getAttribute("username");
		if (userId == null){
			if(!generateTokenLogin())
			throw new AuthenticateException("auth.err_invalid_user");
		}
		return userId;
	}
	
	public String getUserName() {
		String userId = (String) request.getSession().getAttribute("userLocalName");
		if (userId == null){
			if(!generateTokenLogin())
			throw new AuthenticateException("auth.err_invalid_user");
		}
		return userId;
	}

	public String getPerspectiveId() {
		String perspectiveId = this.request("perspectiveId").stringValue();
		if (perspectiveId != null) {
			return perspectiveId;
		}
		Perspective perspective = (Perspective) request.getSession()
				.getAttribute("perspective");
		if (perspective == null)
			throw new AuthenticateException("auth.err_invalid_perspective");
		return perspective.getId();
	}

	/*public Perspective resetPerspective() {
		String perspectiveId = this.request("perspectiveId").stringValue();
		Perspective sp = PerspectiveManager.getPerspective(perspectiveId);
		if (sp != null)
			request.getSession().setAttribute("perspective", sp);
		return sp;
	}*/

	public String getPositionId() {
		/*String positionId = request("positionId").stringValue();
		if (positionId != null)
			return positionId;
		positionId = (String) request.getAttribute("positionId");
		if (positionId == null)
			positionId = (String) getHttpSession().getAttribute("positionId");*/
		return (String)getHttpSession().getAttribute("positionId");
	}

	public HttpServletRequest getRequest() {
		return request;
	}

	public String getRequestURI() {
		return request.getRequestURI();
	}

	public String getReferer() {
		return request.getHeader(HTTP_REFERER_HEADER);
	}

	public HttpServletResponse getResponse() {
		return response;
	}

	public  HttpSession getHttpSession() {
		return request.getSession(true);
	}

	public void setRequest(HttpServletRequest request) {
		this.request = request;
		this.request.setAttribute(VAR_CONTEXT, this);
	}

	public void setResponse(HttpServletResponse response) {
		this.response = response;
	}

	public void setObjectEvent(String objectEvent) {
		this.objectEvent = objectEvent;
	}

	public String getObjectEvent() {
		return this.objectEvent;
	}

	public String getObjectName() {
		return thisObj.getName();
	}

	public void setWebflow(IWebflow webflow) {
		this.webflow = webflow;
	}

	public void setThisObj(WebObject thisObj) {
		this.thisObj = thisObj;
	}

	public void afterInit() {

	}

	public Object onBeforeAction() {
		// if(checkAuth)
		// doCheckAuth();
		if("Home".equals(getObjectName())
				||"Login".equals(getObjectName())||"AppLogin".equals(getObjectName())
				||"Logout".equals(getObjectName())) {
			;//do nothing;
		}else {
			getUserId();
		}
		handleLanguage();
		return null;
	}

	public Object onAfterAction(Object result) {
		return result;
	}

	public Object onError(Throwable t) {
		t.printStackTrace();
		throw Exceptions.source(t);
	}

	public void setTransientVar(String name, Object value) {
		request.setAttribute(name, value);
	}

	public RequestVariant request(String name) {
		return new RequestVariant(request.getParameterValues(name));
	}

	public List request() {
		Map paraMap = request.getParameterMap();
		List paramsList = new ArrayList(paraMap.keySet());
		return paramsList;
	}

	public Map requestParasMap() {
		return request.getParameterMap();

	}

	public Object getRequestValue(String name) {
		return request(name).objectValue();
	}

	public Map requestExistingVars(Collection names) {
		Map ret = new HashMap(names.size());
		Iterator it = names.iterator();
		while (it.hasNext()) {
			String name = (String) it.next();
			Object o = getRequestValue(name);
			if (o != null)
				ret.put(name, o);
		}
		return ret;
	}

	public Map requestAllVar() {
		List list = request();
		return this.requestExistingVars(list);

	}

	public Object finish() {
		Locale locale=(Locale)thisObj.get("Locale");
		if(locale!=null) {
			System.out.println(locale);
		}
		return webflow.getNextView(this, IWebflow.DISPATCH_METHOD_FORWARD,
				IWebflow.VIEW_DEFAULT);
	}

	public Object success() {
		handleLanguage();
		return finish();
	}

	public void handleLanguage() {
		String language="";
		if(getHttpSession()!=null) {
		   language=(String)getHttpSession().getAttribute("language");
		}
		Locale locale = WebContextLocaleUtils.setWebContextLocale(language);
		thisObj.put("Locale", locale);
	}


	public Object forward(String url) {
		return webflow.getNextView(this, IWebflow.DISPATCH_METHOD_FORWARD, url);
	}

	public Object redirect(String url) {
		return webflow
				.getNextView(this, IWebflow.DISPATCH_METHOD_REDIRECT, url);
	}

	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int page_size) {
		pageSize = page_size;
	}

	public Pager getPager() {
		String pagerName = request(PAGER_NAME).stripedStringValue(PAGER_NAME);
		Pager pager = (Pager) thisObj.get(pagerName);
		if (pager == null && logger.isDebugEnabled())
			logger.debug("web.err_missing_pager::" + getObjectName());
		return pager;
	}

	public void refreshPager() {
		Pager pager = getPager();
		if (pager != null)
			pager.refresh();
	}

	public Object actPageMoveFirst() {
		Pager pager = getPager();
		if (pager != null)
			pager.moveFirst();
		return finish();
	}

	public Object actPageMoveLast() {
		Pager pager = getPager();
		if (pager != null)
			pager.moveLast();
		return finish();
	}

	public Object actPageMoveNext() {
		Pager pager = getPager();
		if (pager != null)
			pager.moveNext();
		return finish();
	}

	public Object actPageMovePrev() {
		Pager pager = getPager();
		if (pager != null)
			pager.movePrev();
		return finish();
	}

	public Object actPageMoveTo() {
		Pager pager = getPager();
		int page = request(MOVE_TO_PAGE_NAME).intValue(1);
		if (pager != null)
			pager.moveTo(page);
		return finish();
	}

	public Object actItemMoveTo() {
		Pager pager = getPager();
		if (pager != null) {
			int itemPos = request(MOVE_TO_ITEM_NAME).intValue(1);
			pager.itemMoveTo(itemPos);
			// setTransientVar(ITEM_DATA_NAME,pager.getCurrentItem());
		}
		return finish();
	}
	
	protected void syncItemPos() {
		int itemPos = request(MOVE_TO_ITEM_NAME).intValue(-1);
		if (itemPos > 0) {
			Pager pager = getPager();
			if (pager != null) {
				pager.itemMoveTo(itemPos);
			}
		}
	}

	public Object actItemMoveFirst() {
		Pager pager = getPager();
		if (pager != null) {
			pager.itemMoveFirst();
			// setTransientVar(ITEM_DATA_NAME, pager.getCurrentItem());
		}
		return finish();
	}

	public Object actItemMoveLast() {
		Pager pager = getPager();
		if (pager != null) {
			pager.itemMoveLast();
		}
		return finish();
	}

	public Object actItemMovePrev() {
		Pager pager = getPager();
		if (pager != null) {
			pager.itemMovePrev();
		}
		return finish();
	}

	public Object actItemMoveNext() {
		Pager pager = getPager();
		if (pager != null) {
			pager.itemMoveNext();
		}
		return finish();
	}

	protected String mapFieldName(String fieldName) {
		return fieldName;
	}
   //////////////////add by guiling  2012.2.17 start
	public Pager getPager(String pageNme) {
		String pagerName = request(pageNme).stripedStringValue(pageNme);
		Pager pager = (Pager) thisObj.get(pagerName);
		if (pager == null && logger.isDebugEnabled())
			logger.debug("web.err_missing_pager::" + getObjectName());
		return pager;	
	}
	public Object actPageMoveNextO() {
		String pagerName = request("pageNme").stripedStringValue("pageNme");
		Pager pager = getPager(pagerName);
		if (pager != null)
			pager.moveNext();
		return finish();
	}
	public Object actPageMovePrevO() {
		String pagerName = request("pageNme").stripedStringValue("pageNme");
		Pager pager = getPager(pagerName);
		if (pager != null)
			pager.movePrev();
		return finish();
	}
	public Object actPageMoveToO() {
		String pagerName = request("pageNme").stripedStringValue("pageNme");
		Pager pager = getPager(pagerName);
		int page = request(MOVE_TO_PAGE_NAME).intValue(1);
		if (pager != null)
			pager.moveTo(page);
		return finish();
	}
	////////////end
	public Object actPageFilter() {
		Pager pager = getPager();
		if (pager == null)
			throw Exceptions.code("web.err_missing_pager");
		AbstractTablePageViewer viewer = (AbstractTablePageViewer) pager
				.getViewer();
		String filterField = request(FILTER_FIELD_NAME).stripedStringValue();
		if (filterField != null) {
			String filterValue = request(FILTER_VALUE_NAME)
					.stripedStringValue();
			if (filterValue == null) {
				viewer.clearFilters();
			} else {
				viewer.setFilter(mapFieldName(filterField), filterValue);
			}
		}
		pager.moveFirst();
		pager.refresh();
		return finish();
	}

	public Object actPageReorder() {
		Pager pager = getPager();
		if (pager == null)
			throw Exceptions.code("web.err_missing_pager");
		AbstractTablePageViewer viewer = (AbstractTablePageViewer) pager
				.getViewer();

		String orderField = request(ORDER_FIELD_NAME).stripedStringValue();
		if (orderField != null) {
			boolean asc = request(ORDER_VALUE_NAME).booleanValue(false);
			viewer.setOrder(mapFieldName(orderField), asc);
		}
		pager.moveFirst();
		return finish();
	}

	public void setEventResult(Object result) {
		request.setAttribute(VAR_EVENT_RESULT, result);
	}

	// ==================================================
	public String urlencode(String text) {
		try {
			return URLEncoder.encode(text, response.getCharacterEncoding());
		} catch (Exception e) {
			throw Exceptions.source(e);
		}
	}

	public void setContentType(String contentType) {
		this.response.setContentType(contentType);
	}

	public void setHeader(String header, String attach) {
		this.response.setHeader(header, attach);
	}

	public File saveUploadFile(String path, String inputName)
			throws DuplicateFileException, IOException {
		int maxPostSize = 800 * 1024 * 1024;
		return saveUploadFile(path, maxPostSize, "GBK", inputName);
	}

	public MultipartRequest getMultipartRequest(String path, boolean rename)
			throws DuplicateFileException, IOException {
		int maxPostSize = 800 * 1024 * 1024;
		return new MultipartRequest(getRequest(), path, maxPostSize, "UTF-8",
				new WBFileRenamePolicy(rename));
	}

	public File getUploadFile(MultipartRequest multi, String inputName) {
		return multi.getFile(inputName);
	}

	public File saveUploadFile(String path, int maxPostSize, String encoding,
			String inputName) throws DuplicateFileException, IOException {
		MultipartRequest multi = new MultipartRequest(getRequest(), path,
				maxPostSize, encoding, new WBFileRenamePolicy(false));
		File file = multi.getFile(inputName);
		return file;
	}

	public boolean getCheckEditAuth() {
		return checkEditAuth;
	}

	public void setCheckEditAuth(boolean checkEditAuth) {
		this.checkEditAuth = checkEditAuth;
	}

	public static Integer getLoginState() {
		if (loginState == null) {
			try {
				loginState = new Integer(Integer.parseInt(SysParamHandler
						.getInstance().getParamValue("LOGIN_CTL")));
			} catch (Exception e) {
				logger.error("No such parameter: LOGIN_CTL", e);
				loginState = new Integer(0);
			}
		}
		return loginState;
	}

	public static void setLoginState(Integer loginState) {
		WebContext.loginState = loginState;
	}

	
	protected String generateToken(String caseId,String userId){
		return token.generateToken(caseId,userId);
	}
	
	protected boolean isValidToken(String caseId,String userId,String _token){
		return token.isValidToken(caseId,userId, _token);
	}
	
	
	protected String validateTokenAndGenerateToken(String caseId,String userId,String _token){
		return token.validateTokenAndGenerateToken(caseId,userId, _token);
	}
	
	protected String validateApplyTokenAndGenerateToken(String caseId,String userId,String _token){
		return token.validateApplyTokenAndGenerateToken(caseId,userId, _token);
	}
	
	protected String getUserId(String caseId){
		return token.getUserId(caseId);
	}

	public void clearUserToken(String caseId, String userId) {
		token.clearUserToken(caseId, userId);
	}

}