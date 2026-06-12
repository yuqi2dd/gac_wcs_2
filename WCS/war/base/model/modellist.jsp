<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
</script>

<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
			<th><c:out value="${_hdr.showName}" /></th>
		</c:forEach>
			<th>#</th>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
		<c:forEach var="_hdr" items="${_fields}">
			<td><div title="<c:out value="${_row[_hdr.name]}" />" <c:if test="${_hdr.name=='modelUrl'}">style="width:320px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"</c:if>>
				<c:if test="${_hdr.name=='modelTypeId' }"><c:out value="${modelTypeMap[_row[_hdr.name]].modeltypeName }"/></c:if>
				<c:if test="${_hdr.name!='modelTypeId' }">
				<c:out value="${_row[_hdr.name]}" />
				</c:if></div>
			</td>
		</c:forEach>
			<td>
			<std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
			<a href="modelview.jsp?objectName=Model&objectEvent=ViewDetail&modelId=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			|
			<a href="modelupdate.jsp?objectName=Model&objectEvent=PreUpdate&modelId=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
			</td>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>