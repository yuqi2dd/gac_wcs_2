<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
 	
 	
</script>

<table class="dataTable table-striped table-hover table-border " style="">
	<thead style="" align="center">
		<tr style="" align="center">
		    <th style="width: 100px">
<!-- 		     <a class="btn blue" href="dealernew.jsp?objectName=Dealer&objectEvent=PreAdd"><span class="fa-plus"></span>New</a> -->
		    </th>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}" varStatus="vs">
			
			<c:choose>
				<c:when test="${vs.count == 1}">
					<th style="width: 100px;"><c:out value="${_hdr.showName}" /></th>
				</c:when>
				
				<c:when test="${vs.count == 3}">
					<th style="width: 120px;"><c:out value="${_hdr.showName}" /></th>
				</c:when>
				
				<c:when test="${vs.count == 7 || vs.count == 8 || vs.count == 9}"><!-- Name -->
					<th style="width: 55px;"><c:out value="${_hdr.showName}" /></th>
				</c:when>
				
				
				<c:when test="${vs.count == 5 || vs.count == 10 || vs.count == 11 || vs.count == 12}"><!-- Phone -->
					<th style="width: 50px;"><c:out value="${_hdr.showName}" /></th>
				</c:when>
				
				<c:when test="${vs.count == 13}"><!-- IsModify -->
					<th style="width: 30px;"><c:out value="${_hdr.showName}" /></th>
				</c:when>
				
				<c:otherwise>
					<th style="width: 80px;"><c:out value="${_hdr.showName}" /></th>
				</c:otherwise>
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
			<a href="dealerview.jsp?objectName=Dealer&objectEvent=ViewDetail&id=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			|<a href="dealerupdate.jsp?objectName=Dealer&objectEvent=PreUpdate&id=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
<!-- 			|<a onclick="del();" href="dealerlist.jsp?objectName=Dealer&objectEvent=Remove&id=<c:out value="${_pkValue}"/>"><fmt:message key="delete" /></a> -->
			
			</td>
			<c:forEach var="_hdr" items="${_fields}" varStatus="vs">
				<td>
					
					<c:choose>
						<c:when test="${vs.count == 1}">
							<div title="<c:out value="${_row[_hdr.name]}" />" align="center" style="width:100px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" >
						</c:when>
						
						<c:when test="${vs.count == 3}">
							<div title="<c:out value="${_row[_hdr.name]}" />" align="center" style="width:120px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" >
						</c:when>
						
						<c:when test="${vs.count == 7 || vs.count == 8 || vs.count == 9}"><!-- Name -->
							<div title="<c:out value="${_row[_hdr.name]}" />" align="center" style="width:55px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" >
						</c:when>
						
						<c:when test="${vs.count == 5 || vs.count == 10 || vs.count == 11 || vs.count == 12}"><!-- Phone -->
							<div title="<c:out value="${_row[_hdr.name]}" />" align="center" style="width:60px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" >
						</c:when>
						
						<c:when test="${vs.count == 13}"><!-- IsModify -->
							<div title="<c:out value="${_row[_hdr.name]}" />" align="center" style="width:20px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" >
						</c:when>
						
						<c:otherwise>
							<div title="<c:out value="${_row[_hdr.name]}" />" align="center" style="width:80px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" >
						</c:otherwise>
					</c:choose>
					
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


