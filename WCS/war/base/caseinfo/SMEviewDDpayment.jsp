<%@include file="/base/web_engine.jsp"%>
<fmt:setLocale value='${sessionScope.language }' />
<%@page contentType="text/html;charset=GBK"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<title>Workbench Collection System Home</title>
<%@ include file="/basepage/header.jsp"%>

<!-- 引入水印功能 -->
<%@include file="/basepage/module/watermark.jsp" %>
<!-- 引入脱敏小眼睛悬浮组件 -->
<%@include file="/basepage/module/desensitization_eye.jsp" %>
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
		function reloadInfo(contract){
			var url = "<%=basePath%>base/caseinfo/SMEajaxviewDDpayment.jsp?objectName=SMECase&objectEvent=ViewDDpayment&caseId=<c:out value="${caseId}"/>";
			var data = {contractId:contract.CONTRACT_ID,contractNo:contract.CONTRACT_NO};
			$.ajax({
				  type: 'get',
				  url: url,
				  data: data,
				  async:false,
				  timeout:1000,
				  success: function(result){
					  //alert(result);
					  $("#formContent").hide().html(result).show("slow");
			      }
			});
		}
		function ajaxQuery(){
			var url = "<%=basePath%>base/caseinfo/SMEajaxviewDDpayment.jsp?objectName=SMECase&objectEvent=ViewDDpayment&caseId=<c:out value="${caseId}"/>";
			var data = {contractNo:$("#contractNo").val(),deductionResult:$("#deductionResult").val()};
			$.ajax({
				  type: 'get',
				  url: url,
				  data: data,
				  async:false,
				  timeout:1000,
				  success: function(result){
					  //alert(result);
					  $("#formContent").hide().html(result).show("slow");
			      }
			});
		}
		function SetCwinHeight(iframeid){
			try{
				var iframe = document.getElementById(iframeid);
				var bHeight = iframe.contentWindow.document.body.clientHeight;
				var dHeight = iframe.contentWindow.document.documentElement.scrollHeight;
				var height = 0;
				if(iframeid != "cdmsFrm"){
					height = Math.min(bHeight,dHeight);
				}else{
					height = Math.max(bHeight,dHeight);
				}
				iframe.height = height;
			}catch(e){
			}
		}
</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>

	<div class="page-content">
		<!-- 合同列表 -->
		<!-- BEGIN CONTRACT list info-->
		<div style="width:100%">
			<IFRAME id="ContractListWin" name="ContractListWin" FRAMEBORDER=0
				SCROLLING=AUTO width=100% height="100%" onload="Javascript:SetCwinHeight('ContractListWin')"
				SRC='<%=basePath%>base/contractquery/SMEContractList.jsp?objectName=SMEContractQuery&objectEvent=QueryContractList&caseId=<c:out value="${caseId}"/>'>
			</IFRAME>
		</div>
		<!-- END CONTRACT list info-->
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
<div id="formContent">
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
					<td><font color="red">
						<!--脱敏字段-->
						<span class="desensitized-field"
							  data-field-type="bankAccount"
							  data-enable-toggle="true">
                                    <c:out value="${ddPayment.payerAccountNbr}"/>
                        </span>
					</font></td>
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
					<td>
						<!--脱敏字段-->
						<span class="desensitized-field"
							  data-field-type="bankAccount"
							  data-enable-toggle="true">
                                    <c:out value="${ddPayment.payerAccountNbr}"/>
                        </span>
					</td>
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
</div>
</div>
<div style="height:30%"></div>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>
