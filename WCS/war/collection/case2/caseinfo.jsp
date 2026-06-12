<%
 	String TABLE_COLOR= "mix"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
</script>

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		    <th>
		    <a class="btn blue" href="modelnew.jsp?objectName=Model&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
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
			<a href="modelview.jsp?objectName=Model&objectEvent=ViewDetail&modelId=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			|
			<a href="modelupdate.jsp?objectName=Model&objectEvent=PreUpdate&modelId=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
			</td>
		<c:forEach var="_hdr" items="${_fields}">
			<td>
				<c:out value="${_row[_hdr.name]}" />
			</td>
		</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>