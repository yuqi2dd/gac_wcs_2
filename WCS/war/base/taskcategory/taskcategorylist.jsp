<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
</script>

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		    <th><a class="btn blue" href="taskcategorynew.jsp?objectName=TaskCategory&objectEvent=PreAdd"><span class="fa-plus"></span>New</a></th>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
			<th><c:out value="${_hdr.showName}" /></th>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="row" items="${thisObj.pager.pageData}">
		<tr>
			<td>
			
			<a href="taskcategoryview.jsp?objectName=TaskCategory&objectEvent=ViewDetail&taskCategoryId=<c:out value="${row.taskCategoryId}"/>"><fmt:message key="View" /></a>
			|
			<a href="taskcategoryupdate.jsp?objectName=TaskCategory&objectEvent=PreUpdate&taskCategoryId=<c:out value="${row.taskCategoryId}"/>"><fmt:message key="Edit" /></a>
			<c:if test="${'N'==row.isSysCategory}">
			|
			<a href="taskcategorylist.jsp?objectName=TaskCategory&objectEvent=Remove&taskCategoryId=<c:out value="${row.taskCategoryId}"/>"><fmt:message key="delete" /></a>
			</c:if>
			</td>
			<td><c:out value="${row.taskCategoryId}" /></td>
			<td><c:out value="${row.taskCategoryNameCn}" /></td>
			<td><c:out value="${row.taskCategoryNameEn}" /></td>
			<td><c:out value="${row.hangupFlag}" /></td>
			<td><c:out value="${row.assignMethod}" /></td>
			<td><c:out value="${row.assignStrategy}" /></td>
			<td><c:out value="${row.hand}" /></td>
			<td><c:out value="${row.isSysCategory}" /></td>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>