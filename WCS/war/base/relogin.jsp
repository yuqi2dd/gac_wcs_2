<%@ include file="/base/IncludeTop.jsp"%>

<script language="JavaScript">
	function Pwd()
	{
		var url="/workbench/base/common/changePWD.jsp";
	 	window.showModalDialog(url,null,"resizable:yes;dialogWidth:450px;dialogHeight:160px;status:no;help:no");
	 
	}
</script>
<body scroll="auto" align="center" topMargin="100">
<table align="center"  border="0" cellpadding="2" cellspacing="1" class="tableBoder">
<tr class="tabletitle1" align="center">
<td><fmt:message key="Tips"/></td>  
</tr>
<tr class="tableContent" align="center" valign="middle">
<td height="50">
<c:if test="${reason=='invalidpwd'}">
	<a href="#" onclick="Pwd()"> <fmt:message key="${reason}" /> </a>
</c:if>
<c:if test="${reason!='invalidpwd'}">
	<font color="red"><fmt:message key='${reason}' /></font>
</c:if>
</td>
</tr>  
<tr class="tabletitle1" align="center">
<td>
<input type="submit" class="button" name="back" value="<fmt:message key='Back'/>" onclick="history.go(-1)"/>
</td>
</tr>   
</table>
</body>
</html>
