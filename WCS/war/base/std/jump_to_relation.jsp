<%@page import="workbench.core.web.*,workbench.core.web.*,workbench.core.model.ds.*,java.net.*"%>
<%
WebObject thisObj = WebEngine.getInstance().getObject(request,response);
DataSourceMeta dsMeta = (DataSourceMeta)thisObj.get("dsMeta");
EntityRelation relation = (EntityRelation)request.getAttribute("relation");

IEngineURL $engineURL = WebEngine.getInstance().buildEngineURL(request,response);
String url = $engineURL.getPull()
	.append("objectEvent","ViewRelation")
	.append(dsMeta.getPkField(), request.getAttribute("pkValue"))
	.append("relation",relation.getName())
	.append("noQuery","true")
	.toString();
response.sendRedirect(url);
%>