<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>

<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Strict//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd">
<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";
%>

<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<script language="javascript">
function exportDoc(docType){
	var url = "<%=basePath%>base/blank.jsp?objectName=WriteoffExport&objectEvent=ExportDoc&caseId="
		+"<c:out value="${param['caseId']}"/>&contractNo=<c:out value="${param['contractNo']}"/>&type=";
	window.open(url + docType);
}
function getReturnData(rDiag){
	parent.closeDialog();
}
</script>
</head>

<body>
<form name="form1" method="post">
<input type="hidden" name="caseId" value="<c:out value="${param['caseId']}"/>"/>
<input type="hidden" name="contractNo" value="<c:out value="${param['contractNo']}"/>"/>
<table class="dataTable table-striped table-hover table-border">
	<tr>
		<td><fmt:message key="writeoff.doc" /></td>
	</tr>
<c:set var="sn" value="1"/>
<c:forEach var="typ" items="${docTypeList}">
	<tr>
		<td><c:out value="${sn}"/></td>
		<td ><c:out value="${typ.value}"/></td>
		<td><a href="javascript:exportDoc('<c:out value="${typ.key}"/>')"><fmt:message key="downLoad"/></a></td>
	</tr>
	<c:set var="sn" value="${sn+1}"/>
</c:forEach>

</table>
</form>
</body>
</html>