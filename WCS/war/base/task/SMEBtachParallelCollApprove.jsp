<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<title>Workbench Collection System Home</title>
<%@ include file="/basepage/header.jsp" %>
<script language="javascript">
var TABLE_NAME = '<fmt:message key="approvalList"/>';
	function reject(){
		if(window.confirm('<fmt:message key="Reject"/>?')){
		    form1.action="<%=basePath%>process.jsp?objectName=SMEParallelCollApprove&objectEvent=Reject";
			form1.submit();
		}
	}
	
	function approve(){
		if(window.confirm('<fmt:message key="Approve"/>?')){

			form1.action="<%=basePath%>process.jsp?objectName=SMEParallelCollApprove&objectEvent=BatchApprove";
			form1.submit();
		}
	}
	
	function viewCaseInfo(caseId,contractNo){
	   var url = "<%=basePath%>base/collectionCaseQuery/caseview.jsp?objectName=SMECase&objectEvent=CaseView";
	   url = url + "&caseId="+caseId +"&contractNo="+contractNo;
	   parent.showDialog(window,1100,600,"caseInfo",url);
	}
</script>
</head>
  
<body>
<form name="form1" action="" method="post">
<input type="hidden" name="procInstId" value="<c:out value="${procInst.procInstId}"/>"/>
<input type="hidden" id="caseId"  name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden" id="parallelUser"  name="parallelUser" value="<c:out value="${parallelRecord.parallelUser}"/>"/>
<input type="hidden" id="parallel"  name="parallel" value="<c:out value="${parallelRecord.newCasetype}"/>"/>
<input type="hidden" id="selCategory"  name="selCategory" value="<c:out value="${parallelRecord.newCategoryId}"/>"/>
<input type="hidden" id="selPosition"  name="selPosition" value="<c:out value="${parallelRecord.newPositionId}"/>"/>
<input type="hidden" id="selUser"  name="selUser" value="<c:out value="${parallelRecord.newUserId}"/>"/>
<!-- BEGIN Category Title-->
<div class="portlet-row">
	
<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>	
			<td width="200" align="right"><fmt:message key="caseId"/>:</td>
			<td>&nbsp;<a  href="javascript:viewCaseInfo('<c:out value="${procInst.caseId}"/>', '<c:out value="${procInst.contractNo}"/>')"><c:out value="${procInst.caseId}"/></a></td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="CurrCollectionStage"/></td>
			<td>&nbsp;<c:out value="${caseTypes}"/></td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="applyMan"/></td>
			<td>&nbsp;<c:out value="${parallelRecord.parallelUser}"/></td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="TargetStage"/></td>
			<td>
				&nbsp;<c:out value="${parallelRecord.newCasetype}"/>
			</td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="TaskCategory"/></td>
			<td>
				&nbsp;<c:out value="${selCategoryName}"/>
			</td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="handler"/></td>
			<td>&nbsp;<c:out value="${selPositionName}"/>&nbsp;
		   	   	<c:out value="${parallelRecord.newUserId}"/>
			</td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="Approver"/>:</td>
			<td>&nbsp;<c:out value="${procInst.currentUser}"/></td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="ApprovalMemo"/>:</td>
			<td>&nbsp;<textarea name="ApprovalMemo" rows="10" cols="45" id="ApprovalMemo"></textarea> </td>
		</tr>
	</tbody>
	</table>

</div>
</form>
<div class="form-actions">
  <button type="submit" onclick="approve();" class="btn colors"><fmt:message key="Approve"/></button>
  <button type="button" onclick="reject();" class="btn colors"><fmt:message key="Reject"/></button>
  <a class="btn colors" href="<%=basePath %>base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query"><fmt:message key="Back"/></a>                                      
</div>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key="NodeName"/></th>
			<th><fmt:message key="UserID"/></th>
			<th><fmt:message key="ApproveDate"/></th>
			<th><fmt:message key="memo"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="trace" items="${traceList}" varStatus="vt">
		<tr>
			<td><c:out value="${trace.nodeDefName }"/></td>
			<td><c:out value="${trace.handleUser}"/></td>
			<td><c:out value="${trace.handleTime}"/></td>
			<td><c:out value="${trace.comments}"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
</body>
</html>
