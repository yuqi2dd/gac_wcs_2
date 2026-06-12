<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="controllerCity"/>:<c:out value="${city['NAME']}"/>";
</script>
<form name="form1" id="form1" enctype="multipart/form-data" action="" method="post">
<table class="dataTable table-striped table-hover table-border">
	<tr>
	<td><fmt:message key="PositionId"/></td>
	<td>
	<select id="positionId" name="positionName" >
				<c:forEach items="${plist}" var="row">
				<option value="<c:out value="${row.positionId}"/>">
				<c:out value="${row.positionName}"/>
				</option>
				</c:forEach>
			</select>
	</td>
	</tr>
	<tr>
	<td><fmt:message key="cityName"/></td>
	<td>
	<c:out value="${cityName['NAME']}"/>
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
	<button type="button" onclick="save()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   	<button type="button" onclick="window.location.href='fieldcitylist.jsp?objectName=FieldCity&objectEvent=QueryController&cityCode=<c:out value="${cityCode}"/>'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script>
function save(){
	var formaction='fieldcitylist.jsp?objectName=FieldCity&objectEvent=AddController';
	var positionId=document.getElementById("positionId").value;
	var power=document.form1.power.value;
	form1.action = formaction + "&cityCode=<c:out value="${cityCode}"/>"+"&positionId="+positionId+"&power="+power;
	var rules = {
 				  formName:'form1',
				  power:{minLength: 1,maxLength:3,type:"int"},
	 };
	validateForm(rules,"","");
}
</script>