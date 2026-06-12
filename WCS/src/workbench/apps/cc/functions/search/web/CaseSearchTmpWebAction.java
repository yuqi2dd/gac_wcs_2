package workbench.apps.cc.functions.search.web;

import workbench.core.web.DaoWebAction;

/**
 * @author Xu Ning
 * 
 * TODO To change the template for this generated type comment go to Window -
 * Preferences - Java - Code Style - Code Templates
 */
public class CaseSearchTmpWebAction extends DaoWebAction {
	/*
	 * @actCaseSearchTmp
	 * initialize search template
	 */
	public Object actCaseSearchTmp()
	{
		
		return success();
	}
	//********************************start*************************************
    public static String DEF_CASE_ID="0000000010";//案件精确查询模板ID
    public static String DEF_CASE_MH_ID="0000000030";//案件模糊查询模板ID
    public static String DEF_TASK_ID="0000000020";//任务精确查询模板ID
    public static String DEF_TASK_MH_ID="0000000040";//任务模糊查询模板ID
   
	/*public ActionForward execute(ActionMapping mapping, ActionForm form,
			HttpServletRequest request, HttpServletResponse response)
			throws Exception {
		//request.setCharacterEncoding("GB2312");
		if (request.getSession().getAttribute("perspective") == null) {
			return mapping.findForward("home");
		}
		Perspective perspective = (Perspective) request.getSession()
				.getAttribute("perspective");
        
        String operation = (String) request.getParameter("operation");
		String search=(String) request.getParameter("search");
        String modelTypeID=(String)request.getParameter("selectTemplate");  
        if (operation == null)
            operation = "";
        
         
        String modelType=search;
        if(modelTypeID!=null)
        	search=modelTypeID;
        else if("SEARCH_CASE".compareTo(search)==0)
        {
       
        	search=DEF_CASE_ID;
        }
        else if("SEARCH_CASE_MH".compareTo(search)==0)
        {
        	
        	search=DEF_CASE_MH_ID;
        }
        else if("SEARCH_TASK".compareTo(search)==0)
        {
        	
        	search=DEF_TASK_ID;
        }
        else if("SEARCH_TASK_MH".compareTo(search)==0)
        {
        	
        	search=DEF_TASK_MH_ID;
        }

        if (!operation.equalsIgnoreCase("opensearch"))
        {
            return mapping.findForward("error");
        }
        
		request.setAttribute("operation", operation);
		
		CodeTable codetable1 = (CodeTable) (this.getPerspectiveManager()
 					.getBusinessModelManager().getEntityInstance(
 					"CodeTable", search, 0));
        //从文件CaseSearch.xml中进行该模板的初始化
		//if("defaultCase".equals(search))
			//search=defaultID;
		
		if(codetable1.getFields(search))
	   { 
		
			String positionid=request.getParameter("positionId");
			request.setAttribute("positionId",positionid);
			codetable1.setPostitionid(positionid);
			request.getSession().setAttribute("searchColumns",codetable1.getSelectColumns());
		
		request.getSession().setAttribute("searchTemplate",codetable1);
		request.setAttribute("searchType",codetable1.getSearchType());
		
		request.setAttribute("modelTypeID",search);
		String searchTemplatesPage=perspective.getSearchTemplatesPage();
        CodeTableService ctService=(CodeTableService)this.getBean("codeTableService");
		List list=ctService.getAllSearchModel(modelType);
		request.setAttribute("modelList",list);
		request.setAttribute("search",modelType);
		request.setAttribute("ctMap",this.getEnumMetaMap());
        if(searchTemplatesPage!=null&&searchTemplatesPage.length()!=0)
		  return new ActionForward(perspective.getSearchTemplatesPage(),false);
	   }
		return mapping.findForward("error");
		
	}	
	public EnumMeta getEnumMetaByname(String name)
	{
		return EnumLoader.getInstance().loadByName(name);
	}
	public Map getEnumMetaMap()
	{
		String[]metaName=new String[3];
		metaName[0]="a1.ACCOUNT_REASON_CODE";
		metaName[1]="a1.CARD_TYPE";
		metaName[2]="a1.RULE_CATEGORY";
		Map enmap=new HashMap();
		
		for(int i=0;i<3;i++)
		{
			//enmap.put(this.getEnumMetaByname(metaName[i]));
			//enmap.put(metaName[0],this.getEnumMetaByname(metaName[0]));
			//new HashMap();
			List list=this.getEnumMetaByname(metaName[i]).getData();
			enmap.put(metaName[i],list);
		}
		return enmap;
	}
//	********************************end*************************************/

}
