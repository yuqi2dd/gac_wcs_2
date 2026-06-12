<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>

 	var TABLE_NAME = "<fmt:message key="MaintainHistory"/>";
 	
</script>
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			<th><fmt:message key="ModelType"/></th>
			<th><fmt:message key="operateType"/></th>
			<th><fmt:message key="operator"/></th>
			<th><fmt:message key="operateTime"/></th>
			<th><fmt:message key="Operation"/></th>
		</tr>
	</thead>
	<tbody>
		<c:forEach var="his" items="${thisObj.pager.pageData}" varStatus="vt1">
		<tr>
			<td><c:out value="${his.modleType}"/></td>
			<td><c:out value="${his.operateType}"/></td>
			<td><c:out value="${his.operator}"/></td>
			<td><c:out value="${his.operateTime}"/></td>
			<td><c:out value="${his.content}"/></td>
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




