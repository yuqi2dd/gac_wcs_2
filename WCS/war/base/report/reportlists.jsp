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
		      <a class="btn blue" href="reportnew.jsp?objectName=Report&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
		    </th>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
			<th><c:out value="${_hdr.showName}" /></th>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
			<std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
			<a href="reportview.jsp?objectName=Report&objectEvent=ViewDetail&reportNumber=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			|
			<a href="reportupdate.jsp?objectName=Report&objectEvent=PreUpdate&reportNumber=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
			|
			<a href="javascript:del('<c:out value="${_pkValue}"/>');"><fmt:message key="delete" /></a>
			</td>
		<c:forEach var="_hdr" items="${_fields}"  begin="0">
			<td>
			<%@ include file="/base/std/field_list_viewer.inc"%>
			</td>
		</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript"> 
function del(id){
if (confirm("Are you sure delete?")) {
	window.location = "<%=basePath%>base/report/reportlists.jsp?objectName=Report&objectEvent=Remove&reportNumber="+id;
}
  //reportlist.jsp?objectName=Report&objectEvent=Remove&reportNumber=
}
</script>

