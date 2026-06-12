<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="TaskCategoryPosition"/>";
 	function submitForm(){
 		var rules = {
 				  formName:'form1',
				  power:{minLength: 1,maxLength:3,type:"int"},
			  };
		validateForm(rules,"","");
 	}
</script>
<form name="form1" id="form1" action="categorypositionlist.jsp?objectName=CategoryPosition&objectEvent=Update"  method="post">
<input type="hidden" name="taskCategoryId" value="<c:out value="${taskCategoryId}"/>"/>
<input type="hidden" name="positionId" value="<c:out value="${tcp[0].id.positionId}"/>"/>
<table class="dataTable table-striped table-hover table-border">
	<tr>
	<td><fmt:message key="PositionId"/></td>
	<td>
	<c:out value="${tcp[2]}"/>
	</td>
	</tr>
	<tr>
	<td><fmt:message key="taskCategoryId"/></td>
	<td>
	<c:out value="${tcp[1]}"/>
	</td>
	</tr>
	<tr>
	<td><fmt:message key="power"/></td>
	<td>
	<input type="text"  name="power" id="power" value="<c:out value="${tcp[0].power}"/>">
	</td>
	</tr>
</tbody>
</table>
<div class="form-actions nobg fluid">   
	<button type="button" onclick="submitForm()" class="btn colors"><fmt:message key="Save"/></button>
   	<button type="button" onclick="window.location.href='categorypositionlist.jsp?objectName=CategoryPosition&objectEvent=Query&taskCategoryId=<c:out value="${taskCategoryId}"/>'" class="btn colors"><fmt:message key="Back"/></button>                              
</div>                              
</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
