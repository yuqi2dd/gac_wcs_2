
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
</script>

<table class="dataTable table-border">
	<tbody>
		<tr>
			<td><c:out value="${record.positionId}"/></td>
			<td><c:out value="${record.positionName}"/></td>
			<td><c:out value="${record.positionNameEn}"/></td>
			<td><c:out value="${record.positionDesc}"/></td>
			<td><a href="positionupdate.jsp?objectName=Position&objectEvent=PreUpdate&positionId=<c:out value="${record.positionId}"/>"><fmt:message key="Edit" /></a></td>
			<td><a href="positiondetail.jsp?objectName=Position&objectEvent=PreUpdate&positionId=<c:out value="${record.positionId}"/>"><fmt:message key="View" /></a></td>
		</tr>
	</tbody>
</table>
<br/>
<table class="dataTable table-striped table-hover">
	<thead>
		<tr><th colspan="5" ><fmt:message key="childrenPositions"/></th></tr>
		<tr>
			<th><fmt:message key="PositionId"/></th>
			<th><fmt:message key="PositionName"/></th>
			<th><fmt:message key="PositionNameEn"/></th>
			<th><fmt:message key="PositionDescription"/></th>
			<th>#</th>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="org" items="${subPositionList}" varStatus="vt">
		<tr>
			<td><c:out value="${org.positionId}"/></td>
			<td><c:out value="${org.positionName}"/></td>
			<td><c:out value="${org.positionNameEn}"/></td>
			<td><c:out value="${org.positionDesc}"/></td>
			<td>
				<a  href="javascript:del('<c:out value="${org.positionId}"/>')" ><fmt:message key="delete" /></a>
			</td>
		</tr>
	</c:forEach>
</tbody>
</table>
<div class="form-actions">
   <button type="button" class="btn blue" onclick="window.location.href='positionnew.jsp?objectName=Position&objectEvent=PreAdd&orgId=<c:out value="${record.org.orgId}"/>&positionId=<c:out value="${record.positionId}"/>'"><fmt:message key="Add"/></button>                              
</div>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script language = "javascript"> 
function del(id){
	if(confirm("<fmt:message key="isDelete"/>")){
			var url = "<%=basePath%>base/ajaxpage.jsp?objectName=Position&objectEvent=RemovePosition&positionId="+id;
			$.get(url, function(result){
			result   =   result.replace(/\s+/g,"");
			if(result == "Y"){
				alert("<fmt:message key="hasChindePosition"/>");
			}
			else if(result == "N"){
				parent.location="uptreebeanfromlist.jsp?objectName=TreeFromList&objectEvent=OrgPositonTree&org=TFS01CD000";
			}
		});
	} 
}
</script>