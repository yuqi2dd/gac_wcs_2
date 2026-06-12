<%@page contentType="text/html;charset=GBK" %>
<%
	String TABLE_COLOR= "blue"; //green red blue yellow purple 
%>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script type="text/javascript">
	var TABLE_NAME = "<fmt:message key='batchImportEntry.page.query'/>";

	function queryEntries(){
		document.form1.action="<%=basePath%>base/entry/batchImportEntryQueryRs.jsp?objectName=BatchImportEntry&objectEvent=QueryBatchEntries";
		form1.submit();
	}
</script>

<BR>
<form name="form1" method="post" action="">
	<table class="dataTable table-striped table-hover table-border">
		<tbody>
		<tr>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.entryDateFrom'/>£º</td>
			<td>
				<input id="entryDateFrom" name="entryDateFrom" type="text" size="12" value="${param.entryDateFrom}"
					   onclick="WdatePicker({dateFmt:'yyyy-MM-dd'})" readonly="readonly"/>
			</td>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.entryDateTo'/>£º</td>
			<td>
				<input id="entryDateTo" name="entryDateTo" type="text" size="12" value="${param.entryDateTo}"
					   onclick="WdatePicker({dateFmt:'yyyy-MM-dd'})" readonly="readonly"/>
			</td>
		</tr>
		<tr>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.remittanceTimeSeqNo'/>£º</td>
			<td>
				<input id="remittanceTimeSeqNo" name="remittanceTimeSeqNo" type="text" size="20" value="${param.remittanceTimeSeqNo}"/>
			</td>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.contractNo'/>£º</td>
			<td>
				<input id="contractNo" name="contractNo" type="text" size="20" value="${param.contractNo}"/>
			</td>
		</tr>
		<tr>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.entryResult'/>£º</td>
			<td>
				<select id="entryResult" name="entryResult">
					<option value=""><fmt:message key='batchImportEntry.tip.pleaseSelect'/></option>
					<option value="Y" ${param.entryResult=='Y'?'selected':''}><fmt:message key='batchImportEntry.status.entry.Y'/></option>
					<option value="N" ${param.entryResult=='N'?'selected':''}><fmt:message key='batchImportEntry.status.entry.N'/></option>
				</select>
			</td>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.payeeBankName'/>£º</td>
			<td>
				<input id="payeeBankName" name="payeeBankName" type="text" size="20" value="${param.payeeBankName}"/>
			</td>
		</tr>
		<tr>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.cmsPerson'/>£º</td>
			<td>
				<input id="cmsPerson" name="cmsPerson" type="text" size="20" value="${param.cmsPerson}"/>
			</td>
			<td class="tdTitle"><fmt:message key='batchImportEntry.query.writeoffStatus'/>£º</td>
			<td>
				<select id="writeoffStatus" name="writeoffStatus">
					<option value=""><fmt:message key='batchImportEntry.tip.pleaseSelect'/></option>
					<option value="Y" ${param.writeoffStatus=='Y'?'selected':''}><fmt:message key='batchImportEntry.status.writeoff.Y'/></option>
					<option value="N" ${param.writeoffStatus=='N'?'selected':''}><fmt:message key='batchImportEntry.status.writeoff.N'/></option>
					<option value="N" ${param.writeoffStatus=='E'?'selected':''}><fmt:message key='batchImportEntry.status.writeoff.E'/></option>
				</select>
			</td>
		</tr>
		<tr>
			<td colspan="4" align="center">
				<button type="button" onclick="queryEntries()" class="btn <%=TABLE_COLOR%>"><fmt:message key='batchImportEntry.action.search'/></button>
			</td>
		</tr>
		</tbody>
	</table>
</form>

<BR>
<p><a href="<%=basePath %>base/entry/batchImportEntry.jsp?objectName=BatchImportEntry&objectEvent=PreImport"><fmt:message key='Back'/></a></p>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>