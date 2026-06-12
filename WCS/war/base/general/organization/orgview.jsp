<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
</script>

<table class="dataTable table-border">
	<tbody>
		<tr>
			<td><c:out value="${record.orgId}"/></td>
			<td><c:out value="${record.orgName}"/></td>
			<td><c:out value="${record.orgDesc}"/></td>
			<td><a href="orgupdate.jsp?objectName=Org&objectEvent=PreUpdate&orgId=<c:out value="${record.orgId}"/>"><fmt:message key="Edit" /></a></td>
		</tr>
	</tbody>
</table>

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		    <th>#</th>
			<th><fmt:message key="orgId"/></th>
			<th><fmt:message key="orgName"/></th>
			<th><fmt:message key="orgDesc"/></th>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="org" items="${subOrgList}" varStatus="vt">
		<tr>
			<td> </td>
			<td><c:out value="${org.orgId}"/></td>
			<td><c:out value="${org.orgName}"/></td>
			<td><c:out value="${org.orgDesc}"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
<div class="form-actions">
   <button type="button" class="btn <%=TABLE_COLOR%>" onclick="window.location.href='orgnew.jsp?objectName=Org&objectEvent=PreAdd&parentOrgId=<c:out value="${record.orgId}"/>'"><fmt:message key="Add"/></button>                              
</div>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>