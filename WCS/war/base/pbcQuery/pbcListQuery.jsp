<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
	// var TABLE_NAME ="征信报告查询";

	function del(id){
		if (confirm("确认是否删除?")) {
			var url = "operatelinklist.jsp?objectName=OperateLink&objectEvent=Delete";
			window.location = url + "&id="+id;
		}
	}

</script>
<%--<form id="form1" action="pbcListQuery.jsp?objectName=PbcQuery&objectEvent=ListQuery" method="post">
	<table class="dataTable table-striped table-hover">
		<tr>
			<td>证件类型：
				<select name="idType" id="idType">
					<c:forEach var="items" items="${idTypeList}">
						<option <c:if test="${idType==items.id}">selected</c:if> value="<c:out value="${items.id}"/>">
							<c:out value="${items.value}"/>
						</option>
					</c:forEach>
				</select>
			</td>
			<td>证件号码：
				<input type="text" name="idNumber" id="idNumber" />
			</td>
			<td>
				<input type="submit" class="btn btnSmall colors" value="<fmt:message key='Search'/>" />
			</td>
		</tr>
	</table>
</form>--%>
<table class="dataTable table-striped table-hover">
	<thead>
	<tr>
		<th>证件类型</th>
		<th>证件号码</th>
		<th>报告标识符</th>
		<th>报告编号</th>
		<th>查得时间</th>
		<th>查询原因</th>
	</tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${pbcRecordList}" varStatus="vt">
		<tr>
			<td><c:out value="${_row.idType}" /></td>
			<td><c:out value="${_row.idNumber}" /></td>
			<td><a href="<%=basePath%>base/pbcQuery/pbcDetailQuery.jsp?objectName=PbcQuery&objectEvent=DetailQuery&code=<c:out value="${_row.code}" />">查阅</a></td>
			<td><c:out value="${_row.pkId}" /></td>
			<td><c:out value="${_row.searchDate}" /></td>
			<td><c:out value="${_row.searchReason}" /></td>
		</tr>
	</c:forEach>
	</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>