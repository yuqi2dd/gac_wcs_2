<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="FieldCity"/>";
</script>
<form name="form1" id="form1" enctype="multipart/form-data" action="" method="post">
<table class="dataTable table-striped table-hover table-border">
<c:set var="row" value="${fc}" />
	<tr>
	<td><fmt:message key="PositionId"/></td>
	<td>
	<c:out value="${row['POSID']}"/>
	</td>
	</tr>
	<tr>
	<td><fmt:message key="cityCode"/></td>
	<td>
	<c:out value="${cityCode}"/>
	</td>
	</tr>
	<tr>
	<td><fmt:message key="power"/></td>
	<td>
	<input type="text"  name="power" id="power" value="<c:out value="${row['POWER']}"/>">
	</td>
	</tr>
</tbody>
</table>
<div class="form-actions nobg fluid">   
	<button type="button" onclick="save()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   	<button type="button" onclick="window.location.href='fieldcitylist.jsp?objectName=FieldCity&objectEvent=QueryController&cityCode=<c:out value="${cityCode}"/>'" class="btn default"><fmt:message key="Back"/></button>                              
</div>                              
</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script>
function save(){
	var formaction='fieldcitylist.jsp?objectName=FieldCity&objectEvent=UpdateController';
	var power=document.form1.power.value;
	form1.action = formaction + "&cityCode=<c:out value="${cityCode}"/>"+"&power="+power+"&positionId=<c:out value="${row['POSID']}"/>";
	var rules = {
 				  formName:'form1',
				  power:{minLength: 1,maxLength:3,type:"int"},
	 };
	validateForm(rules,"","");
}
</script>