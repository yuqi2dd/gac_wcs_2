/*
 * Created on 2005¦~10¤ë8¤é
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.functions.workingday.struts;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import workbench.functions.common.ListBean;
import workbench.functions.common.Perspective;
import workbench.functions.common.web.WorkbenchBaseAction;

/**
 * @author Administrator
 * 
 * TODO To change the template for this generated type comment go to Window -
 * Preferences - Java - Code Style - Code Templates
 */
public class WorkingDayListBeanAction extends WorkbenchBaseAction
{
	Log logger = LogFactory.getLog(getClass());

	/*public ActionForward execute(ActionMapping mapping, ActionForm form,
			HttpServletRequest request, HttpServletResponse response) throws Exception
	{

		//request.setCharacterEncoding("GB2312");
		if (request.getSession().getAttribute("perspective") == null)
		{
			logger.warn("no perspective");
			return mapping.findForward("home");
		}
		//Perspective perspective = (Perspective) request.getSession().getAttribute("perspective");
        
		//
		//String perspectivename = request.getParameter("perspectivename");
		final String perspectivename = "WorkingDayPerspective";
		Perspective perspective = getPerspectiveManager().getPerspective(perspectivename);
		
		SearchTemplate searchTemplate = (SearchTemplate) getPerspectiveManager().getBusinessModelManager()
						.getEntityInstance("SearchTemplate",
								perspective.getDefaultListBeanCriteria());
		SearchCriteria criteria = searchTemplate.getCriteria();
		ListBean listBean = perspective.createListBean(criteria);
		perspective.setListBean(listBean);
		//
		
		
		String operation = request.getParameter("operation");
		logger.info(operation);
		String pageNum = request.getParameter("pageNum");
		String node = request.getParameter("node");
		String parent = request.getParameter("parent");
		
		request.setAttribute("listBean", perspective.getListBean());
		/*
		if (operation.equalsIgnoreCase("selectTreeNode"))
		{
			System.out.println("selectTreeNode");
			perspective.selectTreeNode(node, parent);
			System.out.println("node=" + node.toString() + ", parent=" + parent.toString());
		} else if (operation.equalsIgnoreCase("nextPage"))
		{
			perspective.nextListPage();
		} else if (operation.equalsIgnoreCase("previousPage"))
		{
			perspective.previousListPage();
		} else if (operation.equalsIgnoreCase("gotoPage"))
		{
			if (pageNum != null)
			{
				try
				{
					int page = Integer.parseInt(pageNum);
					perspective.gotoListPage(page);
				} catch (NumberFormatException numberFormatException)
				{
					return throwError(numberFormatException.getMessage(), mapping, request);
				}
			} else
			{
				return throwError("Page number not set, cannot change page.", mapping, request);
			}
		}
		
		
		
		
		if (operation.equals("selectAll"))
		{
			ListNode temp = new ListNode();
			System.out.println("11111111111111111111111111111111111");
			String TreeString = temp.ListBeanToTreeString(perspective.getListBean(), perspective);
			System.out.println("11111111111111111111111111111111111" + TreeString);
			request.setAttribute("TreeString", TreeString);
		} else if (!operation.equals("searchbyclass"))
		{
			request.setAttribute("listBean", perspective.getListBean());
			String layout = perspective.getLayoutType();
			
			if (layout.equalsIgnoreCase("fulllayout"))
			{
				
			} else if (layout.equalsIgnoreCase("treeContentLayout")
					|| layout.equalsIgnoreCase("contentOnlyLayout"))
			{
				List datalist=perspective.getListBean().getPageData();
				if(datalist.size()!=0)	
				{
					String[] array = (String[]) (perspective.getListBean().getPageData().get(0));
					return new ActionForward("/content.do?mode=view&operation=open&entityClassName="
							+ array[1] + "&entityId=" + array[0], false);
				}
				else
					return new ActionForward("/WEB-INF/jsp/struts/StaticContent.jsp", false);
				
			}
		}
		
		//return new ActionForward(perspective.getListBeanPage(), false);
		return new ActionForward("/WEB-INF/jsp/struts/workingdayentity/WorkingDayManage.jsp", false);
		
	}*/
}
