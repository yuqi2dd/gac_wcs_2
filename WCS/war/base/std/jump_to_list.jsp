<%@page import="workbench.core.web.*,workbench.core.model.ds.*,java.net.*"%>
<%
IEngineURL $engineURL = WebEngine.getInstance().buildEngineURL(request,response);
String url = $engineURL.getPull().append("objectEvent","Query").append("noQuery","true").toString();
response.sendRedirect(url);
%>