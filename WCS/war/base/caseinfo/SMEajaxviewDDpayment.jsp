<%@include file="/base/web_engine.jsp"%>
<%@page contentType="text/html;charset=GBK"%>
<script type="text/javascript">
		$(document).ready(function () {
			var deductionResult =$("#deductionResult").val();
			//
			if(deductionResult !='success'){
				$("#export1").css('display','none'); 
			}
			
		});
</script>
<form name="form1"
	action="SMEviewDDpayment.jsp?objectName=SMECase&objectEvent=ViewDDpayment"
	method="post">
	<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th colspan="6"><fmt:message key="DeductionLog" /></th>
				<th colspan="2"><fmt:message key="DeductionResult" /> <select
					name="deductionResult" id="deductionResult">
						<option value="success"
							<c:if test="${deductionResult=='success'}">selected</c:if>>
							<fmt:message key="success" />
						</option>
						<option value="failure"
							<c:if test="${deductionResult=='failure'}">selected</c:if>>
							<fmt:message key="failure" />
						</option>
				</select>
					<button type="button" class="btn btnSmall colors" onclick="ajaxQuery()">
						<fmt:message key="Query" />
					</button>
					<button type="button" id="export1" onclick="exportDDpayment()"
						class="btn btnSmall colors">
						<fmt:message key="export" />
					</button></th>
			</tr>
		</thead>
		<tr align="center">

			<td width="8%"><fmt:message key="DeductionDate" /></td>
			<td width="8%"><fmt:message key="DeductionAmount" /></td>
			<td width="7%"><fmt:message key="repaymentPerson" /></td>
			<td width="8%"><fmt:message key="bankcode" /></td>
			<td width="15%"><fmt:message key="accountNo" /></td>
			<td width="15%"><fmt:message key="DeductionResult" /></td>
			<td width="15%"><fmt:message key="BankMemo" /></td>
		</tr>
		<c:forEach var="ddPayment" items="${ddPaymentList}">
			<c:if test="${ddPayment.receiptSts=='C'}">

				<tr align="center">

					<td><font color="red"> <c:out
								value="${ddPayment.valueDte}" /> </font></td>
					<td><font color="red"> <c:out
								value="${ddPayment.paymentAmt}" /> </font></td>
					<td><font color="red"> <c:out
								value="${ddPayment.payerNme}" /> </font></td>
					<td><font color="red"> <c:out
								value="${ddPayment.bankCde}" /> </font></td>
					<td><font color="red"> <c:out
								value="${ddPayment.payerAccountNbr}" /> </font></td>
					<td><font color="red"> <c:out
								value="${ddPayment.transStsCde}" /> </font></td>
					<td
						<c:if test="${ddPayment.transStsCde!='00001'}">bgcolor="#D3D3D3"</c:if>>
						<font color="red"><c:out value="${ddPayment.stsReason}" />
					</font></td>

				</tr>

			</c:if>
			<c:if test="${ddPayment.receiptSts!='C'}">

				<tr align="center">

					<td><c:out value="${ddPayment.valueDte}" /></td>
					<td><c:out value="${ddPayment.paymentAmt}" /></td>
					<td><c:out value="${ddPayment.payerNme}" /></td>
					<td><c:out value="${ddPayment.bankCde}" /></td>
					<td><c:out value="${ddPayment.payerAccountNbr}" /></td>
					<td><c:if test="${ddPayment.transStsCde!='DirectDeposit'}">
							<c:out value="${ddPayment.transStsCde}" />
						</c:if></td>
					<td
						<c:if test="${ddPayment.transStsCde!='00001'}">bgcolor="#D3D3D3"</c:if>>

						<div title="<c:out value="${ddPayment.stsReason}" />"
							style="width:250px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
							<c:out value="${ddPayment.stsReason}" />
						</div></td>

				</tr>

			</c:if>
		</c:forEach>

	</table>
	<input type="hidden" name="caseId" id="caseId"
		value="<c:out value="${caseId}"/>" />
	<input type="hidden" name="contractNo" id="contractNo"
		value="<c:out value="${contractNo}"/>" />
</form>
