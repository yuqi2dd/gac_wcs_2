<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
</script>

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		  <th></th>
			<th><fmt:message key="orgId"/></th>
			<th><fmt:message key="orgName"/></th>
			<th><fmt:message key="orgDesc"/></th>
			
		</tr>
	</thead>
	<tbody>
	
		<tr>
			<td></td>
			<td><c:out value="${org.orgId}"/></td>
			<td><c:out value="${org.orgName}"/></td>
			<td><c:out value="${org.orgDesc}"/></td>
		
			</tr>
	</tbody>
</table>

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		    <th>#</th>
			<th><fmt:message key="positionId"/></th>
			<th><fmt:message key="positionName"/></th>
			<th><fmt:message key="positionDesc"/></th>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="position" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
				
				
				
			 </td>
			<td><c:out value="${position.positionId}"/></td>
			<td><c:out value="${position.positionName}"/></td>
			<td><c:out value="${position.positionDesc}"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
<div class="form-actions">
   <button type="button" class="btn <%=TABLE_COLOR%>" onclick="window.location.href='position_org_new.jsp?objectName=Position&objectEvent=PreAdd&orgId=<c:out value="${org.orgId}"/>'"><fmt:message key="Add"/></button>                              
</div>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
