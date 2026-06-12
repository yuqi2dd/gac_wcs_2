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
  <TITLE> ZTREE DEMO </TITLE>
  <meta http-equiv="content-type" content="text/html; charset=UTF-8">
  <script src="<%=basePath%>ui/scripts/jquery-min.js" type="text/javascript"></script>
  <link rel="StyleSheet" href="<%=basePath%>ui/scripts/ctree/tree.css" type="text/css" />
  <script type="text/javascript" src="<%=basePath%>ui/scripts/ctree/cTree.js"></script>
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
<script src="<%=basePath%>ui/scripts/jquery-1.10.2.min.js" type="text/javascript"></script>
<script type="text/javascript" src="<%=basePath%>ui/scripts/tree/jquery.ztree.core-3.5.js"></script>
  <SCRIPT type="text/javascript" >
  <!--
	var demoIframe; 

	$(document).ready(function(){
		demoIframe = $("#orgIframe");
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
		var url = "userlists.jsp?objectName=User&objectEvent=ViewList&orgId=";
		document.getElementById("orgIframe").src = url + id; 
		
	}
	
  //-->

  </SCRIPT>
 </HEAD>

<BODY style="margin-right:30px;">
<TABLE border=0 height=600px align=left>
	<TR>
		<TD width=240px align=left valign=top style="BORDER-RIGHT: #999999 1px dashed">
			<c:out value="${treeString}" escapeXml="false"/>
		</TD>
		<TD width=770px align=left valign=top><IFRAME ID="orgIframe" Name="orgIframe" FRAMEBORDER=0 SCROLLING=AUTO width=100%  height=600px SRC=""></IFRAME></TD>
	</TR>
</TABLE>

</BODY>
</HTML>
