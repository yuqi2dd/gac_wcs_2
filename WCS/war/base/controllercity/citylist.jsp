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
  <meta http-equiv="content-type" content="text/html; charset=GBK">
  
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
<script>
var arr = new Array();
var intTabIndex =0;
<c:forEach var="city" items="${cityList}">
arr[intTabIndex++]= new Array("<c:out value="${city['STATECDE']}"/>","<c:out value="${city['CODE']}"/>","<c:out value="${city['NAME']}"/>");
</c:forEach>
function selectProv(obj){
	if(obj.value == "")
		return;
	$("#selCity").empty();
	var flag = false;
	for(var i=0;i<arr.length;i++){
		if(arr[i][0] == obj.value){
			flag = true;
			$("#selCity").append("<option value='"+arr[i][1]+"'>" + arr[i][2] + "</option>");
		}
		if(flag && arr[i][0] != obj.value)
			break;
	}
	var city = document.getElementById("selCity");
	selectCity(city);
}
function selectCity(obj){

	if(obj.value == ""){
		document.getElementById("entityWin").src = "about:blank";
		return;
	}
	var url = "fieldcitylist.jsp?objectName=FieldCity&objectEvent=QueryController&cityCode=" + obj.value;

	//alert(url);
	document.getElementById("entityWin").src = url;
}
</script>
 </HEAD>

<BODY style="margin-right:30px;">
<table width="100%" height="100%">
<tr>
<TD width=100px align=left valign=top style="BORDER-RIGHT: #999999 1px dashed">
<div style="border-bottom:solid 1px #ccc;"><fmt:message key="controllercity"/></div>
<div><a href="allcitylist.jsp?objectName=FieldCity&objectEvent=QueryAll&type=Y" target="entityWin"><fmt:message key="allcity"/></a></div>
<div><fmt:message key="CaseSumNew.stateNme"/></div>
<div>
	<select name="selProvince" id="selProvince" onchange="selectProv(this)">
		<option value="">--</option>
	<c:forEach var="stat" items="${stateList }">
		<option value="<c:out value="${stat['CODE'] }"/>"><c:out value="${stat['NAME'] }"/></option>
	</c:forEach>
	</select>
</div>
<div><fmt:message key="CaseSumNew.cityNme"/></div>
<div>
	<select name="selCity" onchange="selectCity(this)" id="selCity">
	</select>
</div>
</TD>
<TD style="font-size: 14px" width=770px align=left valign=top><IFRAME id="entityWin" name="entityWin" FRAMEBORDER=0 SCROLLING=AUTO width=100%  height=600px SRC="allcitylist.jsp?objectName=FieldCity&objectEvent=QueryAll&type=Y"></IFRAME></TD>
</tr>
</table>
</BODY>
</HTML>
