<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
 	
 	function submitForm(){
 		var rules = {
 				  formName:'form1',
				  reportTypeId:{minLength: 4,maxLength:4,type:"id"},
				  reportTypeName:{minLength:1,type:"string"},
				  rpHtmlpxPath:{minLength:1,type:"string"},
				  rpTemplatePath:{minLength:1,type:"string"}
			  };
		validateForm(rules,"workbench.entities.generated.ReportType","reportTypeId");
 	}
</script>

<form name="form1" id="form1" action="reporttypeview.jsp?objectName=ReportType&objectEvent=Add" method="post">

<table class="dataTable table-border">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.visibleAddableFields}" var="field">
      <tr>
		<td class="tdTitle"><c:out value="${field.showName}" /></td>
		<td>
			<span class="text-muted">
			<%@ include file="/base/std/field_inputor.inc" %>
			</span>
		</td>
	  </tr>
	</c:forEach>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitForm()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='reporttypelist.jsp?objectName=ReportType&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>