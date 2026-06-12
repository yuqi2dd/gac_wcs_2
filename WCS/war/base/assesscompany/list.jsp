<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<fmt:message key="ProcessInstance"/>";
</script>

<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
			<th><c:out value="${_hdr.showName}" /></th>
		</c:forEach>
			<th style="width:100px;">
		    <a class="btn blue" href="AssessCompanyCreate.jsp?objectName=AssessCompany&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
		    </th>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
		<c:forEach var="_hdr" items="${_fields}">
			<td>
				<c:if test="${_hdr.name=='modelTypeId' }"><c:out value="${modelTypeMap[_row[_hdr.name]].modeltypeName }"/></c:if>
				<c:if test="${_hdr.name!='modelTypeId' }">
				<c:out value="${_row[_hdr.name]}" />
				</c:if>
			</td>
		</c:forEach>
			<td>
			<std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
			<a href="view.jsp?objectName=AssessCompany&objectEvent=ViewDetail&acaId=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			<a href="update.jsp?objectName=AssessCompany&objectEvent=PreUpdate&acaId=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
			<a onclick="del();" href="list.jsp?objectName=AssessCompany&objectEvent=Remove&acaId=<c:out value="${_pkValue}"/>"><fmt:message key="delete" /></a>
			</td>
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