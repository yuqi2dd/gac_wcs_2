<%@page contentType="text/html;charset=GBK" %>
<%
	String TABLE_COLOR= "blue"; //green red blue yellow purple 
%>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>
	var TABLE_NAME = "<fmt:message key='batchImportEntry.page.confirmResult'/>";
</script>
<BR>

<c:if test="${type=='S'}">
	<!-- 显示统计信息 -->
	<c:forEach var="rs" items="${resultList}" varStatus="vs">
		<c:if test="${rs.isSummary}">
			<table class="dataTable table-striped table-hover table-border">
				<tbody>
				<tr>
					<td class="tdTitle"><fmt:message key='batchImportEntry.summary.totalCount'/>：</td>
					<td><c:out value="${rs.totalCount}"/></td>
					<td class="tdTitle"><fmt:message key='batchImportEntry.summary.validationSuccessCount'/>：</td>
					<td><c:out value="${rs.validationSuccessCount}"/></td>
					<td class="tdTitle" rowspan="3"><fmt:message key='batchImportEntry.summary.contractNotExistCount'/>：</td>
					<td rowspan="3"><c:out value="${rs.contractNotExistCount}"/></td>
				</tr>
				<tr>
					<td class="tdTitle"><fmt:message key='batchImportEntry.summary.beforeCmsSuccessCount'/>：</td>
					<td><c:out value="${rs.beforeCmsSuccessCount}"/></td>
					<td class="tdTitle"><fmt:message key='batchImportEntry.summary.beforeCmsFailCount'/>：</td>
					<td><c:out value="${rs.beforeCmsFailCount}"/></td>
				</tr>
				<tr>
					<td class="tdTitle"><fmt:message key='batchImportEntry.summary.afterWcsSuccessCount'/>：</td>
					<td><c:out value="${rs.afterWcsSuccessCount}"/></td>
					<td class="tdTitle"><fmt:message key='batchImportEntry.summary.afterWcsFailCount'/>：</td>
					<td><c:out value="${rs.afterWcsFailCount}"/></td>

				</tr>
				</tbody>
			</table>
			<BR>
		</c:if>
	</c:forEach>

	<table class="dataTable table-striped table-hover table-border">
		<thead>
		<th><fmt:message key='batchImportEntry.field.sequenceNo'/></th>
		<th><fmt:message key='batchImportEntry.field.contractNo'/></th>
		<th><fmt:message key='batchImportEntry.field.remittanceTimeSeqNo'/></th>
		<th><fmt:message key='batchImportEntry.field.amount'/></th>
		<th><fmt:message key='batchImportEntry.field.payeeBankName'/></th>
		<th><fmt:message key='batchImportEntry.field.cmsPerson'/></th>
		<th><fmt:message key='batchImportEntry.field.inputPerson'/></th>
		<th><fmt:message key='batchImportEntry.field.reviewerPerson'/></th>
		<th><fmt:message key='batchImportEntry.field.submitResult'/></th>
		<th><fmt:message key='batchImportEntry.field.entryResult'/></th>
		<th><fmt:message key='batchImportEntry.field.remark'/></th>
		</thead>
		<tbody>
		<c:set var="i" value="0"/>
		<c:forEach var="rs" items="${resultList}" varStatus="vs">
			<c:if test="${!rs.isSummary}">
				<tr>

					<c:set var="i" value="${i+1}"/>
					<td><c:out value="${i}"/></td>
						<%--<td><c:out value="${vs.index + 1}"/></td>--%>
					<td><c:out value="${rs.contractNo}"/></td>
					<td><c:out value="${rs.remittanceTimeSeqNo}"/></td>
					<td><c:out value="${rs.amount}"/></td>
					<td><c:out value="${rs.payeeBankName}"/></td>
					<td><c:out value="${rs.cmsPerson}"/></td>
					<td><c:out value="${rs.inputPerson}"/></td>
					<td><c:out value="${rs.reviewerPerson}"/></td>
					<td>
						<c:choose>
							<c:when test="${rs.submitResult == 'T'}">
								<fmt:message key='batchImportEntry.status.submit.T'/>
							</c:when>
							<c:when test="${rs.submitResult == 'Y'}">
								<fmt:message key='batchImportEntry.status.submit.Y'/>
							</c:when>
							<c:when test="${rs.submitResult == 'N'}">
								<fmt:message key='batchImportEntry.status.submit.N'/>
							</c:when>
							<c:otherwise>
								<%--<fmt:message key='batchImportEntry.status.submit.T'/>--%>
							</c:otherwise>
						</c:choose>
					</td>
					<td>
						<c:choose>
							<c:when test="${rs.entryResult == 'E'}">
								<fmt:message key='batchImportEntry.status.entry.E'/>
							</c:when>
							<c:when test="${rs.entryResult == 'N'}">
								<fmt:message key='batchImportEntry.status.entry.N'/>
							</c:when>
							<c:when test="${rs.entryResult == 'P'}">
								<fmt:message key='batchImportEntry.status.entry.P'/>
							</c:when>
							<c:when test="${rs.entryResult == 'F'}">
								<fmt:message key='batchImportEntry.status.entry.F'/>
							</c:when>
							<c:when test="${rs.entryResult == 'R'}">
								<fmt:message key='batchImportEntry.status.entry.R'/>
							</c:when>
							<c:when test="${rs.entryResult == 'Y'}">
								<fmt:message key='batchImportEntry.status.entry.Y'/>
							</c:when>
							<c:otherwise>
								<!-- 入账结果为空时显示空白 -->
							</c:otherwise>
						</c:choose>
					</td>
					<td><c:out value="${rs.remark}"/></td>
					<!-- 获取导入批次号用于下载 -->
					<c:set var="importSeqNo" value="${rs.importSeqNo}" />
				</tr>
			</c:if>
		</c:forEach>
		</tbody>
	</table>




	<!-- 底部按钮区域：统一样式并排居中显示 -->
	<div style="text-align: center; margin-top: 20px;">
		<a href="<%=basePath%>base/blank.jsp?objectName=BatchImportEntry&objectEvent=DownloadResult&importSeqNo=<c:out value="${importSeqNo}" /> " target="_blank" class="btn blue" style="margin-right: 10px;">
			<fmt:message key='batchImportEntry.action.downloadResult'/>
		</a>
		<a href="<%=basePath %>base/entry/batchImportEntry.jsp?objectName=BatchImportEntry&objectEvent=PreImport" class="btn gray" style="margin-left: 10px;">
			<fmt:message key='Back'/>
		</a>
	</div>
</c:if>

<c:if test="${type=='F'}">
	<table class="dataTable table-striped table-hover table-border">
		<tbody>
		<c:forEach var="rs" items="${resultList}" varStatus="vs">
			<tr>
				<td align="center"><c:out value="${rs.errorStr}"/></td>
			</tr>
		</c:forEach>
		</tbody>
	</table>
</c:if>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>