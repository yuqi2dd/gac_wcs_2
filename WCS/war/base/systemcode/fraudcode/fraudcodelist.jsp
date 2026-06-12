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
		      <a class="btn blue" href="fraudcodenew.jsp?objectName=FraudFlag&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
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
			<a href="fraudcodeview.jsp?objectName=FraudFlag&objectEvent=ViewDetail&fraudId=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			|
			<a href="fraudcodeupdate.jsp?objectName=FraudFlag&objectEvent=PreUpdate&fraudId=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
			|
			<a onclick="del('<c:out value="${_pkValue}"/>');" href="#"><fmt:message key="delete" /></a>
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
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript"> 

function del(fraudId){
//alert(!confirm("Are you sure delete?"));
//return ;
if (confirm("<fmt:message key="isDelete"/>")) {
			var url="fraudcodelist.jsp?objectName=FraudFlag&objectEvent=Remove&fraudId="+fraudId;
            window.location.href=url ;
        }
  
}
</script>

