<%
 	String TABLE_COLOR= "green"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 	//customer
 	String[] icons = new String[]{"icon-home",
"icon-cogs",
"icon-gift",
"icon-bookmark-empty",
"icon-table",
"icon-sitemap",
"icon-leaf",
"icon-folder-open",
"icon-user",
"icon-th",
"icon-file-text",
"icon-map-marker",
"icon-bar-chart"};
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
</script>

<form name="form1" action="modeltypeview.jsp?objectName=ModelType&objectEvent=Add" method="post">
<table class="table table-striped">
   <tbody>
      <tr>
		<td><fmt:message key="ModelTypeID"/></td>
		<td>
			<span class="text-muted">
			<input type="text" name="modelTypeId" value="<c:out value="${record.modelTypeId}"/>"/>
			</span>
		</td>
	  </tr>
	  <tr>
		<td><fmt:message key="ModelTypeName"/></td>
		<td>
			<span class="text-muted">
			<input type="text" value="<c:out value="${record.modeltypeName}"/>" name="modeltypeName"/>
			</span>
		</td>
	  </tr>
	  <tr>
		<td><fmt:message key="isValid"/></td>
		<td>
			<span class="text-muted">
			<select name="isvalid">
				<option value="Y" <c:if test="${record.isvalid=='Y'}">selected="selected"</c:if>>Y</option>
				<option value="N" <c:if test="${record.isvalid=='N'}">selected="selected"</c:if>>N</option>
			</select>
			</span>
		</td>
	  </tr>
	  <tr>
		<td><fmt:message key="icon"/></td>
		<td>
			<span class="text-muted">
			<%for(int i=0;i<icons.length;i++){
			%>
			<input type="radio" <c:if test="${record.icon=='<%=icons[i] %>'}">checked="checked"</c:if> name="icon" value="<%=icons[i] %>"/><i class="<%=icons[i]%>"></i>
			<%} %>
			</span>
		</td>
	  </tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="submit" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='modeltypelist.jsp?objectName=ModelType&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>