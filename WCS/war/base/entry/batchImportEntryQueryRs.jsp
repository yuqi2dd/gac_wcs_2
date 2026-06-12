<%@page contentType="text/html;charset=GBK" %>
<%
	String TABLE_COLOR= "blue"; //green red blue yellow purple 
%>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>
	var TABLE_NAME = "<fmt:message key='batchImportEntry.page.queryResult'/>";
</script>

<script language="javascript">
	function downloadResults(){
		// 获取查询参数构建下载URL
		var entryDateFrom = "${param.entryDateFrom}";
		var entryDateTo = "${param.entryDateTo}";
		var remittanceTimeSeqNo = "${param.remittanceTimeSeqNo}";
		var contractNo = "${param.contractNo}";
		var entryResult = "${param.entryResult}";
		var payeeBankName = "${param.payeeBankName}";
		var cmsPerson = "${param.cmsPerson}";
		var writeoffStatus = "${param.writeoffStatus}";

		var url = "<%=basePath%>base/blank.jsp?objectName=BatchImportEntry&objectEvent=DownloadQueryResult";
		url += "&entryDateFrom=" + encodeURIComponent(entryDateFrom);
		url += "&entryDateTo=" + encodeURIComponent(entryDateTo);
		url += "&remittanceTimeSeqNo=" + encodeURIComponent(remittanceTimeSeqNo);
		url += "&contractNo=" + encodeURIComponent(contractNo);
		url += "&entryResult=" + encodeURIComponent(entryResult);
		url += "&payeeBankName=" + encodeURIComponent(payeeBankName);
		url += "&cmsPerson=" + encodeURIComponent(cmsPerson);
		url += "&writeoffStatus=" + encodeURIComponent(writeoffStatus);

		window.open(url);
	}
</script>

<BR>

<c:choose>
	<c:when test="${not empty resultList}">
		<table class="dataTable table-striped table-hover table-border">
			<tbody>
			<tr>
				<td colspan="13" align="right">
					<button type="button" onclick="downloadResults()" class="btn green"><fmt:message key='batchImportEntry.action.downloadQueryResult'/></button>
				</td>
			</tr>
			</tbody>
		</table>

		<table class="dataTable table-striped table-hover table-border">
			<thead>
			<th><fmt:message key='batchImportEntry.field.sequenceNo'/></th>
			<th><fmt:message key='batchImportEntry.field.entryDate'/></th>
			<th><fmt:message key='batchImportEntry.field.contractNo'/></th>
			<th><fmt:message key='batchImportEntry.field.remittanceTimeSeqNo'/></th>
			<th><fmt:message key='batchImportEntry.field.amount'/></th>
			<th><fmt:message key='batchImportEntry.field.payAccountName'/></th>
			<th><fmt:message key='batchImportEntry.field.customerName'/></th>
			<th><fmt:message key='batchImportEntry.field.cmsPerson'/></th>
			<th><fmt:message key='batchImportEntry.field.reviewerPerson'/></th>
			<th><fmt:message key='batchImportEntry.field.inputPerson'/></th>
			<th><fmt:message key='batchImportEntry.field.payeeBankName'/></th>
			<th><fmt:message key='batchImportEntry.field.submitResult'/></th>
			<th><fmt:message key='batchImportEntry.field.entryResult'/></th>
			<th><fmt:message key='batchImportEntry.field.remark'/></th>
			</thead>
			<tbody>
			<c:forEach var="rs" items="${resultList}" varStatus="vs">
				<tr>
					<td><c:out value="${vs.index + 1}"/></td>
					<td><c:out value="${rs.ENTRY_DATE}"/></td>
					<td><c:out value="${rs.CONTRACT_NO}"/></td>
					<td><c:out value="${rs.REMITTANCE_TIME_SEQ_NO}"/></td>
					<td><c:out value="${rs.AMOUNT}"/></td>
					<td><c:out value="${rs.PAY_ACCOUNT_NAME}"/></td>
					<td><c:out value="${rs.CUSTOMER_NAME}"/></td>
					<td><c:out value="${rs.CMS_PERSON}"/></td>
					<td><c:out value="${rs.REVIEWER_PERSON}"/></td>
					<td><c:out value="${rs.INPUT_PERSON}"/></td>
					<td><c:out value="${rs.PAYEE_BANK_NAME}"/></td>
					<td>
						<c:choose>
							<c:when test="${rs.SUBMIT_RESULT=='Y'}">
								<fmt:message key='batchImportEntry.status.submit.Y'/>
							</c:when>
							<c:otherwise>
								<fmt:message key='batchImportEntry.status.submit.N'/>
							</c:otherwise>
						</c:choose>
					</td>
					<td>
						<c:choose>
							<c:when test="${rs.ENTRY_RESULT=='Y'}">
								<fmt:message key='batchImportEntry.status.entry.Y'/>
							</c:when>
							<c:otherwise>
								<fmt:message key='batchImportEntry.status.entry.N'/>
							</c:otherwise>
						</c:choose>
					</td>
					<td><c:out value="${rs.REMARK}"/></td>
				</tr>
			</c:forEach>
			</tbody>
		</table>
	</c:when>
	<c:otherwise>
		<table class="dataTable table-striped table-hover table-border">
			<tbody>
			<tr>
				<td align="center"><fmt:message key='batchImportEntry.tip.noRecordsFound'/></td>
			</tr>
			</tbody>
		</table>
	</c:otherwise>
</c:choose>

<BR>
<p><a href="<%=basePath %>base/entry/batchImportEntryQuery.jsp?objectName=BatchImportEntry&objectEvent=PreQuery"><fmt:message key='Back'/></a></p>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>