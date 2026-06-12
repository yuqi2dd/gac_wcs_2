
package workbench.apps.cc.functions.rules;

import workbench.core.web.DaoWebAction;


/**
 * @author Tao Rong
 */

public class OpenRuleRepWebAction extends DaoWebAction
{
	public Object actOpenRuleRep()
	{
		
		return success();
	}
	
	
	
	
//   ***************** start********************************  
/*
	public ActionForward execute(ActionMapping mapping, ActionForm form,
			HttpServletRequest request, HttpServletResponse response)
			throws Exception
	{
		WebBuilder builder = WebBuilder.getInstance(request);
		ClassLoader classLoader = this.getClass().getClassLoader();
		IlrXmlStorageManager.setClassLoader(classLoader);
		HttpSession session = request.getSession();
		
		boolean lockingEnabled = false;

		IlrRepository rep = new IlrBrmRepository();
		rep.setClassLoader(classLoader);
		IlrPersistenceHandler handler;

		IlrConnectionProvider provider = new WorkbenchDBProvider();
		IlrDbPersistenceHandler.setConnectionProvider(provider);
		IlrDbPersistenceHandler dbhandler = new IlrDbPersistenceHandler(rep);
		// = new IlrDbPersistenceHandler(rep, url, login, password, driver,
		// vendor);
		dbhandler.open();
		handler = dbhandler;

		SessionListener.register(session, rep);
		rep.setPersistenceHandler(handler);
		IlrPersistenceManager pmgr = rep.getPersistenceManager();
		pmgr.getLockManager().setLockingEnabled(lockingEnabled);
		try
		{
			pmgr.loadRepository(false);
		} catch (IlrRepException e)
		{
			throw new ServletException(e);
		}
		builder.setCurrentRepository(rep);
		String projectName = request.getParameter("project");
		IlrProject project = null;
		if (projectName != null)
		{
			project = (IlrProject) rep.findElement(projectName);
		}
		if (project == null)
		{
			Iterator it = rep.content();
			while (it.hasNext())
			{
				Object obj = it.next();
				if (obj instanceof IlrProject)
				{
					project = (IlrProject) obj;
					break;
				}
			}
		}
		if (project == null)
		{
			// Creates a project.
			project = IlrProject.createProject(rep.getDefaultExtent());
		}

		builder.setCurrentProject(project);
		if (pmgr.getLockManager().isLockingEnabled() && !lockingEnabled)
		{
			return new ActionForward("/rulebuilder/startup/repLocked.jsp");
		} else if (lockingEnabled)
		{
			return new ActionForward("/rulebuilder/startup/lockingEnabled.jsp");
		} else
		{
			return new ActionForward("/rulebuilder/jsp/main.jsp");
		}
	}*/
//  ***************** end********************************  
}
