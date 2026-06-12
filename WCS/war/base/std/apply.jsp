<%@ page contentType="text/html;charset=GBK" %>
<%@ page pageEncoding="GBK"%>
<%@ include file="/base/web_engine.jsp"%>


<html>
<head>
<script language="Javascript">
function saveAndClose(buttonObj)
{
	/** 
	 * Colin add the following to inhance the token validation. 2008-7-15
	 * modify start
	 */ 
	var url="/workbench/base/checkIdResult.jsp?objectName=CCPrivateAction&objectEvent=ValidateApplyToken&token=<c:out value="${param.token}"/>&caseId=<c:out value="${param.caseId}"/>";
	var xmlhttp = new ActiveXObject("Msxml2.XMLHTTP");
	xmlhttp.Open("POST",url,false);
	xmlhttp.send(null);
	if(xmlhttp.status == 200){
		var rs = xmlhttp.responseText;
		var str = rs.replace(/(^\s+)|(\s+$)/g, "");
		if(str != 1){
			alert('<fmt:message key="case.err_repeat_request" />');
			return false;
		}
	}else{
		alert('errror code:'+xmlhttp.status + ',<fmt:message key="case.err_network" />');
			return false;
	}
	//modify end
    window.top.returnValue = "getNextTask";
    buttonObj.disabled=true;
    showWait(true);
    form1.submit();
    
}
function cancelAndClose(){
window.top.returnValue = "close";
window.top.close();
} 
 	function showWait(show)
	{
		top.startWaitWindow();
		var cmd='getNextTask';
		var tabArray=new Array();
		//top.window.document.getElementById('mainFrm').contentWindow.document.getElementById('content').contentWindow.setPrivateAction(cmd,tabArray);
		top.setPrivateAction(cmd,tabArray);
	}
</script>
<script language="Javascript">
	function submitCheck()
	{
		form1.submit();
	}
	try{
		top.stopWaitWindow();
	
	}catch(e){}
</script>

<title></title>
</head>
<body topmargin="0" leftmargin="0">
<form name="form1" method="post" action="./close_top.jsp?objectName=Apply&objectEvent=Apply">
<INPUT name="taskId" type="hidden" value="<c:out value="${taskId}"/>">
	
<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder"
	align="center">
	 <tr class="tableContent">
	  	<td width="92" height="30">
		<div align="center"><span class="style2"><fmt:message key="ActionType"/></span></div>
		</td>
		<td width="161">
		<input name="customerName" type="hidden" size="10" value="<c:out value="${actionTypeName}" />">
		<c:out value="${actionTypeName}" />
		<!-- input name="parentPositionId" type="hidden" size="10" value="<c:out value="${parentPositionId}" />" -->
		</td>
		<td width="79" height="30">
		<div align="center"><span class="style2"><fmt:message key="ApproveMan"/></span></div>
		</td>
		<td width="153" height="30" colspan="4"><select name="managerId" size="1" style="160px">
      				<c:forEach items="${managerList}" var="manager">
						<option value="<c:out value="${manager[0].userId}"/>|<c:out value="${manager[1].positionId}" />"><c:out value="${manager[0].userNameCn}" /></option>
					</c:forEach>			
      	</td>
      </tr>
</table>
<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder"
	align="center">
      <tr class="tableContent">
	  <td height="31" width="15%"><div align="center" class="style2"><fmt:message key="Remark"/></div></td>
      <td height="60"><textarea id="content" name="content"
			cols="75" rows="5"></textarea>
		</td>
	 </tr>
</table>
<div  style="visibility:hidden;">
  <table align="right"> <tr>
<!--<td width="20%"><input type="submit" name="commit" <c:if test="${empty managerList}">disabled=true</c:if> class="button" value="<fmt:message key="Submit"/>" onclick="saveAndClose(this)"/></td>-->
<td width="20%"><input type="button" name="commit" <c:if test="${empty managerList}">disabled=true</c:if> class="button" value="<fmt:message key="Submit"/>" onclick="saveAndClose(this)"/></td>
<td width="20%"><input type="button" name="cancel" class="button" value="<fmt:message key="Cancel"/>" onclick="cancelAndClose()"/></td>

  </tr></table>
  </div>

</body>
</html>