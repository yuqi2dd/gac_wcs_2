<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:User:${position.positionId}" />";
 	function submitForm(){
 	var rules = {
 				  formName:'form1',
				  power:{minLength:0,maxLength:10,type:"int"},
	};
	/* validateForm(rules,"workbench.entities.generated.UserPosition","id"); */
	validateForm(rules,"","");
	}
</script>

<form name="form1" id="form1"  action="userpositionlist.jsp?objectName=Position&objectEvent=UpdateUserPos&userId=<c:out value="${userId}"/>&positionId=<c:out value="${positionId}"/>" method="post">
<table class="dataTable table-striped table-hover">
	<tr>
	<td><fmt:message key="PositionId"/></td>
	<td>
	<c:out value="${positionId}"/>
	</td>
	</tr>
	<tr>
	<td><fmt:message key="UserID"/></td>
	<td>
	<c:out value="${userId}"/>
	</td>
	</tr>
	<td><fmt:message key="power"/></td>
	<td>
	<input type="text"  name="power" id="power" value="<c:out value="${power}"/>" maxlength="10"/>
	</td>
	</tr>
</tbody>
</table>
<div class="form-actions">
<button type="button" onclick="submitForm()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
<button type="button" onclick="window.location.href='userpositionlist.jsp?objectName=Position&objectEvent=ViewUser&positionId=<c:out value="${positionId}"/>'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
