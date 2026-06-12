<%@page contentType="text/html;charset=GBK" %>
<%
	String TABLE_COLOR= "blue"; //green red blue yellow purple 
%>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>
	var TABLE_NAME = "<fmt:message key='batchImportEntry.page.importResult'/>";
	
	function confirmImportClick() {
		var btn = document.getElementById("confirmImport");
		if (btn) {
			btn.disabled = true;
			btn.style.cursor = "not-allowed";
			btn.style.opacity = "0.6";
			// btn.innerHTML = "提交中...";
		}
		document.getElementById("form1").submit();
	}
</script>
<BR>

<c:if test="${checkResult=='Y'}">
	<!-- 显示统计信息 -->
	<c:forEach var="rs" items="${rsList}" varStatus="vs">
		<c:if test="${rs.isSummary}">
			<table class="dataTable table-striped table-hover table-border">
				<tbody>
				<tr>
					<td class="tdTitle"><fmt:message key='batchImportEntry.summary.totalCount'/>：</td>
					<td><c:out value="${rs.totalCount}"/></td>
					<td class="tdTitle"><fmt:message key='batchImportEntry.summary.beforeWriteoffSuccessCount'/>：</td>
					<td><c:out value="${rs.beforeWriteoffSuccessCount}"/></td>
					<td class="tdTitle"><fmt:message key='batchImportEntry.summary.beforeWriteoffFailCount'/>：</td>
					<td><c:out value="${rs.beforeWriteoffFailCount}"/></td>
				</tr>
				<tr>
					<td class="tdTitle"><fmt:message key='batchImportEntry.summary.afterWriteoffSuccessCount'/>：</td>
					<td><c:out value="${rs.afterWriteoffSuccessCount}"/></td>
					<td class="tdTitle"><fmt:message key='batchImportEntry.summary.afterWriteoffFailCount'/>：</td>
					<td><c:out value="${rs.afterWriteoffFailCount}"/></td>
					<td class="tdTitle"><fmt:message key='batchImportEntry.summary.contractNotExistCount'/>：</td>
					<td><c:out value="${rs.contractNotExistCount}"/></td>
				</tr>
				</tbody>
			</table>
			<BR>
		</c:if>
	</c:forEach>

	<form id="form1" value='form1' action='batchImportEntryConfirm.jsp?objectName=BatchImportEntry&objectEvent=ConfirmImport' method="post">
		<table class="dataTable table-striped table-hover table-border">
			<thead>
			<th><fmt:message key='batchImportEntry.field.sequenceNo'/></th>
				<%--<th><fmt:message key='batchImportEntry.field.entryDate'/></th>--%>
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
			<c:set var="i" value="0"/>
			<c:forEach var="rs" items="${rsList}" varStatus="vs">
				<c:if test="${!rs.isSummary}">
					<c:choose>
						<c:when test="${not empty rs.remark}">
							<tr style="background-color: #ffcccc;">
						</c:when>
						<c:otherwise>
							<tr>
						</c:otherwise>
					</c:choose>
					<c:set var="i" value="${i+1}"/>
					<td><c:out value="${i}"/></td>
					<%--<td><c:out value="${vs.index + 1}"/></td>--%>
					<%--<td><c:out value="${rs.entryDate}"/></td>--%>
					<td><c:out value="${rs.contractNo}"/></td>
					<td><c:out value="${rs.remittanceTimeSeqNo}"/></td>
					<td><c:out value="${rs.amount}"/></td>
					<td><c:out value="${rs.payAccountName}"/></td>
					<td><c:out value="${rs.customerName}"/></td>
					<td><c:out value="${rs.cmsPerson}"/></td>
					<td><c:out value="${rs.reviewerPerson}"/></td>
					<td><c:out value="${rs.inputPerson}"/></td>
					<td><c:out value="${rs.payeeBankName}"/></td>
					<td>
						<fmt:message key='batchImportEntry.status.submit.T'/>
					</td>
					<td>

					</td>
					<td><c:out value="${rs.remark}"/></td>
					</tr>
				</c:if>
			</c:forEach>
			</tbody>
		</table>


		<!-- 底部按钮区域：统一样式并排居中显示 -->
		<div style="text-align: center; margin-top: 30px; padding: 20px 0; background-color: #f8f9fa; border-radius: 8px; border: 1px solid #e9ecef;">
			<button id="confirmImport" type="button" onclick="confirmImportClick()" class="btn blue" style="margin-right: 15px; padding: 12px 24px; font-size: 14px; border-radius: 6px; box-shadow: 0 2px 6px rgba(0,0,0,0.15); border: none; cursor: pointer; font-weight: 500; transition: all 0.3s ease;">
				<fmt:message key='batchImportEntry.action.confirmImport'/>
			</button>
			<button type="button" onclick="window.location.href='<%=basePath %>base/entry/batchImportEntry.jsp?objectName=BatchImportEntry&objectEvent=PreImport'" class="btn gray" style="margin-left: 15px; padding: 12px 24px; font-size: 14px; border-radius: 6px; box-shadow: 0 2px 6px rgba(0,0,0,0.15); border: none; cursor: pointer; font-weight: 500; transition: all 0.3s ease;">
				<fmt:message key='Back'/>
			</button>
		</div>

	</form>
</c:if>

<c:if test="${checkResult=='E'}">
	<table class="dataTable table-striped table-hover table-border">
		<c:forEach var="rs" items="${rsList}" varStatus="vs">
			<tr style="background-color: red; ">
				<td><c:out value="${rs.errorStr}"/></td>
			</tr>
		</c:forEach>
	</table>

	<!-- 错误情况下的返回按钮区域 -->
	<div style="text-align: center; margin-top: 30px; padding: 20px 0; background-color: #f8f9fa; border-radius: 8px; border: 1px solid #e9ecef;">
		<button type="button" onclick="window.location.href='<%=basePath %>base/entry/batchImportEntry.jsp?objectName=BatchImportEntry&objectEvent=PreImport'" class="btn gray" style="padding: 12px 24px; font-size: 14px; border-radius: 6px; box-shadow: 0 2px 6px rgba(0,0,0,0.15); border: none; cursor: pointer; font-weight: 500; transition: all 0.3s ease;">
			<fmt:message key='Back'/>
		</button>
	</div>
</c:if>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>