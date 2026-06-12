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
<table class="dataTable table-border">
   <tbody>
<c:forEach items="${thisObj.dsMeta.visibleViewableFields}" var="field">
      <tr>
      	<c:choose> 
      		<c:when test="${contentType == '1004' && field.name == 'disableFlag' }">
      		<td  />
      		</c:when>
      		<c:otherwise><td class="tdTitle"><c:out value="${field.showName}" /></td></c:otherwise>
      	</c:choose>
		<td>
			<c:choose> 
      		<c:when test="${contentType == '1004' && field.name == 'disableFlag' }">
      		<span ></span>
      		</c:when>
      		<c:otherwise>
      		<span class="text-muted" id="<c:out value='${field.name}' />">
			<c:out value="${record[field.name]}"/>
			</span></c:otherwise>
      	</c:choose>
			
		</td>
	</tr>
</c:forEach>
   </tbody>
</table>
<div class="form-actions">
   <button type="submit" onclick="window.location.href='templatemgupdate.jsp?objectName=TemplateMG&objectEvent=PreUpdate&contentTemplateId=<c:out value="${pkValue}"/>&contentType=<c:out value="${param.contentType}"/>'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Edit"/></button>
   <button type="button" onclick="window.location.href='templatemglist.jsp?objectName=TemplateMG&objectEvent=Query&contentType=<c:out value="${param.contentType}"/>'" class="btn default"><fmt:message key="Back"/></button>                              
              
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>