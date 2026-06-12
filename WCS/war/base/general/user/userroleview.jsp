<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:Role:${userId}" />";
</script>
<c:set var="userId" value="${userId}" />

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			
			<th><fmt:message key="RoleID"/></th>
			<th><fmt:message key="RoleName"/></th>
			<th><fmt:message key="RoleDescription"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="rolelistall" items="${rolelistall}" varStatus="vt">
		<tr>
			
			<td>
				<c:out value="${rolelistall.role.roleId}" />
			</td>
			<td>
				<c:out value="${rolelistall.role.roleName}" />
			</td>
			<td>
				<c:out value="${rolelistall.role.roleDesc}" />
			</td>
		</tr>
	</c:forEach>
</tbody>
</table>
	<div class="form-actions">
   		
	<button type="button" onclick="window.location.href='userviews.jsp?objectName=User&objectEvent=ViewDetail&userId=<c:out value="${userId}"/>'" class="btn default">Back</button>  
</div>

<%@ include file="/basepage/module/datalist_footer.jsp" %>