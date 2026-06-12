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
<div class="page-content" style="padding:0px;width:100%;height:90%;line-height:100px;overflow:auto;overflow-x:hidden;">
	<!-- 还款计划表 -->
	<div class="portlet colors">
		<div class="portlet-row">
			<table class="dataTable table-striped table-hover table-border">
				<thead>
					<tr class="header">
						<th><fmt:message key="retalId"/></th>
						<th><fmt:message key="paymentDd"/></th>
						<th><fmt:message key="principalSettledAmt"/></th>
						<th><fmt:message key="interestSettledAmt"/></th>
						<th><fmt:message key="monthlyInt"/></th>
						<th><fmt:message key="compoundInt"/></th>
						<th><fmt:message key="rentalAmt"/></th>
						<th><fmt:message key="settleAmt"/></th>
						<th><fmt:message key="odAmount"/></th>
						<th><fmt:message key="toOverdueDte"/></th>
						<th><fmt:message key="caseinfo.overdueDD"/></th>
					</tr>
				</thead>
				<tbody>
				<c:forEach var="row" items="${planList}">
					<tr>
						<td><c:out value="${row['rental_id']}"/></td>
						<td><fmt:formatDate value="${row['due_dte']}" pattern="yyyy-MM-dd"/></td>
						<td><c:out value="${row['principal_amt']}"/></td>
						<td><c:out value="${row['interest_amt']}"/></td>
						<td><c:out value="${row['monthly_interest_amt']}"/></td>
						<td><c:out value="${row['compound_interest_amt']}"/></td>
						<td><c:out value="${row['rental_amt']}"/></td>
						<td><c:out value="${row['settle_amt']}"/></td>
						<td><c:out value="${row['principal_outstanding_amt']}"/></td>
						<td><fmt:formatDate value="${row['payDate']}" pattern="yyyy-MM-dd"/></td>
						<td><c:out value="${row['overdue_dd']}"/></td>
					</tr>
				</c:forEach>
				</tbody>
			</table>
		</div>
	</div>
	<%-- 用于显示调节 --%>
	<div style="height:30%">
   </div>
</div>
</body>
</html>