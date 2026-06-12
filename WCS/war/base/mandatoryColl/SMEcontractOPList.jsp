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

<div class="page-content" style="padding:0px;width:100%;height:95%;line-height:100px;overflow:auto;overflow-x:hidden;">
  <!-- BEGIN int waive off list.-->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-row">
	<table class="dataTable table-striped table-hover table-border">
	<thead>
			<tr>
				<th><fmt:message key="unionCertificate" /></th>
				<th><fmt:message key="OperationType" /></th>
				<th><fmt:message key="stageTag" /></th>
				<th><fmt:message key="operator" /></th>
				<th><fmt:message key="operateTime" /></th>
			</tr>
		</thead>
		<tbody>
			<c:forEach items="${mandatoryOPList}" var="record2">
				<tr>
				<td align="center"><c:out value="${record2.UNION_CERTIFICATE}"/></td>
				<td align="center">
				<c:if test="${record2.OP_TYPE=='C'}"><fmt:message key="create"/></c:if>
				<c:if test="${record2.OP_TYPE=='U'}"><fmt:message key="Update"/></c:if>
				<c:if test="${record2.OP_TYPE=='O'}"><fmt:message key="Cout"/></c:if></td>
				<td align="center">
					<c:forEach items="${mandatoryStage}" var="rec3">
					<c:choose>
					<c:when test="${rec3.id== record2.TAG_CODE}"> 
							<c:out value="${rec3.value}"/>
  					</c:when> 
  					</c:choose>
				</c:forEach>
				</td>
				<td align="center"><c:out value="${record2.OP_USER}"/></td>
				<td align="center"><fmt:formatDate value="${record2.OP_TIME}" type="both" dateStyle="default" timeStyle="default"/></td>
				</tr>
			</c:forEach>
	</tbody>
	</table>
	</div>
   </div>
   <!-- end int waive off. list-->
   <!-- END PAGE -->
   <div style="height:25%">
   </div>
</div>
   <!-- END CONTAINER -->
</body>
<!-- END BODY -->
</html>