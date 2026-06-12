<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>
<script type="text/javascript">
	function getReturnData(){
		form1.submit();
		rDiag.type="SUBMIT";
	}
	
 	function waiveOffPercent(){
 		var oldAmt = $("#chargeAmt").val();
 		var wpercent = $("#waivePercent").val();
 		if(wpercent > 100){
 			alert('percent can¡¯t more than 100');
 			return;
 		}
 		var amt = oldAmt * wpercent * 0.01;
 		var newAmt = $("#waiveAmt").val(amt);
 	}
</script>
<body>
<form name="form1" action="<%=basePath%>base/waiveOff/rentalInstApply.jsp?objectName=FeeWaiveoff&objectEvent=FeeWaiveOffApp" method="post">
<input type="hidden"  name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden"  name="contractId" value="<c:out value="${contractId}"/>"/>
<input type="hidden"  name="waiveType" value="2"/>
<input type="hidden"  name="chargeSeq" value="<c:out value="${rentalOverAmt.RENTAL_OVERDUE_SEQ}"/>"/>
<input type="hidden"  name="waiveRental" value="<c:out value="${rentalOverAmt.RENTAL_ID}"/>"/>
<input type="hidden"  name="odiFromdte" value="<c:out value="${rentalOverAmt.FROM_OVERDUE_DTE}"/>"/>
<input type="hidden"  name="odiTodte" value="<c:out value="${rentalOverAmt.TO_OVERDUE_DTE}"/>"/>
<!-- BEGIN Category Title-->
<div class="portlet-row">

<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td>rental Id</td>
			<td><c:out value="${rentalOverAmt.RENTAL_ID}"/></td>
		</tr>
		<tr>
			<td>over interest amt</td>
			<td><c:out value="${rentalOverAmt.NET_OVERDUE_AMT}"/></td>
			<input type="hidden"  name="chargeAmt" id="chargeAmt" value="<c:out value="${rentalOverAmt.NET_OVERDUE_AMT}"/>"/>
		</tr>
		<tr>
			<td>over start date</td>
			<td><c:out value="${rentalOverAmt.FROM_OVERDUE_DTE}"/></td>
		</tr>
		<tr>
			<td>over end date</td>
			<td><c:out value="${rentalOverAmt.TO_OVERDUE_DTE}"/></td>
		</tr>
		<tr>
			<td>waive percent</td>
			<td><c:out value="${waiveOff.waivePercent}"/>%</td>
		</tr>
		<tr>
			<td>waive amt</td>
			<td><c:out value="${waiveOff.waiveAmt}"/></td>
		</tr>
		<tr>
			<td>Approve by</td>
			<td>
				<select name="proposer" >
			    <c:forEach items="${userList}" var="user">
			    	<option value="<c:out value="${user.userId}"/>"><c:out value="${user.userNameI18N}"/></option>
			    </c:forEach>
			    </select>
			</td>
		</tr>
		<tr>
			<td>waive off reson</td>
			<td><textarea name="waiveReason" rows="4" cols="40" id="waiveReason"></textarea></td>
		</tr>
	</tbody>
	</table>
</div>
</form>
</body>
</html>