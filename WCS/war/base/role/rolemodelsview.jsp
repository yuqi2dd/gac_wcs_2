<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:Model:${role.roleId}" />";
</script>
<c:set var="pkValue" value="${role.roleId}" />

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			<th >
			
			</th>
			<th><fmt:message key="ModelID"/></th>
			<th><fmt:message key="ModelName"/></th>
			<th><fmt:message key="modelNameEng"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="model" items="${role.models}" varStatus="vt">
		<tr>
			<td></td>
			<td>
				<c:out value="${model.modelId}" />
			</td>
			<td>
				<c:out value="${model.modelName}" />
			</td>
			<td>
				<c:out value="${model.modelNameEng}" />
			</td>
		</tr>
	</c:forEach>
</tbody>
</table>
	<div class="form-actions">
   <button type="button" onclick="window.location.href='rolemodelsupdate.jsp?objectName=Role&%24ops=c&objectEvent=PreSetMapping&roleId=<c:out value="${pkValue}"/>'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Update"/></button>
			
			<button type="button" onclick="window.location.href='roleview.jsp?objectName=Role&objectEvent=ViewDetail&roleId=<c:out value="${pkValue}"/>'" class="btn default"><fmt:message key="Back"/></button>  
			</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>