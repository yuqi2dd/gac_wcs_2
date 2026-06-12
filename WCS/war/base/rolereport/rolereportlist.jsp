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
		    <th>
		      <a class="btn blue" href="rolereportnew.jsp?objectName=RoleReport&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
		    </th>
	    	<th><fmt:message key="Role" /></th>
	    	<th><fmt:message key="ReportCategory" /></th>
	    	<th><fmt:message key="reportType" /></th>
	    	<th><fmt:message key="reportName" /></th>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
			<std:urlencode var="_pkValue" value="${_row[0]}" />
			<a href="rolereportview.jsp?objectName=RoleReport&objectEvent=ViewDetail&id=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			|
			<a href="rolereportupdate.jsp?objectName=RoleReport&objectEvent=PreUpdate&id=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
			|
			<a onclick="del();" href="rolereportlist.jsp?objectName=RoleReport&objectEvent=Remove&id=<c:out value="${_pkValue}"/>"><fmt:message key="delete" /></a>
			</td>
			<td><c:out value="${_row[1]}"/></td>
			<td><c:out value="${_row[2]}"/></td>
			<td><c:out value="${_row[3]}"/></td>
			<td><c:out value="${_row[4]}"/></td>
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

