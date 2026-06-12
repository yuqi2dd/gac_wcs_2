<%@include file="/base/web_engine.jsp"%>
<fmt:setLocale value='${sessionScope.language }' />
<%@page contentType="text/html;charset=GBK"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
	<head>
		<title>Workbench Collection System Home</title>
		<%@ include file="/basepage/header.jsp"%>
		<!-- ÒýÈëË®Ó¡¹¦ÄÜ -->
		<%@include file="/basepage/module/watermark.jsp"%>
		<!-- ÒýÈëÍÑÃôÐ¡ÑÛ¾¦Ðü¸¡×é¼þ -->
		<%@include file="/basepage/module/desensitization_eye.jsp"%>

		<script type="text/javascript">
		$(document).ready(function () {
			var deductionResult =$("#deductionResult").val();
			//
			if(deductionResult !='success'){
				$("#export1").css('display','none'); 
			}
			
		});
		function exportDDpayment(){
			var caseId =$("#caseId").val();
			var url = "<%=basePath%>base/blank.jsp?objectName=WriteoffExport&objectEvent=ExportDDpayment&caseId="+caseId;
				window.open(url );
		}
		</script>
	</head>
	<!-- END HEAD -->
	<!-- BEGIN BODY -->
	<body>

		<div class="page-content">
			<!-- BEGIN portlet -->
			<div class="portlet colors">
				<div class="portlet-row">

					<%@page contentType="text/html;charset=GBK"%>

					<script>

 	var TABLE_NAME = "";
</script>
					<style>
.dataTable {
	margin-bottom: 5px;
}
</style>
		<form name="form1" action="viewDDpayment.jsp?objectName=Case&objectEvent=ViewDDpayment" method="post">
					<table class="dataTable table-striped table-hover table-border">
						<thead>
							<tr>
								<th colspan="6">
									<fmt:message key="DeductionLog" />
								</th>
								<th colspan="2">
									<fmt:message key="DeductionResult" />
								<select name="deductionResult" id="deductionResult" >
								<option value="success" <c:if test="${deductionResult=='success'}">selected</c:if>><fmt:message key="success"/></option>
								<option value="failure" <c:if test="${deductionResult=='failure'}">selected</c:if>><fmt:message key="failure"/></option>
								</select>
								<button  type="submit" class="btn btnSmall colors" ><fmt:message key="Query"/></button>
								<button  type="button" id="export1" onclick="exportDDpayment()" class="btn btnSmall colors"  ><fmt:message key="export"/></button>
								</th>
							</tr>
						</thead>
						<tr align="center">
							<td width="8%">
								<fmt:message key="DeductionDate" />
							</td>
							<td width="8%">
								<fmt:message key="DeductionAmount" />
							</td>
							<td width="7%">
								<fmt:message key="repaymentPerson" />
							</td>
							<td width="8%">
								<fmt:message key="bankcode" />
							</td>
							<td width="15%">
								<fmt:message key="accountNo" />
							</td>
							<td width="15%">
								<fmt:message key="DeductionResult" />
							</td>
							<td width="15%">
								<fmt:message key="BankMemo" />
							</td>
						</tr>
						<c:forEach var="ddPayment" items="${ddPaymentList}">
							<c:if test="${ddPayment.receiptSts=='C'}">
								<tr align="center">
									<td><font color="red"> <c:out value="${ddPayment.valueDte}" /></font></td>
									<td><font color="red"> <c:out value="${ddPayment.paymentAmt}" /></font></td>
									<td><font color="red">
										<!--ÍÑÃô×Ö¶Î-->
										<span class="desensitized-field"
											  data-field-type="name"
											  data-enable-toggle="false">
										<c:out value="${ddPayment.payerNme}" />
										</span>
									</font></td>
									<td><font color="red"> <c:out value="${ddPayment.bankCde}" /></font></td>
									<td><font color="red">
										<!--ÍÑÃô×Ö¶Î-->
										<span class="desensitized-field"
											  data-field-type="bankAccount"
											  data-enable-toggle="true">
										<c:out value="${ddPayment.payerAccountNbr}" />
										</span>
									</font></td>
									<td><font color="red"> <c:out value="${ddPayment.transStsCde}" /></font></td>
									<td <c:if test="${ddPayment.transStsCde!='00001'}">bgcolor="#D3D3D3"</c:if>>
										<font color="red"><c:out value="${ddPayment.stsReason}" /></font>
									</td>
								</tr>
							</c:if>
							<c:if test="${ddPayment.receiptSts=='D'}">
								<tr align="center">
									<td><font color="orange"> <c:out value="${ddPayment.valueDte}" /></font></td>
									<td><font color="orange"> <c:out value="${ddPayment.paymentAmt}" /></font></td>
									<td><font color="orange">
										<!--ÍÑÃô×Ö¶Î-->
										<span class="desensitized-field"
											  data-field-type="name"
											  data-enable-toggle="false">
										<c:out value="${ddPayment.payerNme}" />
										</span>
									</font></td>
									<td><font color="orange"> <c:out value="${ddPayment.bankCde}" /></font></td>
									<td><font color="orange">
										<!--ÍÑÃô×Ö¶Î-->
										<span class="desensitized-field"
											  data-field-type="bankAccount"
											  data-enable-toggle="true">
										<c:out value="${ddPayment.payerAccountNbr}" />
										</span>
									</font></td>
									<td><font color="orange"> <c:out value="${ddPayment.transStsCde}" /></font></td>
									<td <c:if test="${ddPayment.transStsCde!='00001'}">bgcolor="#D3D3D3"</c:if>>
										<font color="red"><c:out value="${ddPayment.stsReason}" /></font>
									</td>
								</tr>
							</c:if>
							<c:if test="${ddPayment.receiptSts!='C' and ddPayment.receiptSts!='D'}">
								<tr align="center">
									<td><c:out value="${ddPayment.valueDte}" /></td>
									<td><c:out value="${ddPayment.paymentAmt}" /></td>
									<td>
										<!--ÍÑÃô×Ö¶Î-->
										<span class="desensitized-field"
											  data-field-type="name"
											  data-enable-toggle="false">
										<c:out value="${ddPayment.payerNme}" />
										</span>
									</td>
									<td><c:out value="${ddPayment.bankCde}" /></td>
									<td>
										<!--ÍÑÃô×Ö¶Î-->
										<span class="desensitized-field"
											  data-field-type="bankAccount"
											  data-enable-toggle="true">
										<c:out value="${ddPayment.payerAccountNbr}" />
										</span>
									</td>
									<td><c:if test="${ddPayment.transStsCde!='DirectDeposit'}">
											<c:out value="${ddPayment.transStsCde}" />
										</c:if>
									</td>
									<td <c:if test="${ddPayment.transStsCde!='00001'}">bgcolor="#D3D3D3"</c:if>>
										<div title="<c:out value="${ddPayment.stsReason}" />" style="width:250px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"><c:out value="${ddPayment.stsReason}" /></div>
									</td>
								</tr>
							</c:if>
						</c:forEach>
					
					</table>
					<input type="hidden" name="caseId" id="caseId" value="<c:out value="${caseId}"/>" />
		</form>
					<br />
					<br />
					<br />
					<br />
					<br />
					<br />
					<br />
					<br />
					<br />
					<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>