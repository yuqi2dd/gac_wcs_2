<%@ include file="/basepage/module/datalist_header.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<script>
	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="WriteoffEntry"/>";
</script>
<script>


	</script>

<body>
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		    <th>
		     	<fmt:message key="Operation"/>
		    </th>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
	    	<c:if test="${_hdr.name != 'caseId' && _hdr.name != 'CMSREMARK' && _hdr.name != 'loanClassificationDsc' && _hdr.name != 'residuePrincipalAmt' }" >
				<th><c:out value="${_hdr.showName}" /></th>
			</c:if>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<c:forEach var="_hdr" items="${_fields}">
				<c:if test="${_hdr.name == 'caseId' }" >
					<c:set var="caseId" value="${_row[_hdr.name]}" />
				</c:if>
			</c:forEach>
			<td>
				<a href="repayEntryList.jsp?objectName=Case&objectEvent=ViewWriteoffinfo&caseId=<c:out value="${caseId}"/>&isCaseView=1"><fmt:message key="view"/></a>
			</td>
		<c:forEach var="_hdr" items="${_fields}">
			<c:if test="${_hdr.name != 'caseId' && _hdr.name != 'CMSREMARK' && _hdr.name != 'loanClassificationDsc' && _hdr.name != 'residuePrincipalAmt'}" >
				<td NOWRAP="true">
					<c:out value="${_row[_hdr.name]}" />
				</td>
			</c:if>
		</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
</body>
</html>