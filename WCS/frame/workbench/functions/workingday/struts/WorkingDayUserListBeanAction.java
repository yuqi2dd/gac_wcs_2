/*
 * Created on 2005¦~10¤ë8¤é
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.functions.workingday.struts;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.hibernate.criterion.Restrictions;

import workbench.core.db.SQL;
import workbench.functions.common.BaseDAO;
import workbench.functions.common.ListBean;
import workbench.functions.common.Perspective;
import workbench.functions.common.web.WorkbenchBaseAction;

/**
 * @author Administrator
 * 
 * TODO To change the template for this generated type comment go to Window -
 * Preferences - Java - Code Style - Code Templates
 */
public class WorkingDayUserListBeanAction extends WorkbenchBaseAction
{
	Log logger = LogFactory.getLog(getClass());
/*
	public ActionForward execute(ActionMapping mapping, ActionForm form,
			HttpServletRequest request, HttpServletResponse response) throws Exception
	{

		//request.setCharacterEncoding("GB2312");
		
		if (request.getSession().getAttribute("perspective") == null)
		{
			logger.warn("no perspective");
			return mapping.findForward("home");
		}
		//Perspective perspective = (Perspective) request.getSession().getAttribute("perspective");
        
		//String perspectivename = request.getParameter("perspectivename");
		String perspectivename = "WorkingDayUserPerspective";
		Perspective perspective = getPerspectiveManager().getPerspective(perspectivename);
		
		//String paras = request.getParameter("paras");
		
		SearchTemplate searchTemplate = (SearchTemplate) getPerspectiveManager().getBusinessModelManager()
						.getEntityInstance("SearchTemplate",
								perspective.getDefaultListBeanCriteria());
		SearchCriteria criteria = searchTemplate.getCriteria();
		
		System.out.println(request.getSession().toString());
		String userId = (String)request.getSession().getAttribute("username");
		if (userId == null){
			logger.error("userId is null!");
			return new ActionForward(perspective.getListBeanPage(), false);
		}
		String orgName = request.getParameter("orgid");
		
		SimpleCriterion criterion;
		if (orgName == null)
			orgName = getOrgNameByUserId(userId);
			//criterion = Restrictions.createSimpleCriterion("", "userName", Restrictions.OPR_IN, getUserIds(userId), Restrictions.TYPE_STRING);
		
		criterion = Restrictions.createSimpleCriterion("", "userName", Restrictions.OPR_IN, getUserIdsByOrgName(orgName), Restrictions.TYPE_STRING);
		criteria.setCriterion(criterion);
		
		ListBean listBean = perspective.createListBean(criteria);
		
		perspective.setListBean(listBean);

		String operation = request.getParameter("operation");
		
		logger.info(operation);
		String selectIndex = request.getParameter("selectindex");
		if (selectIndex == null)
			selectIndex = "0";
		
		System.out.println(userId);
		request.setAttribute("selectIndex", selectIndex);
		request.setAttribute("orgName", orgName);
		request.setAttribute("org", getOrg(userId));
		request.setAttribute("listBean", perspective.getListBean());
       
		System.out.println("perspective.getListBeanPage() = " + perspective.getListBeanPage());
		//return new ActionForward(perspective.getListBeanPage(), false);
		return new ActionForward("/entity/WorkingDayManage.jsp", false);
	}
	
	private Map getOrg(String userId){
		SQL sql = SQL.begin().sql("SELECT O.CLASS_CODE FROM SM_ORG O, SM_USERINFO U ")
							 .sql("WHERE O.ORG_ID = U.ORG_ID ")
							 .sql("AND U.USER_ID = ?", userId)
							 .end();

		Map m = new BaseDAO().createJdbcTemplate().findFirst(sql);
		if (m == null)
			return null;

		String classCode = m.get("CLASS_CODE").toString();

		sql = SQL.begin().sql("SELECT ORG_ID, ORG_NAME FROM SM_ORG ")
						 .sql("WHERE CLASS_CODE LIKE ? ORDER BY ORG_NAME", classCode + "%")
						 .end();
		List l = new BaseDAO().createJdbcTemplate().find(sql);
		if (l.size() == 0)
			return null;

		Iterator iterator = l.iterator();

		String[] orgNames = new String[l.size()];
		String[] orgIds = new String[l.size()];
		int i = 0;

		while (iterator.hasNext())
		{
			m = (Map)iterator.next();
			System.out.println(m.get("ORG_NAME"));
			orgNames[i] = m.get("ORG_NAME").toString();
			orgIds[i] = m.get("ORG_ID").toString();
			
			System.out.println(m.get("ORG_NAME").toString());
			System.out.println(m.get("ORG_ID").toString());
			System.out.println("orgNames[] = " + i + orgNames[i]);
			System.out.println("orgIds[i] = " + i + orgIds[i]);
			i++;
		}
		Map resultM = new HashMap();
		resultM.put("name", orgNames);
		resultM.put("id", orgIds);
		
		return resultM;
	}

	private String[] getUserIdsByOrgName(String orgName)
	{
		SQL sql = SQL.begin().sql("SELECT USER_ID FROM SM_USERINFO ")
							 .sql("WHERE ORG_ID IN ")
							 .sql("(SELECT ORG_ID FROM SM_ORG ")
							 .sql("WHERE ORG_NAME= ?)", orgName)
							 .end();
		List l = new BaseDAO().createJdbcTemplate().find(sql);
		if (l.size() == 0)
			return new String[] {""};
		
		Iterator iterator = l.iterator();
		
		String[] userNames = new String[l.size()];
		int i = 0;
		Map m;
		while (iterator.hasNext())
		{
			m = (Map)iterator.next();
			m.get("USER_ID");
			System.out.println(m.get("USER_ID"));
			userNames[i++] = (String)m.get("USER_ID");
		}
		return userNames;
	}
	
	
	private String[] getUserIds(String userId){
		//JdbcTemplateEx jt = new BaseDAO().createJdbcTemplate();
		SQL sql = SQL.begin().sql("SELECT O.CLASS_CODE FROM SM_ORG O, SM_USERINFO U ")
							 .sql("WHERE O.ORG_ID = U.ORG_ID ")
							 .sql("AND U.USER_ID = ?", userId)
		 					 .end();
		
		Map m = new BaseDAO().createJdbcTemplate().findFirst(sql);
		if (m == null)
			return new String[] {""};
		
		String classCode = m.get("CLASS_CODE").toString();
		
		sql = SQL.begin().sql("SELECT USER_ID FROM SM_USERINFO ")
						 .sql("WHERE ORG_ID IN ")
						 .sql("(SELECT ORG_ID FROM SM_ORG ")
						 .sql("WHERE CLASS_CODE LIKE ?)", classCode + "%")
						 .end();
		List l = new BaseDAO().createJdbcTemplate().find(sql);
		if (l.size() == 0)
			return new String[] {""};
		
		Iterator iterator = l.iterator();
		
		String[] userNames = new String[l.size()];
		int i = 0;
		
		while (iterator.hasNext())
		{
			m = (Map)iterator.next();
			m.get("USER_ID");
			System.out.println(m.get("USER_ID"));
			userNames[i++] = (String)m.get("USER_ID");
		}
		return userNames;
	}
	
	private String getOrgNameByUserId(String userId)
	{
		SQL sql = SQL.begin().sql("SELECT O.ORG_NAME FROM SM_ORG O, SM_USERINFO U ")
							 .sql("WHERE O.ORG_ID = U.ORG_ID ")
							 .sql("AND U.USER_ID = ?", userId)
							 .end();

		Map m = new BaseDAO().createJdbcTemplate().findFirst(sql);
		if (m == null)
			return null;

		return m.get("ORG_NAME").toString();
	}*/
}
