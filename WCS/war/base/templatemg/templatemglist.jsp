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
		     <a class="btn blue" href="templatemgnew.jsp?objectName=TemplateMG&objectEvent=PreAdd&contentType=<c:out value="${param.contentType}"/>"><span class="fa-plus"></span>New</a>
		    </th>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
	   		<c:choose>
	   			<c:when test="${contentType == '1004' && _hdr.name == 'disableFlag' }"><th></th></c:when>
	   			<c:otherwise><th><c:out value="${_hdr.showName}" /></th></c:otherwise>
	   		</c:choose>
			
		</c:forEach>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
			<std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
			<a href="templatemgview.jsp?objectName=TemplateMG&objectEvent=ViewDetail&contentTemplateId=<c:out value="${_pkValue}"/>&contentType=<c:out value="${param.contentType}"/>"><fmt:message key="View" /></a>
			|
			<a href="templatemgupdate.jsp?objectName=TemplateMG&objectEvent=PreUpdate&contentTemplateId=<c:out value="${_pkValue}"/>&contentType=<c:out value="${param.contentType}"/>"><fmt:message key="Edit" /></a>
			|
			<a onclick="del();" href="templatemglist.jsp?objectName=TemplateMG&objectEvent=Remove&contentTemplateId=<c:out value="${_pkValue}"/>"><fmt:message key="delete" /></a>
			
			</td>
		<c:forEach var="_hdr" items="${_fields}">
			<td NOWRAP="true">
				<c:choose>
	   			<c:when test="${contentType == '1004' && _hdr.name == 'disableFlag' }"></c:when>
	   			<c:otherwise><c:out value="${_row[_hdr.name]}" /></c:otherwise>
	   		</c:choose>
				
			</td>
		</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>


<script language = "javascript"> 
function del(){
if (!confirm("<fmt:message key="isDelete"/>")) {
            window.event.returnValue = false;
        }
}
</script>