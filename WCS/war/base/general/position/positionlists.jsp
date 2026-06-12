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
			<th><fmt:message key="positionId"/></th>
			<th><fmt:message key="positionName"/></th>
			<th><fmt:message key="positionDesc"/></th>
			
		</tr>
	</thead>
	<tbody>
		<tr>
			<td>
			<a href="positionview.jsp?objectName=Position&objectEvent=ViewDetail&positionId=<c:out value="${position.positionId}"/>"><fmt:message key="View" /></a>
			|
			<a href="positionupdate.jsp?objectName=Position&objectEvent=PreUpdate&positionId=<c:out value="${position.positionId}"/>"><fmt:message key="Edit" /></a>
			|
			<a onclick="del();" href="positionlists.jsp?objectName=Position&objectEvent=Remove&positionId=<c:out value="${position.positionId}"/>"><fmt:message key="delete" /></a>
			
			</td>
			<td><c:out value="${position.positionId}"/></td>
			<td><c:out value="${position.positionName}"/></td>
			<td><c:out value="${position.positionDesc}"/></td>
		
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
	<c:forEach var="positions" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td> 
				<a onclick="del();" href="positionlists.jsp?objectName=Position&objectEvent=Remove&positionId=<c:out value="${positions.positionId}"/>"><fmt:message key="delete" /></a>
			</td>
			<td><c:out value="${positions.positionId}"/></td>
			<td><c:out value="${positions.positionName}"/></td>
			<td><c:out value="${positions.positionDesc}"/></td>
		</tr>
	</c:forEach>
</tbody>
</table>
<div class="form-actions">
<button type="button" class="btn <%=TABLE_COLOR%>" onclick="window.location.href='positionnew.jsp?objectName=Position&objectEvent=PreAdd&orgId=<c:out value="${position.org.orgId}"/>&positionId=<c:out value="${position.positionId}"/>'"><fmt:message key="Add"/></button> 
  </div>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
<script language = "javascript"> 
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
   //location.reload();
</script>