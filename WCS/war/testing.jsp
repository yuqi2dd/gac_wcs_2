<%@ page language="java" import="java.util.*,workbench.core.*" pageEncoding="gbk"%>
<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";
String middelSql = "insert into SMS_API_MT_DTL@SMS_DB_LINK(API_MT_DTL_SEQ,SMS_SUBJECT,MOBILE_PHONE,SOURCE_CODE, SMS_CONTENT) values(sms_seq.nextval@SMS_DB_LINK,'wcs_12345', '234567','WCS','23456')";
System.out.println(middelSql);
workbench.core.ext.hibernate.JdbcTemplateEx.getInstance().execute(middelSql);
%>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
  <head>
    <base href="<%=basePath%>">
    
    <title>My JSP 'testing.jsp' starting page</title>
    
	<meta http-equiv="pragma" content="no-cache">
	<meta http-equiv="cache-control" content="no-cache">
	<meta http-equiv="expires" content="0">    
	<meta http-equiv="keywords" content="keyword1,keyword2,keyword3">
	<meta http-equiv="description" content="This is my page">
	<!--
	<link rel="stylesheet" type="text/css" href="styles.css">
	-->

  </head>
  
  <body>
    This is my JSP page. <br>
  </body>
</html>
