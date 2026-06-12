<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME ="<fmt:message key='terminaluserlist'/>";
 	
 	function del() {
		if (!confirm("Are you sure delete?")) {
			window.event.returnValue = false;
		}
	}
</script>
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			<th><fmt:message key ='terminalUser.userId'/></th>
			<th><fmt:message key ='terminalUser.terminalId'/></th>
		    <th><fmt:message key ='terminalUser.positionId'/></th>
		    <th><fmt:message key ='terminalUser.isValid'/></th>
		    <th><fmt:message key ='terminalUser.isMonitor'/></th>
		    <th><fmt:message key ='terminalUser.isLeader'/></th>
		    <th><fmt:message key ='terminalUser.createDatetime'/></th>
		    <th><fmt:message key ='terminalUser.createUser'/></th>
		    <th><fmt:message key ='terminalUser.updateDatetime'/></th>
		    <th><fmt:message key ='terminalUser.updateUser'/></th>
		    <th>
		      <a class="btn blue" href="terminalUserNew.jsp?objectName=TerminalUserManager&objectEvent=PreAdd">New</a>
		    </th>
		</tr>
	</thead>
	<tbody>
		<c:forEach var="_row" items="${list}" varStatus="vt">
			<tr>
				<td><c:out value="${_row['user_id']}" /></td>
			 	<td><c:out value="${_row['terminal_id']}" /></td>
			 	<td><c:out value="${_row['position_id']}" /></td>
			 	<td><c:out value="${_row['is_valid']}" /></td>
			 	<td><c:out value="${_row['is_monitor']}" /></td>
			 	<td><c:out value="${_row['is_leader']}" /></td>
			 	<td><fmt:formatDate value="${_row['create_datetime']}" pattern="yyyy-MM-dd hh:mm"/></td>
			 	<td><c:out value="${_row['create_user']}" /></td>
			 	<td><fmt:formatDate value="${_row['update_datetime']}" pattern="yyyy-MM-dd hh:mm"/></td>
			 	<td><c:out value="${_row['update_user']}" /></td>
			 	<td>
					<a href="terminalUserEdit.jsp?objectName=TerminalUserManager&objectEvent=PreUpdate&id=<c:out value="${_row['id']}"/>"><fmt:message key="Edit" /></a>
					|
					<a onclick="del();" href="terminaluserlist.jsp?objectName=TerminalUserManager&objectEvent=Delete&id=<c:out value="${_row['id']}"/>"><fmt:message key="delete" /></a>
				</td>
		 	</tr>
		 </c:forEach>
	</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>


