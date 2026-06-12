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
		      <a class="btn blue" href="noticenew.jsp?objectName=Notice&objectEvent=PreAdd&operation=publish"><span class="fa-plus"></span>New</a>
		    </th>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
			<th><c:out value="${_hdr.showName}" /></th>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${noticeList}" varStatus="vt">
		<tr>
			<td>
			<std:urlencode var="_pkValue" value="${_row['NOTICE_ID']}" />
			<a href="noticeview.jsp?objectName=Notice&objectEvent=ViewDetail&noticeId=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			<c:if test="${userId == _row['CREATE_USER']}" >
			|
			<a href="noticeupdate.jsp?objectName=Notice&objectEvent=PreUpdate&noticeId=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
			|
			<a onclick="del();" href="noticelist.jsp?objectName=Notice&objectEvent=Remove&noticeId=<c:out value="${_pkValue}"/>"><fmt:message key="delete" /></a>
			</c:if>
			</td>
			<td NOWRAP="true"><c:out value="${_row['TITLE']}" /></td>
			<td>
				<div style="width:150px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
					<c:out value="${_row['BODY']}" />
				</div>
			</td>
			<td NOWRAP="true"><c:out value="${_row['CREATE_USER']}" /></td>
			<td NOWRAP="true"><fmt:formatDate value="${_row['CREATE_DATETIME']}" type="both" pattern="yyyy-MM-dd HH:mm" /></td>
			<td NOWRAP="true"><c:out value="${_row['MODIFY_USER']}" /></td>
			<td NOWRAP="true"><fmt:formatDate value="${_row['MODIFY_DATETIME']}" type="both" pattern="yyyy-MM-dd HH:mm"/></td>
			<td NOWRAP="true"><fmt:formatDate value="${_row['INVALID_DATE']}" type="date"  /></td>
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

