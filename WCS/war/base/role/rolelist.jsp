<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
	function exportAuth_forRole(){
		var url = "<%=basePath%>base/blank.jsp?objectName=Role&objectEvent=ExportAuth_forRole";
		window.open(url);
	}
	function exportAuth_forPosition(){
		var url = "<%=basePath%>base/blank.jsp?objectName=Role&objectEvent=ExportAuth_forPosition";
		window.open(url);
	}
</script>

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		     <th>
		      <a class="btn blue" href="rolenew.jsp?objectName=Role&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
				 <%--<input type="button" id="exportForRole" class="btn btnSmall colors" value="exportAuthForRole" onclick="exportAuth_forRole()"/>  临时用于导出权限 wusj 2024-06
				 <input type="button" id="exportForPosition" class="btn btnSmall colors" value="exportAuthForPosition" onclick="exportAuth_forPosition()"/>--%>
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
			<a href="roleview.jsp?objectName=Role&objectEvent=ViewDetail&roleId=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			|
			<a href="roleupdate.jsp?objectName=Role&objectEvent=PreUpdate&roleId=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
			|
			<a onclick="del();" href="rolelist.jsp?objectName=Role&objectEvent=RemoveRole&roleId=<c:out value="${_pkValue}"/>"><fmt:message key="delete" /></a>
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
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
</script>