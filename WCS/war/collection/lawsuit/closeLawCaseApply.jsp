<%@ include file="/base/IncludeTop.jsp"%>
<%@ include file="/base/tooltips.jsp"%>
<script language="JavaScript" src="../../base/js/datePicker/WdatePicker.js"></script>

<link href="<%=basePath%>base/css/styles/style.css" rel="stylesheet"
	type="text/css">
<style>
.tableTitlegrey {
	background-color: #F0F0F0;
	height: 24px;
}
</style>

<script>
function showComment(obj){
	var v = obj.value;
	var co = document.getElementById("trcontent");
	if(v=='<fmt:message key="other"/>'){
		co.style.display="block";
	}else{
		co.style.display="none";
	}
}

var P = window.parent, D = P.loadinndlg();
window.onload = function()
{
    P.crebtn( 'obtn', '<fmt:message key="OK"/>', ok );
}
 
function ok()
{
	var url = "<%=basePath%>collection/csshx/close_dialog.jsp?objectName=Lawsuit&objectEvent=ApplyClose";
	form1.action = url;
	var cli = document.getElementsByName("closedItem");
	var fa= false;
	for(var i=0;i<cli.length;i++){
		if(cli[i].checked){
			fa = true;
			break;
		}
	}
	if(!fa){
		alert("<fmt:message key="lawsuit.applyReason" /><fmt:message key="Error" />");
		return false;
	}
	this.disabled = true;
	form1.submit();
}

</script>

<body>
<form name="form1" method="post">
<input type="hidden" name="caseId" value="<c:out value="${param['caseId']}"/>"/>
<input type="hidden" name="lawCaseId" value="<c:out value="${param['lawCaseId']}"/>"/>
	<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder" align="center">
		<tr class="tableTitle1 ">
			<td align="right" width=18% height=30><fmt:message key="lawsuit.applyReason" />:</td>
			<td align="left" class="tableContent">
			<c:forEach var="ci" items="${closedItems}">
				<input type="radio" name="closedItem" onclick="showComment(this)"  value="<c:out value="${ci.key}"/>"/><c:out value="${ci.key}"/>
			</c:forEach>
			</td>
		</tr>
		<tr class="tableTitle1" style="display:none;" id="trcontent">
			<td align="right" >
				<fmt:message key="Comment" />:&nbsp;</td>
			<td align="left" class="tableContent">
					<textarea name="applyComment" id="applyComment" rows="6" style="width:100%"></textarea><!--
					(<fmt:message key="lawsuit.commentlendth"/>)
			--></td>
		</tr>
</table>
<div style="visibility: hidden;">
<input type="button" name="commit" class="button" value="<fmt:message key="Submit"/>" onclick="submitApply()" />
<input type="button" name="cancel" class="button" value="<fmt:message key="Cancel"/>"
 onclick="window.top.returnValue = 'close';window.close();var tmp =parent.Ext.getCmp('infoWindow');tmp.close();" />
</div>
</form>
</body>
</html>