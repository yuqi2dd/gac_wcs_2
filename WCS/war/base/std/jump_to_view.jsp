<%@page import="workbench.core.web.*,workbench.core.model.ds.*,java.net.*"%>
<%
WebObject thisObj = WebEngine.getInstance().getObject(request,response);
DataSourceMeta dsMeta = (DataSourceMeta)thisObj.get("dsMeta");
IEngineURL $engineURL = WebEngine.getInstance().buildEngineURL(request,response);
String url = $engineURL.getPull()
		.append("objectEvent","ViewDetail")
		.append(dsMeta.getPkField(),request.getAttribute("pkValue"))
		.toString();
response.sendRedirect(url);
%>