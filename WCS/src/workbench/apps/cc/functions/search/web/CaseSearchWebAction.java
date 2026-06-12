package workbench.apps.cc.functions.search.web;

import workbench.core.web.DaoWebAction;

/**
 * @author Xu Ning 
 */
public class CaseSearchWebAction extends DaoWebAction {
	/*
	 * @actCaseSearch
	 * filter conditions and search result
	 */
	public Object actCaseSearch() {

		return success();
	}

	/*
	 * public ActionForward execute(ActionMapping mapping, ActionForm form,
	 * HttpServletRequest request, HttpServletResponse response) throws
	 * Exception { //request.setCharacterEncoding("GB2312"); String operation =
	 * (String) request.getParameter("operation"); String username = (String)
	 * request.getSession().getAttribute("username"); // SessionManager
	 * request.setAttribute("searchType",request.getParameter("searchType")); if
	 * (operation == null) operation = "";
	 * 
	 * 
	 * //如果是新创建查询模板 if(operation.compareTo("new")==0) return new
	 * ActionForward("/WEB-INF/jsp/struts/cm/selectTemplate.jsp",false);
	 * Perspective perspective = (Perspective) request.getSession()
	 * .getAttribute("perspective");
	 * 
	 * 
	 * 
	 * 
	 * 
	 * if(perspective==null) { return mapping.findForward("home"); }
	 * 
	 * //根据operation的不同进行查询 if(operation.compareTo("search")!=0) { if
	 * (operation.equalsIgnoreCase("nextPage")) { perspective.nextListPage(); }
	 * else if (operation.equalsIgnoreCase("previousPage")) {
	 * perspective.previousListPage(); } else if
	 * (operation.equalsIgnoreCase("gotoPage")) { String pageNum =
	 * request.getParameter("pageNum"); if (pageNum != null) { try { int page =
	 * Integer.parseInt(pageNum); perspective.gotoListPage(page); } catch
	 * (NumberFormatException numberFormatException) { return
	 * throwError(numberFormatException.getMessage(), mapping, request); } }//if
	 * (pageNum != null) else { return throwError("Page number not set, cannot
	 * change page.", mapping, request); } }//if
	 * (operation.equalsIgnoreCase("gotoPage"))
	 * request.setAttribute("listBean",perspective.getListBean()); return new
	 * ActionForward(perspective.getListBeanPage(), false);
	 * }//if(operation.compareTo("search")!=0)
	 * 
	 * 
	 * 
	 * if("SearchModelMHPerspective".equals(perspective.getName())) return
	 * handleLikeSelect(request,perspective,mapping); else return
	 * this.handleSelect(request,perspective,mapping);
	 *  } public ActionForward handleLikeSelect(HttpServletRequest
	 * request,Perspective perspective,ActionMapping mapping)throws Exception {
	 * logger.info("Request.getParameterNames()"); Enumeration temp =
	 * request.getParameterNames();
	 * 
	 * Hashtable
	 * columns=(Hashtable)(request.getSession().getAttribute("searchColumns"));
	 * Hashtable data=new Hashtable();
	 * 
	 * if(columns==null||columns.size()==0)
	 * System.out.println("会话中的searchColumns为空了");
	 * 
	 * String SelectRange=null; List isInclude=new ArrayList(); while
	 * (temp.hasMoreElements()) { String key = (String) temp.nextElement();
	 * String value = request.getParameter(key); //logger.info("the key1:" + key + "
	 * the value1:" + value); if(key.compareTo("queue")==0) { SelectRange=value; }
	 * else if(key.endsWith("Box")&&value.compareTo("1")==0) { //处理checkbox
	 * 类型的数据,而且被选中了 int aIndex=key.lastIndexOf("Box");
	 * value=key.substring(0,aIndex); isInclude.add(value); } }
	 * temp=request.getParameterNames(); while (temp.hasMoreElements()) { String
	 * key = (String) temp.nextElement(); String value =
	 * request.getParameter(key); value=value.replace('*','%');
	 * if(columns.containsKey(key)) { if(!isInclude.contains(key)) {
	 * //如果用户没有选中,则置空. value=""; } data.put(key,value); }
	 *  } //单独处理积分区间值 String start=request.getParameter("1a1.RULE_SCORECARD");
	 * String end=request.getParameter("2a1.RULE_SCORECARD"); String
	 * startFlag=request.getParameter("startFlag"); //
	 * System.out.println("startFlag: "+startFlag); String
	 * endFlag=request.getParameter("endFlag"); boolean hasStart=false; boolean
	 * hasEnd=false; if(start!=null&&start.trim().length()>0) { hasStart=true; }
	 * if(end!=null&&end.trim().length()>0) { hasEnd=true; } /*
	 * if(isInclude.contains("a1.RULE_SCORECARD")) { if(start!=null&&end==null) {
	 * start=startFlag+"to_number('"+start+"')";
	 * //start=">to_number('"+start+"')"; data.put("a1.RULE_SCORECARD",start); }
	 * else if(start==null&&end!=null) { end=endFlag+"to_number('"+end+"')";
	 * //end=">to_number('"+end+"')"; data.put("a1.RULE_SCORECARD",end); } else
	 * if(start!=null&&end!=null) {
	 * 
	 * 
	 * start=startFlag+"to_number('"+start+"')";
	 * end=endFlag+"to_number('"+end+"')";
	 * 
	 * start=start+" and to_number(a1.RULE_SCORECARD) "+end;
	 * data.put("a1.RULE_SCORECARD",start); } }
	 * if(isInclude.contains("a1.RULE_SCORECARD")) { if(hasStart&&!hasEnd)
	 * //if(start!=null&&end==null) {
	 * 
	 * start=startFlag+"[[to_number]]('"+start+"')";
	 * //start=">to_number('"+start+"')"; data.put("a1.RULE_SCORECARD",start); } //
	 * else if(start==null&&end!=null) else if(!hasStart&&hasEnd) {
	 * 
	 * end=endFlag+"[[to_number]]('"+end+"')"; //end=">to_number('"+end+"')";
	 * data.put("a1.RULE_SCORECARD",end); } //else if(start!=null&&end!=null)
	 * else if(hasStart&&hasEnd) {
	 * 
	 * 
	 * start=startFlag+"[[to_number]]('"+start+"')";
	 * end=endFlag+"[[to_number]]('"+end+"')"; //end=">to_number('"+end+"')";
	 * //start="<to_number('"+start+"')";
	 * 
	 * start=start+" and [[to_number]](a1.RULE_SCORECARD) "+end;
	 * data.put("a1.RULE_SCORECARD",start); } }
	 * 
	 * 
	 * 
	 * 
	 * CodeTable codetable=(CodeTable)
	 * (request.getSession().getAttribute("searchTemplate")); // List
	 * datalist=null; ListBean listbean=null; if(codetable!=null) {
	 * codetable.setSelectColumns(data);
	 * codetable.setIsExtra(SelectRange);//设置查询范围 String
	 * userid=(String)(request.getSession().getAttribute("username"));
	 * 
	 * if(userid==null) return mapping.findForward("error");
	 * codetable.setUserID(userid); //datalist=codetable.getDataList_MH();
	 * listbean=new
	 * NewListBean(codetable.getDataList_MH(),perspective.getItemsPerPage()); }
	 * //获取 //ListBean listbean=new
	 * ListBean(datalist,perspective.getItemsPerPage(),true,perspective.getDefaultOrder()); //
	 * ListBean listbean=new
	 * ListBean(datalist,codetable.getItemsPerpage(),true,perspective.getDefaultOrder());
	 * perspective.setListBean(listbean);
	 * 
	 * 
	 * //request.setAttribute("operation", operation);
	 * request.setAttribute("listBean",listbean);
	 * request.getSession().setAttribute("perspective",perspective);
	 * request.getSession().setAttribute("returnColumns",codetable.getColumns());
	 * List ret_col=new ArrayList();
	 * copyHashtable(ret_col,codetable.getColumns(),codetable.getSearchType());
	 * request.getSession().setAttribute("returnColList",ret_col);
	 * request.setAttribute("searchType",codetable.getSearchType());
	 * //columnsize 表示需要显示的字段数 String
	 * size=String.valueOf(codetable.getColumns().size());
	 * request.getSession().setAttribute("columnsize",size);
	 * System.out.println("the columns is:"+size); return new
	 * ActionForward(perspective.getListBeanPage(), false); } public
	 * ActionForward handleSelect(HttpServletRequest request,Perspective
	 * perspective,ActionMapping mapping)throws Exception {
	 * logger.info("Request.getParameterNames()"); Enumeration temp =
	 * request.getParameterNames();
	 * 
	 * Hashtable
	 * columns=(Hashtable)(request.getSession().getAttribute("searchColumns"));
	 * Hashtable data=new Hashtable(); //String[] displayColumns=null;
	 * if(columns==null||columns.size()==0)
	 * System.out.println("会话中的searchColumns为空了"); boolean extrasql=false;
	 * String SelectRange=null; List isInclude=new ArrayList(); while
	 * (temp.hasMoreElements()) { String key = (String) temp.nextElement();
	 * String value = request.getParameter(key); //logger.info("the key1:" + key + "
	 * the value1:" + value); if(key.compareTo("queue")==0) { SelectRange=value; }
	 * else if(key.endsWith("Box")&&value.compareTo("1")==0) { //处理checkbox
	 * 类型的数据,而且被选中了 int aIndex=key.lastIndexOf("Box");
	 * value=key.substring(0,aIndex); isInclude.add(value); } }
	 * temp=request.getParameterNames(); while (temp.hasMoreElements()) { String
	 * key = (String) temp.nextElement(); String value =
	 * request.getParameter(key); //value=value.replace('*','%');
	 * if(columns.containsKey(key)) { if(!isInclude.contains(key)) {
	 * //如果用户没有选中,则置空. value=""; } data.put(key,value); }
	 *  } //单独处理积分区间值 String start=request.getParameter("1a1.RULE_SCORECARD");
	 * String end=request.getParameter("2a1.RULE_SCORECARD"); boolean
	 * hasStart=false; boolean hasEnd=false;
	 * if(start!=null&&start.trim().length()>0) { hasStart=true; }
	 * if(end!=null&&end.trim().length()>0) { hasEnd=true; } String
	 * startFlag=request.getParameter("startFlag"); //
	 * System.out.println("startFlag: "+startFlag); String
	 * endFlag=request.getParameter("endFlag");
	 * 
	 * if(isInclude.contains("a1.RULE_SCORECARD")) { if(hasStart&&!hasEnd)
	 * //if(start!=null&&end==null) {
	 * 
	 * start=startFlag+"[[to_number]]('"+start+"')";
	 * //start=">to_number('"+start+"')"; data.put("a1.RULE_SCORECARD",start); } //
	 * else if(start==null&&end!=null) else if(!hasStart&&hasEnd) {
	 * 
	 * end=endFlag+"[[to_number]]('"+end+"')"; //end=">to_number('"+end+"')";
	 * data.put("a1.RULE_SCORECARD",end); } //else if(start!=null&&end!=null)
	 * else if(hasStart&&hasEnd) {
	 * 
	 * 
	 * start=startFlag+"[[to_number]]('"+start+"')";
	 * end=endFlag+"[[to_number]]('"+end+"')"; //end=">to_number('"+end+"')";
	 * //start="<to_number('"+start+"')";
	 * 
	 * start=start+" and [[to_number]](a1.RULE_SCORECARD) "+end;
	 * data.put("a1.RULE_SCORECARD",start); } }
	 * 
	 * 
	 * 
	 * 
	 * CodeTable codetable=(CodeTable)
	 * (request.getSession().getAttribute("searchTemplate")); List
	 * datalist=null; ListBean listbean=null; if(codetable!=null) {
	 * codetable.setSelectColumns(data);
	 * codetable.setIsExtra(SelectRange);//设置查询范围 String
	 * userid=(String)(request.getSession().getAttribute("username"));
	 * 
	 * if(userid==null) return mapping.findForward("error");
	 * codetable.setUserID(userid); //datalist=codetable.getDataList();
	 * listbean=new
	 * NewListBean(codetable.getDataList(),perspective.getItemsPerPage()); }
	 * //获取 //ListBean listbean=new
	 * ListBean(datalist,perspective.getItemsPerPage(),true,perspective.getDefaultOrder());
	 * //ListBean listbean=new
	 * ListBean(datalist,codetable.getItemsPerpage(),true,perspective.getDefaultOrder());
	 * perspective.setListBean(listbean);
	 * 
	 * 
	 * //request.setAttribute("operation", operation);
	 * request.setAttribute("listBean",listbean);
	 * request.getSession().setAttribute("perspective",perspective); List
	 * ret_col=new ArrayList();
	 * copyHashtable(ret_col,codetable.getColumns(),codetable.getSearchType());
	 * request.getSession().setAttribute("returnColList",ret_col);
	 * request.getSession().setAttribute("returnColumns",codetable.getColumns());
	 * request.setAttribute("searchType",codetable.getSearchType());
	 * //columnsize 表示需要显示的字段数 String
	 * size=String.valueOf(codetable.getColumns().size());
	 * request.getSession().setAttribute("columnsize",size);
	 * System.out.println("the columns is:"+size); return new
	 * ActionForward(perspective.getListBeanPage(), false); //return new
	 * ActionForward("/WEB-INF/jsp/struts/SearchModel/CaseSearchListBean.jsp",
	 * false); } public void copyHashtable(List list,Hashtable copiedH,String
	 * searchType) { Enumeration e_keys=copiedH.keys(); String key=null;
	 * while(e_keys.hasMoreElements()) { key=(String)e_keys.nextElement();
	 * key=key.replace('.','_'); list.add(key); }
	 * if("CollectionCase".equals(searchType)) { list.add("history_tag"); } }
	 */
}
