<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="controllerCity"/>:<c:out value="${city['NAME']}"/>";
</script>

<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key="cityCode"/></th>
			<th><fmt:message key="cityName"/></th>
			<th><fmt:message key="PositionId"/></th>
			<th><fmt:message key="PositionName"/></th>
			<th><fmt:message key="power"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="pos" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td><c:out value="${pos['CDE']}"/></td>
			<td><c:out value="${pos['NME']}"/></td>
			<td><c:out value="${pos['POSID']}"/></td>
			<td><c:out value="${pos['POSNAME']}"/></td>
			<td><c:out value="${pos['POWER']}"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>