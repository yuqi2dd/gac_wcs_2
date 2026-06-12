<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core" %><%@ taglib prefix="fmt" uri="http://java.sun.com/jstl/fmt" %><%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %><%@ taglib prefix="std" uri="/base/std/tld/std.tld" %><%@page import="workbench.core.web.util.*" %><%@page import="workbench.core.web.*" %><%
	//request.setCharacterEncoding("GBK");
	// 异步自动获取短信数量时，不进行用户是否登录判断
	if (request.getServletPath().contains("ajax.jsp") && (String) request.getSession().getAttribute("username") == null)
		return;

	WebObject thisObj = WebEngine.getInstance().getObject(request,response);
	IEngineURL $engineURL = WebEngine.getInstance().buildEngineURL(request,response);

	if(thisObj != null && WebEngine.getInstance().shouldInvokeEvent(request)){
		WebEventResult result = (WebEventResult)thisObj.onRequest(request,response);
		if(result != null){
			if(result.getDispatchMethod().equals(IWebflow.DISPATCH_METHOD_FORWARD)){
				request.setAttribute(WebConstants.VAR_SHOULD_INVOKE_EVENT,"false");
			%><jsp:forward page="<%=result.getUrl()%>" ></jsp:forward><%
			   if(true) return;
			}else if(result.getDispatchMethod().equals(IWebflow.DISPATCH_METHOD_REDIRECT)){
				response.sendRedirect(result.getUrl());
				if(true) return;
			}else{
				throw workbench.exceptions.global.exceptions.Exceptions.code("web.err_unknown_web_result").param(result);
			}
		}
	}
%>