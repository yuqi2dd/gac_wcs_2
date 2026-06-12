<%@page contentType="text/html;charset=GBK" %>
<%@include file="/base/web_engine.jsp" %>
<html><head><title>Workbench</title>
<meta content="text/html;charset=GBK" http-equiv="Content-Type" />
<META HTTP-EQUIV="Cache-Control" CONTENT="max-age=0">
<META HTTP-EQUIV="Cache-Control" CONTENT="no-cache">
<meta http-equiv="expires" content="0">
<META HTTP-EQUIV="Expires" CONTENT="Tue, 01 Jan 1980 1:00:00 GMT">
<META HTTP-EQUIV="Pragma" CONTENT="no-cache">
<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";
%>
<link href="<%=basePath%>ui/css/style.css" rel="stylesheet" type="text/css"> 
<link href="<%=basePath%>ui/css/workbench.css" rel="stylesheet" type="text/css" />
<script language="JavaScript" src="<%=basePath%>base/js/prototype.js"></script>
<script language="JavaScript" src="<%=basePath%>base/js/inputType.js"></script>
<script language="JavaScript" src="<%=basePath%>base/js/encode.js"></script>
<script language="JavaScript" src="<%=basePath%>base/js/showOrHide.js"></script>
<script language="JavaScript" src="<%=basePath%>base/js/Messages/Messages_zh_CN.js"></script>
<%@ include file="/base/Validate.jsp"%>
<fmt:setLocale value='${sessionScope.language }'/>
<!-- 
<c:out value="${sessionScope.language}"></c:out>
 -->
</head> 