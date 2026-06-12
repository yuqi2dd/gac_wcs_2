<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />"+":"+"<c:out value="${position.positionId}" />";
 	
</script>
<c:set var="pkValue" value="${position.positionId}" />
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key="userLoginName"/></th>
			<th><fmt:message key="PositionName"/></th>
	   		<th><fmt:message key="userNameCn"/></th>
			<th><fmt:message key="power"/></th>
			<th>
		     <a class="btn green" href="positionuserupdate.jsp?objectName=Position&objectEvent=PreSetMapping&positionId=<c:out value="${pkValue}"/>"><span class="fa-plus"></span>New</a>
		    </th>
		</tr>
	</thead>
	<tbody>
		<c:forEach var="up" items="${ups}" >
		<tr>
			<td><c:out value="${up['USERID']}"/></td>
			<td><c:out value="${up['POSNAM']}"/></td>
			<td><c:out value="${up['USERNAM']}"/></td>
			<td><c:out value="${up['POWER']}"/></td>
			<td>
			<a onclick="del();"  href="userpositionlist.jsp?objectName=Position&objectEvent=RemoveUser&userId=<c:out value="${up['USERID']}"/>&positionId=<c:out value="${pkValue}"/>"><fmt:message key="delete" /></a>
			|
			<a href="positionuserview.jsp?objectName=Position&objectEvent=PreUpdateUserPos&userId=<c:out value="${up['USERID']}"/>&positionId=<c:out value="${pkValue}"/>"><fmt:message key="UpdatePower" /></a>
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


