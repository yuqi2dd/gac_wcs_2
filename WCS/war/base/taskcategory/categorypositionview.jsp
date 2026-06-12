<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:Position:${userId}" />";
</script>
<c:set var="userId" value="${user.userId}" />

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			<th><fmt:message key="positionId"/></th>
			<th><fmt:message key="positionName"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="positions" items="${positionList}" varStatus="vt">
		<tr>
			<td><c:out value="${positions.positionId}" /></td>
			<td><c:out value="${positions.positionName}" /></td>
		</tr>
	</c:forEach>
</tbody>
</table>
	<div class="form-actions">
   <button type="button" onclick="window.location.href='categorypositionupdate.jsp?objectName=TaskCategory&objectEvent=PreSetMapping&taskCategoryId=<c:out value="${taskCategoryId}"/>'" class="btn <%=TABLE_COLOR%>">Update</button>
			
	<button type="button" onclick="window.location.href='taskcategoryview.jsp?objectName=TaskCategory&objectEvent=ViewDetail&taskCategoryId=<c:out value="${taskCategoryId}"/>'" class="btn default">Back</button>  
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>