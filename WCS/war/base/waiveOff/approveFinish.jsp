<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script type="text/javascript">
 	var TABLE_NAME = "<fmt:message key="feeWaiveOff" />";
 	
 	var action = '<%=basePath%>base/waiveOff/rentalOverInstApprove.jsp?objectName=FeeWaiveoff&objectEvent=';
 	function approve(){
 		action = action+'FeeWaiveOffApprove';
 		document.form1.action = action;
 		document.form1.submit();
 	}
 	
 	function reject(){
 		action = action+'FeeWaiveOffReject';
 		document.form1.action = action;
 		document.form1.submit();
 	}
 	
 	function back(){
 		window.location = '<%=basePath%>base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query';
 	}
</script>
<body>

<!-- BEGIN Category Title-->
<div class="portlet-row">
<table class="dataTable table-striped table-hover table-border">
	<tbody>
	<c:set var="waiveType" value="${waiveOff.waiveType}"/>
	<c:if test="${waiveType=='1'}">
		<tr>
			<td><fmt:message key="CaseSum.contractNo" /></td>
			<td><c:out value="${contractNo}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="CaseSum.bpMain.businessPartnerNme" /></td>
			<td><c:out value="${customerName}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="chargeTypeName" /></td>
			<td><c:out value="${chargeFee.CHARGE_DSC}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="feeAmt" /></td>
			<td><c:out value="${chargeFee.CHARGE_AMT}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="chargeSeq" /></td>
			<td><c:out value="${chargeFee.CHARGE_SEQ}"/></td>
		</tr>
	</c:if>
	<c:if test="${waiveType=='2'}">
		<tr>
			<td><fmt:message key="CaseSum.contractNo" /></td>
			<td><c:out value="${contractNo}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="CaseSum.bpMain.businessPartnerNme" /></td>
			<td><c:out value="${customerName}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="waiveRental" /></td>
			<td><c:out value="${rentalOverAmt.RENTAL_ID}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="ODInterestAmt" /></td>
			<td><c:out value="${rentalOverAmt.NET_OVERDUE_AMT}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="StartDate" /></td>
			<td><c:out value="${rentalOverAmt.FROM_OVERDUE_DTE}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="EndDate" /></td>
			<td><c:out value="${rentalOverAmt.TO_OVERDUE_DTE}"/></td>
		</tr>
	</c:if>
	<c:if test="${waiveType =='3'}">
	<tr>
			<td><fmt:message key="CaseSum.contractNo" /></td>
			<td><c:out value="${contractNo}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="CaseSum.bpMain.businessPartnerNme" /></td>
			<td><c:out value="${customerName}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="waiveRental" /></td>
			<td><c:out value="${rentalInterest.RENTAL_ID}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="InterestAmt" /></td>
			<td><c:out value="${rentalInterest.INTEREST_AMT}"/></td>
		</tr>
	</c:if>
	
		<tr>
			<td><fmt:message key="waivePercent" /></td>
			<td><c:out value="${waiveOff.waivePercent}"/>%</td>
		</tr>
		<tr>
			<td><fmt:message key="waiveAmt" /></td>
			<td><c:out value="${waiveOff.waiveAmt}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="waiveReason" /></td>
			<td><c:out value="${waiveOff.waiveReason}"/></td>
		</tr>
		<tr>
			<td><fmt:message key="isApprove" /></td>
			<td><c:if test="${waiveOff.isApprove =='0'}"><fmt:message key="Approved" /></c:if>
					<c:if test="${waiveOff.isApprove =='1'}"><fmt:message key="Reject" /></c:if>
					<c:if test="${waiveOff.isApprove =='2'}"><fmt:message key="notApproved" /></c:if>
					<c:if test="${waiveOff.isApprove =='3'}"><fmt:message key="waitApprove" /></c:if></td>
		</tr>
		<tr>
			<td><fmt:message key="synStatus" /></td>
			<td><c:if test="${waiveOff.isSyn =='Y'}"><fmt:message key="hasSyn" /></c:if><c:if test="${waiveOff.isSyn =='N'}"><fmt:message key="noSyn" /></c:if></td>
		</tr>
		
		<!-- Sync Result Info -->
		<tr>
			<td><fmt:message key="synResultInfo" /></td>
			<td><c:out value="${waiveOff.synMsg}"/></td>
		</tr>
	</tbody>
	</table>
</div>

<div class="form-actions">
   <button type="button" onclick="back()" class="btn default"><fmt:message key="Back"/></button>                                      
</div>