<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="TaskCategoryPosition"/>";
 	function submitForm(){
 		var formaction='categorypositionlist.jsp?objectName=CategoryPosition&objectEvent=Add';
		var positionId=document.getElementById("positionId").value;
		var power=document.form1.power.value;
		
		form1.action = formaction + "&taskCategoryId=<c:out value="${taskCategoryId}"/>"+"&positionId="+positionId+"&power="+power;
		
 		var rules = {
 				  formName:'form1',
				  power:{minLength: 1,maxLength:3,type:"int"},
			  };
		validateForm(rules,"","");
 	}
</script>
<form name="form1" id="form1" action="categorypositionlist.jsp?objectName=CategoryPosition&objectEvent=Update"  method="post">
<table class="dataTable table-striped table-hover table-border">
	<tr>
	<td><fmt:message key="taskCategoryId"/></td>
	<td>
	<c:out value="${taskCategory.taskCategoryNameCn}"/>
	</td>
	</tr>
	<tr>
	<td><fmt:message key="PositionId"/></td>
	<td>
	<select id="positionId" name="positionId" >
				<c:forEach items="${plist}" var="row">
				<option value="<c:out value="${row.positionId}"/>">
				<c:out value="${row.positionName}"/>
				</option>
				</c:forEach>
			</select>
	</td>
	</tr>
	<tr>
	<td><fmt:message key="power"/></td>
	<td>
	<input type="text"  name="power" id="power" >
	</td>
	</tr>
</tbody>
</table>
<div class="form-actions nobg fluid">   
	<button type="button" onclick="submitForm()()" class="btn colors"><fmt:message key="Save"/></button>
   	<button type="button" onclick="window.location.href='categorypositionlist.jsp?objectName=CategoryPosition&objectEvent=Query&taskCategoryId=<c:out value="${taskCategoryId}"/>'" class="btn colors"><fmt:message key="Back"/></button>                              
</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
