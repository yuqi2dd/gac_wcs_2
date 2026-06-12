<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
</script>
<c:set var="pkValue" value="${record[thisObj.dsMeta.pkField]}" />
<table class="dataTable table-border">
   <tbody>
<c:forEach items="${thisObj.dsMeta.visibleViewableFields}" var="field">
      <tr>
		<td class="tdTitle"><c:out value="${field.showName}" /></td>
		<td>
			<span class="text-muted" id="<c:out value='${field.name}' />">
			<c:out value="${record[field.name]}"/>
			</span>
		</td>
	</tr>
</c:forEach>
   </tbody>
</table>
<div class="form-actions">
   <button type="submit" onclick="window.location.href='cityinfoupdate.jsp?objectName=CityInfo&objectEvent=PreUpdate&cityCode=<c:out value="${pkValue}"/>'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Edit"/></button>
   <button type="button" onclick="window.location.href='cityinfolist.jsp?objectName=CityInfo&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>