<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
</script>
<c:set var="currUser" value="${currUser}" />
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
			<th><c:out value="${_hdr.showName}" /></th>
		</c:forEach>
			<th style="width:100px;">
		    <a class="btn blue" href="agentcommissionnew.jsp?objectName=AgentCommission&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
		    </th>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
		<c:forEach var="_hdr" items="${_fields}">
			<td>
			<%@ include file="/base/std/field_list_viewer.inc"%>
			</td>
		</c:forEach>
			<td>
			<a href="<%=basePath %>base/blank.jsp?atmtId=<c:out value="${_row['seq']}"/>&objectName=AgentCommission&objectEvent=Download" target="blank" >      
			<fmt:message key="downLoad" /></a>
			|
			<c:if test="${currUser == _row['createUser']}">
			<a href="<%=basePath %>collection/agentcommission/agentcommissionlist.jsp?atmtId=<c:out value="${_row['seq']}"/>&objectName=AgentCommission&objectEvent=Delete" onclick="return window.confirm('<fmt:message key="Attachment.Delete.ConfirmMsg" />');">      
			<fmt:message key="delete" /></a>
			</c:if>
			</td>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>