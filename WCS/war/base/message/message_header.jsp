<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
  
  <table style="width: 100%;" >
<tr style="text-align: left;">

<br>
&nbsp;
<a style="font-size: 14px; " class="btn colors"   href="../sendmessage/sendmessagelist.jsp?objectName=Message&objectEvent=QuerySend" > &nbsp;&nbsp;<fmt:message key="SendMessage"/> &nbsp;&nbsp;</a>
&nbsp;&nbsp;&nbsp;
<a style="font-size: 14px" class="btn colors" href="../receivemessage/receivemessagelist.jsp?objectName=Message&objectEvent=QueryReceive" > &nbsp;&nbsp;<fmt:message key="ReceiveMessage"/> &nbsp;&nbsp;</a>
</tr>

</table>
  <div class="page-content">
  <!-- BEGIN portlet -->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-title">
         <div class="caption"><i class="fa-home"></i><span id="table_title"></span></div>
    </div>
    <!-- END Category Title-->
	<div class="portlet-row">
                        