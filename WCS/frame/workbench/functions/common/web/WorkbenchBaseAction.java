package workbench.functions.common.web;

import org.apache.struts.action.Action;

/**
 * <p>Looks up the Spring WebApplicationContext via the ServletContext
 * and obtains the PerspectiveManager instance from it, making it
 * available to subclasses via a protected getter method.
 *
 *
 * @author Mathew Lee
 * @since 07.10.2005
 * @see #getPerspectiveManager
 * @see org.springframework.web.struts.ActionSupport
 */
public abstract class WorkbenchBaseAction extends Action  
{
	/*
    protected final Log logger = LogFactory.getLog(getClass());

    private PerspectiveManager perspectiveManager = null;
    
    //private BusinessModelManager businessModelManager = null;
    
    private WorkflowManager workflowManager = null;
    
	public void setServlet(ActionServlet actionServlet) {
		super.setServlet(actionServlet);
		if (actionServlet != null) {
//			ServletContext servletContext = actionServlet.getServletContext();
//			WebApplicationContext wac = WebApplicationContextUtils.getRequiredWebApplicationContext(servletContext);
			this.perspectiveManager = (PerspectiveManager) getBean("perspectiveManager");
			this.businessModelManager = (BusinessModelManager) getBean("businessModelManager");
			//this.workflowManager = (WorkflowManager) getBean("workflowManager");
		}
	}
	
	protected Object getBean(String name)
	{
		return BeanLoader.getBean(name);
	}
	
	protected PerspectiveManager getPerspectiveManager()
	{
	    return perspectiveManager;
	}
	
	protected BusinessModelManager getBusinessModelManager()
	{
		return businessModelManager;
	}
	
	protected WorkflowManager getWorkflowManager()
	{
		return workflowManager;
	}
	
	protected String getUserId(HttpServletRequest request) throws AuthenticateException{
		HttpSession session = request.getSession();
		String sessionId = (String) session.getAttribute("sessionid");
		UserSession userSession = SessionManager.getSession(sessionId);
		if(userSession == null)
			throw new AuthenticateException("auth.err_invalid_user");
		return userSession.getUserName();
	}

	protected ActionForward throwError(String errorMessage, ActionMapping mapping, HttpServletRequest request)
	{
        request.setAttribute("message", errorMessage);
        return mapping.findForward("failure");	    
	}
	
	public DataSourceMeta getSourceMeta(String entityclass)
	{
		try{
			DataSourceMeta temp=DataSourceMeta.loadByName(entityclass);
			return temp;
		}
		catch(Exception e)
		{
			e.printStackTrace();
			System.err.println("File not found:"+entityclass+"new.xml");
			return null;
		}
		
	}
	public SQL getSQL(String sqlname,List params)
	{
		SQLMapService sqls=(SQLMapService)this.getBean("sqlMapService");
		return sqls.getSQL(sqlname,params);
	}

	
	public void checkAuth(HttpServletRequest request)
	{
		String userId = getUserId(request);
		Perspective p = (Perspective) request.getSession().getAttribute("perspective");
		if(p==null)
			throw new AuthenticateException("auth.err_invalid_user");
		
		IActionAuth auth = (IActionAuth) getBean("defaultActionAuth");
		if(!auth.canAccess(userId,p.getName()))
			throw new AuthenticateException("auth.err_no_priority");
	}

	public SQL getSQL(String sqlname,List params,HashMap paras)
	{
		SQLMapService sqls=(SQLMapService)this.getBean("sqlMapService");
		return sqls.getSQL(sqlname,params,paras);
	}
*/
}
