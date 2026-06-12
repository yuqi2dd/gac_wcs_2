<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
 	
</script>
<c:set var="pkValue" value="${record[thisObj.dsMeta.pkField]}" />
<table class="dataTable table-border" style="width: 740px;">
   <tbody>
<c:forEach items="${thisObj.dsMeta.visibleViewableFields}" var="field">
      <tr>
		<td style="width: 340px;" class="tdTitle"><c:out value="${field.showName}" /></td>
		<td style="width: 400px;">
			<span class="text-muted" id="<c:out value='${field.name}' />">
			<c:out value="${record[field.name]}"/>
			</span>
		</td>
	</tr>
</c:forEach>
   </tbody>
</table>
<div class="form-actions">
   <button type="submit" onclick="window.location.href='dealerupdate.jsp?objectName=Dealer&objectEvent=PreUpdate&id=<c:out value="${pkValue}"/>'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Edit"/></button>
   <button type="button" onclick="window.location.href='dealerlist.jsp?objectName=Dealer&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>