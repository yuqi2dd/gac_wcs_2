<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";
%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<HTML>
 <HEAD>
  <TITLE>ZTREE DEMO </TITLE>
  <meta http-equiv="content-type" content="text/html; charset=UTF-8">
  <link rel="stylesheet" href="<%=basePath%>ui/scripts/tree/zTreeStyle/zTreeStyle.css" type="text/css">
  <style>
	body {
	background-color: white;
	margin:0; padding:0;
	text-align: center;
	}
	div, p, table, th, td {
		list-style:none;
		margin:0; padding:0;
		color:#333; font-size:12px;
		font-family:dotum, Verdana, Arial, Helvetica, AppleGothic, sans-serif;
	}
	#orgIframe {margin-left: 10px;}
  </style>
<script src="<%=basePath%>ui/scripts/jquery-min.js" type="text/javascript"></script>
  <link rel="StyleSheet" href="<%=basePath%>ui/scripts/ctree/tree.css" type="text/css" />
  <script type="text/javascript" src="<%=basePath%>ui/scripts/ctree/cTree.js"></script>
  <SCRIPT type="text/javascript" >
 // <!--
	var demoIframe; 

	$(document).ready(function(){
		demoIframe = $("#positionIframe");
		demoIframe.bind("load", loadReady);
	});

	function loadReady() {
		var bodyH = demoIframe.contents().find("body").get(0).scrollHeight,
		htmlH = demoIframe.contents().find("html").get(0).scrollHeight,
		maxH = Math.max(bodyH, htmlH), minH = Math.min(bodyH, htmlH),
		h = demoIframe.height() >= maxH ? minH:maxH ;
		if (h < 530) h = 530;
		demoIframe.height(h);
	}
	function treeClick(id){
		//var url = "positionview.jsp?objectName=Position&objectEvent=ViewDetail&positionId=";
		var url = "uptreebeanfromlist.jsp?objectName=TreeFromList&objectEvent=OrgPositonTree&org=";
		document.getElementById("positionIframe").src = url + id; 
	}
	//"position_entity_manage.jsp?objectName=TreeFromList&objectEvent=PositionTree&orgId="
	
  //-->
  </SCRIPT>
 </HEAD>

<BODY style="margin-right:30px;">
<TABLE border=0 height=600px align=left>
	<TR>
		<TD width=240px align=left valign=top style="BORDER-RIGHT: #999999 1px dashed">
			<c:out value="${treeString}" escapeXml="false"/>
		</TD>
		<TD width=770px align=left valign=top><IFRAME ID="positionIframe" Name="positionIframe" FRAMEBORDER=0 SCROLLING=AUTO width=100%  height=600px SRC=""></IFRAME></TD>
	</TR>
</TABLE>

<%--<TABLE border=0  align=left>
	<TR>
		<TD width=240px align=left valign=top style="BORDER-RIGHT: #999999 1px dashed">
			<c:out value="${treeString}" escapeXml="false"/>
		</TD>
		<TD width=770px align=left valign=top rowspan="3">
			<IFRAME ID="orgIframe" Name="orgIframe" FRAMEBORDER=0 SCROLLING=AUTO width=100%   SRC=""></IFRAME>
		</TD>
	</TR>
	<tr ><td style="BORDER-RIGHT: #999999 1px dashed">------------------------------------</td> </tr>
	<tr>
		<TD width=240px align=left valign=top style="BORDER-RIGHT: #999999 1px dashed">
	   		<IFRAME ID="positionIframe" Name="positionIframe" FRAMEBORDER=0 SCROLLING=AUTO width=100%  height=600px SRC=""></IFRAME>
			
		</TD>
	</tr>
</TABLE>

--%></BODY>
</HTML>
