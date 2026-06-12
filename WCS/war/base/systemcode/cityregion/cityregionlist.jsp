
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
</script>

<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
		    <th>
		      <a class="btn blue" href="cityregionnew.jsp?objectName=CityRegion&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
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
			<a href="cityregionview.jsp?objectName=CityRegion&objectEvent=ViewDetail&regionCode=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			|
			<a href="cityregionupdate.jsp?objectName=CityRegion&objectEvent=PreUpdate&regionCode=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
			|
			<a onclick="del();" href="cityregionlist.jsp?objectName=CityRegion&objectEvent=Remove&regionCode=<c:out value="${_pkValue}"/>"><fmt:message key="delete" /></a>
			</td>
		<c:forEach var="_hdr" items="${_fields}">
			<td NOWRAP="true">
				<c:out value="${_row[_hdr.name]}" />
			</td>
		</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>

<script language = "javascript"> 
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
</script>

