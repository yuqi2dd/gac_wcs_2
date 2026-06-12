<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />"+":"+"<c:out value="${position.positionId}" />";
 	
</script>
<c:set var="pkValue" value="${position.positionId}" />
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
	
	    <th><fmt:message key="RoleID"/></th>
			<th><fmt:message key="RoleName"/></th>
			<th><fmt:message key="RoleDescription"/></th>
			<th>
		     <a class="btn green" href="positionroleupdate.jsp?objectName=Position&objectEvent=PreSetMapping&positionId=<c:out value="${pkValue}"/>"><span class="fa-plus"></span>New</a>
		    </th>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	
		<c:forEach var="role" items="${thisObj.pager.pageData}" varStatus="vt1">
		<tr>
			
			<td><c:out value="${role.roleId}"/></td>
			<td><c:out value="${role.roleName}"/></td>
			<td><c:out value="${role.roleDesc}"/></td>
			<td>
			<a onclick="del();"  href="rolepositionlist.jsp?objectName=Position&objectEvent=RemoveRole&roleId=<c:out value="${role.roleId}"/>&positionId=<c:out value="${pkValue}"/>"><fmt:message key="delete" /></a>
			</td>
			</tr>
	</c:forEach>
	
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript"> 
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
</script>


