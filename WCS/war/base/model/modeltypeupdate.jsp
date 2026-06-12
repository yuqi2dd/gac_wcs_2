<%
 	String TABLE_COLOR= "green"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 	//customer
 	String[] icons = new String[]{"fa-th-large",
"fa-cogs",
"fa-gift",
"fa-bookmark-o",
"fa-table",
"fa-sitemap",
"fa-qrcode",
"fa-folder-open",
"fa-user",
"fa-th",
"fa-file-text",
"fa-map-marker",
"fa-filter",
"fa-key"
};
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
</script>

<form name="form1" action="modeltypeview.jsp?objectName=ModelType&objectEvent=Update" method="post">
<table class="dataTable table-border">
   <tbody>
      <tr>
		<td class="tdTitle" style="width:160px;"><fmt:message key="ModelTypeID"/></td>
		<td>
			<c:out value="${record.modelTypeId}"/>
			<input type="hidden" name="modelTypeId" value="<c:out value="${record.modelTypeId}"/>"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="ModelTypeName"/></td>
		<td>
			<input type="text" value="<c:out value="${record.modeltypeName}"/>" name="modeltypeName"/>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="isValid"/></td>
		<td>
			<select name="isvalid">
				<option value="Y" <c:if test="${record.isvalid=='Y'}">selected="selected"</c:if>>Y</option>
				<option value="N" <c:if test="${record.isvalid=='N'}">selected="selected"</c:if>>N</option>
			</select>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="icon"/></td>
		<td>
			<%for(int i=0;i<icons.length;i++){
			%>
			<input type="radio" <c:if test="${record.icon=='<%=icons[i] %>'}">checked="checked"</c:if> name="icon" value="<%=icons[i] %>"/><span class="<%=icons[i]%>"></span>
			<%} %>
		</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="tm.sort"/></td>
		<td>
			<input type="text" value="<c:out value="${record.sort}"/>" name="sort"/>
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