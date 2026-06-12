<%@page import="workbench.functions.common.services.*" %>
<%@page import="java.util.*" %>
<%
	String[] secArr = (String[])request.getParameterValues("sec");
	int sec = Integer.parseInt(secArr[0]);
	int originToken = TokenProcessorNew.getTokenLive();
	int newToken = TokenProcessorNew.setTokenLive(sec);
%>
OriginTokenLive:<%=originToken/1000%><br/>
NewTokenLive:<%=newToken/1000%>