<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<fmt:message key="logFileManage"/>";
 	var TABLE_NAME = "<fmt:message key="logFileManage"/>";
</script>

<table class="dataTable table-striped table-hover">
	<thead class="flip-content">
		<tr>
		    <th>#</th>
	    	<th><fmt:message key="caseTypeId"></fmt:message></th>
			<th><fmt:message key="logType"/></th>
			<th><fmt:message key="fileName"/></th>
			<th><fmt:message key="fileSize"/></th>
			<th><fmt:message key="createDate"/></th>
		</tr>
	</thead>
	<tbody>
    <c:forEach var="_row" items="${thisObj.pager.pageData}">
		<tr>
			<td>
				<std:urlencode var="_pkValue" value="${_row.ID}" />
				<a href="<%=basePath%>base/blank.jsp?objectName=GetLog&objectEvent=DownLoad&logType=<c:out value='${_row.logType}'/>&fileName=<c:out value='${_row.fileName}'/>" target="_blank"><fmt:message key="downLoad"/></a>
			</td>
			<td><fmt:message key="${_row.caseTypeId}"/></td>
			<td><fmt:message key="${_row.logType}"/></td>
			<td><c:out value="${_row.fileName}"/></td>
			<td><c:out value ="${_row.fileSize}"/></td>
			<td><fmt:formatDate value="${_row.createDate}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
