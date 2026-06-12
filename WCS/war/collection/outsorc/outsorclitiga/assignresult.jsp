<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
</script>

<table class="dataTable table-striped table-hover table-border">
		<thead>
			<tr>
				<th><fmt:message key="contractNo" /></th>
				<th><fmt:message key="customerName" /></th>
				<th><fmt:message key="CaseSum.stateNme" /></th>
				<th><fmt:message key="outsourcetaskCategoryId" /></th>
				<th><fmt:message key="placType" /></th>
				<th><fmt:message key="placAmount" /></th>
				<th><fmt:message key="PositionName" /></th>
				<th><fmt:message key="outsourceRebackDate" /></th>
				<th><fmt:message key="litigataskCategoryId"/>
				<th><fmt:message key="litigaRebackDate" /></th>
				<th><fmt:message key="isAssignedSuccess" /></th>
			</tr>
		</thead>
		<tbody>
		<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
			<tr>
				<td><c:out value="${_row[0].contractNo}"/></td>
				<td><c:out value="${_row[4]}"/></td>
				<td><c:out value="${_row[3]}"/></td>
				<td><c:out value="${categoryMap[_row[5]].taskCategoryNameCn}"/></td>
				<td><span id="placName<c:out value="${_row[0].caseId}"/>"><c:out value="${placTypeMap[_row[0].placType]}"/></span></td>
				<td><span id="placAmount<c:out value="${_row[0].caseId}"/>"><c:out value="${_row[0].placAmount}"/></span></td>
				<td><span id="p<c:out value="${_row[0].caseId}"/>"><c:out value="${_row[1]}"/></span>
				</td>
				<td><span id="t<c:out value="${_row[0].caseId}"/>"><fmt:formatDate value="${_row[0].dueDate}" pattern="yyyy-MM-dd" /></span>
				</td>
				<td><c:out value="${categoryMap[_row[2].taskCategoryId].taskCategoryNameCn}"/></td>
				<td><span id="lt<c:out value="${_row[0].caseId}"/>"><fmt:formatDate value="${_row[2].dueDate}" pattern="yyyy-MM-dd" /></span>
				</td>
				<td>
				<c:if test ="${_row[0].status == 'A'}">
				Y
				</c:if>
				<c:if test ="${_row[0].status != 'A'}">
				N
				</c:if>
				</td>
			</tr>
		</c:forEach>
	</tbody>
	</table>
	<div class="form-actions">
	    <button type="button" class="btn blue" onclick="window.location.href='preassignlist.jsp?objectName=OutsourceAssign&objectEvent=QueryOutLit'"><fmt:message key="Back"/></button>                              
	</div>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
