<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="AgentRate" />";
</script>

<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
		    <th>
		     <a class="btn blue" href="agentratenew.jsp?objectName=AgentRate&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
		    </th>
			<th><fmt:message key="AgentId"/></th>
			<th><fmt:message key="AgentName"/></th>
			<th><fmt:message key="rateFirst"/></th>
			<th><fmt:message key="rateSecond"/></th>
			<th><fmt:message key="rateThird"/></th>
			<th><fmt:message key="rateFour"/></th>
			<th><fmt:message key="rateFive"/></th>
			<th><fmt:message key="rateSix"/></th>
			<th><fmt:message key="rateSeven"/></th>
			<th><fmt:message key="rateEight"/></th>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="agentRate" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
			<a href="agentrateview.jsp?objectName=AgentRate&objectEvent=View&agentId=<c:out value="${agentRate[0].agentId}"/>"><fmt:message key="View" /></a>
			|
			<a href="agentrateupdate.jsp?objectName=AgentRate&objectEvent=PreUpdate&agentId=<c:out value="${agentRate[0].agentId}"/>"><fmt:message key="Edit" /></a>
			|
			<a onclick="del();" href="agentratelist.jsp?objectName=AgentRate&objectEvent=Delete&agentId=<c:out value="${agentRate[0].agentId}"/>"><fmt:message key="delete" /></a>
			</td>
			<td><c:out value="${agentRate[0].agentId}" /></td>
			<td><c:out value="${agentRate[1]}" /></td>
			<td><c:out value="${agentRate[0].rateFirst}" /></td>
			<td><c:out value="${agentRate[0].rateSecond}" /></td>
			<td><c:out value="${agentRate[0].rateThird}" /></td>
			<td><c:out value="${agentRate[0].rateFour}" /></td>
			<td><c:out value="${agentRate[0].rateFive}" /></td>
			<td><c:out value="${agentRate[0].rateSix}" /></td>
			<td><c:out value="${agentRate[0].rateSeven}" /></td>
			<td><c:out value="${agentRate[0].rateEight}" /></td>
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