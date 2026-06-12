<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="TaskCategoryPosition"/>";
</script>

<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key="taskCategoryId"/></th>
			<th><fmt:message key="PositionId"/></th>
			<th><fmt:message key="power"/></th>
			<th><a class="btn blue" href="categorypositionnew.jsp?objectName=CategoryPosition&objectEvent=PreAdd&taskCategoryId=<c:out value="${taskCategoryId}"/>"><span class="fa-plus"></span>New</a></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="pos" items="${tcps}" varStatus="vt">
		<tr>
			<td><c:out value="${pos[1]}"/></td>
			<td><c:out value="${pos[2]}"/></td>
			<td><c:out value="${pos[0].power}"/></td>
			<td>
			<a href="categorypositionlist.jsp?objectName=CategoryPosition&objectEvent=Remove&positionId=<c:out value="${pos[0].id.positionId}"/>&taskCategoryId=<c:out value="${taskCategoryId}"/>"><fmt:message key="delete" /></a>
			|
			<a href="categorypositionview.jsp?objectName=CategoryPosition&objectEvent=View&positionId=<c:out value="${pos[0].id.positionId}"/>&taskCategoryId=<c:out value="${taskCategoryId}"/>"><fmt:message key="Edit" /></a>
			</td>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>