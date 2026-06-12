<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">

<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script type="text/javascript" src="<%=basePath%>base/js/callcenter.js"></script>
</head>

<body>
<div class="page-content">
	<div class="portlet colors">
		<div class="portlet-title">
	         <div class="caption"><i class="fa-home"></i><span><fmt:message key="oursourcingInfo"/></span></div>
	    </div>
		<div class="portlet-row">
			<table class="dataTable table-striped table-hover table-border">
				<thead>
					<tr>
						<th><fmt:message key="contractNo" /></th>
						<th><fmt:message key="currentOutsourcingCompany"/></th>
						<th><fmt:message key="commitment"/></th>
						<th><fmt:message key="currentHand"/></th>
						<th><fmt:message key="OutsourceCase.placDate"/></th>
						<th><fmt:message key="OutsourceCase.dueDate"/></th>
						<th><fmt:message key="OutsourceCase.placAmount"/></th>
						<th><fmt:message key="outsourcingRepresentative"/></th>
						<th><fmt:message key="ContactPhone"/></th>
						<th><fmt:message key="AssignOverdueDD"/></th>
						<th><fmt:message key="AssignPerson"/></th>
					</tr>
				</thead>
				<tbody>
					<tr>
						<td><c:out value="${outsource['contractNo']}"/></td>
						<td><c:out value="${outsource['currentOutsourcingCompany']}"/></td>
						<td><c:out value="${outsource['commitment']}"/></td>
						<td><c:out value="${outsource['currentHand']}"/></td>
						<td><fmt:formatDate value="${outsource['placDate']}" pattern="yyyy-MM-dd"/></td>
						<td><fmt:formatDate value="${outsource['dueDate']}" pattern="yyyy-MM-dd"/></td>
						<td><c:out value="${outsource['placAmount']}"/></td>
						<td><c:out value="${outsource['currentOutsourcingCompany']}"/></td>
						<td><c:out value="${outsource['ContactPhone']}"/></td>
						<td><c:out value="${outsource['AssignOverdueDD']}"/></td>
						<td><c:out value="${outsource['AssignPerson']}"/></td>
					</tr>
				</tbody>
				</table>
		</div>
	</div>
	<c:if test="${Power=='Y'}">
	<div class="portlet colors">
		<div class="portlet-title">
			<div class="caption"><i class="fa-home"></i><span><fmt:message key="outsourcingHistory"/></span></div>
	    </div>
		<div class="portlet-row">
			<table class="dataTable table-striped table-hover table-border">
				<thead>
					<tr>
						<th><fmt:message key="contractNo" /></th>
						<th><fmt:message key="OutsourceCase.agentCode"/></th>
						<th><fmt:message key="commitment"/></th>
						<th><fmt:message key="OutsourceCase.hand"/></th>
						<th><fmt:message key="OutsourceCase.placDate"/></th>
						<th><fmt:message key="OutsourceCase.dueDate"/></th>
						<th><fmt:message key="OutsourceCase.placAmount"/></th>
						<th><fmt:message key="AssignOverdueDD"/></th>
						<th><fmt:message key="AssignPerson"/></th>
					</tr>
				</thead>
				<tbody>
				<c:forEach var="row" items="${outsourceHis}">
					<tr>
						<td><c:out value="${row['contractNo']}"/></td>
						<td><c:out value="${row['company']}"/></td>
						<td><c:out value="${row['commitment']}"/></td>
						<td><c:out value="${row['hand']}"/></td>
						<td><fmt:formatDate value="${row['placDate']}" pattern="yyyy-MM-dd"/></td>
						<td><fmt:formatDate  value="${row['dueDate']}" pattern="yyyy-MM-dd"/></td>
						<td><c:out value="${row['placAmount']}"/></td>
						<td><c:out value="${row['AssignOverdueDD']}"/></td>
						<td><c:out value="${row['AssignPerson']}"/></td>
					</tr>
				</c:forEach>
				</tbody>
			</table>
		</div>
	</div>
	</c:if>
</div>
</body>
</br>
</br>
</br>
</br>
</br>
</br>