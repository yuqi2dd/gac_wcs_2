<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
 		
 function submitform()
{		
		var rules = {
 				  formName:'form1',
 				  roleId:{minLength: 10,maxLength:10,type:"id"},
 				  roleName:{minLength:1,maxLength: 20,type:"string"},
 				  roleDesc:{minLength:0,maxLength: 30,type:"string"},
 				
			  };
		validateForm(rules,"workbench.entities.generated.Role","roleId");  
	
}
</script>

<form name="form1" id="form1" action="roleview.jsp?objectName=Role&objectEvent=Add" method="post">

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
   <button type="button" onclick="submitform();" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='rolelist.jsp?objectName=Role&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>