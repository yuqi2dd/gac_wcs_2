<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
 	
</script>

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		    <th style="width: 120px">
		     <a class="btn blue" href="accEventCodenew.jsp?objectName=AccountEventCode&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
		    
		    </th>
	        <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	        <c:forEach var="_hdr" items="${_fields}">
			<th align="center"><c:out value="${_hdr.showName}" /></th>
		    </c:forEach>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	
		<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt1">
		<tr>
			<td>
			<std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
			<a href="accEventCodeviews.jsp?objectName=AccountEventCode&objectEvent=ViewDetail&eventKey=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			|
			<a href="accEventCodeupdate.jsp?objectName=AccountEventCode&objectEvent=PreUpdate&eventKey=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
			|
			<a onclick="del();"  href="accEventCodelists.jsp?objectName=AccountEventCode&objectEvent=Remove&eventKey=<c:out value="${_pkValue}"/>"><fmt:message key="delete" /></a>
			
			
			</td>
			<c:forEach var="_hdr" items="${_fields}">
			<td><div title="<c:out value="${_row[_hdr.name]}" />" <c:if test="${_hdr.name=='mainEventDec'||_hdr.name=='subEventDec'||_hdr.name=='amountDec'}">style="width:150px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"</c:if>>
				<c:out value="${_row[_hdr.name]}" />
				</div>
			</td>
		</c:forEach>
			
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




