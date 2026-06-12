<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="addOutsourceCity"/>";
</script>
<form name="form1"  action="list.jsp?objectName=OutsourceCity&objectEvent=Update" method="post" id="form1">
<input type="hidden" name="cityCode" value="<c:out value="${cityCode}"/>"/>
<input type="hidden" name="positionId" value="<c:out value="${osc['POSID']}"/>"/>

<table class="dataTable table-striped table-hover table-border">
<c:set var="row" value="${osc}" />
	<tr>
		<td><fmt:message key="PositionId"/></td>
		<td><c:out value="${row['POSID']}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="cityCode"/></td>
		<td><c:out value="${cityCode}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="powerOne"/></td>
		<td><input type="text"  name="powerOne" id="powerOne" value="<c:out value="${row['ONE']}"/>"></td>
	</tr>
	<tr>
		<td><fmt:message key="powerTwo"/></td>
		<td><input type="text"  name="powerTwo" id="powerTwo" value="<c:out value="${row['TWO']}"/>"></td>
	</tr>
	<tr>
		<td><fmt:message key="powerThr"/></td>
		<td><input type="text"  name="powerThr" id="powerThr" value="<c:out value="${row['THR']}"/>"></td>
	</tr>
	<tr>
		<td><fmt:message key="powerFour"/></td>
		<td><input type="text"  name="powerFour" id="powerFour" value="<c:out value="${row['FOUR']}"/>"></td>
	</tr>
	<tr>
		<td><fmt:message key="powerFive"/></td>
		<td><input type="text"  name="powerFive" id="powerFive" value="<c:out value="${row['FIVE']}"/>"></td>
	</tr>
	<tr>
		<td><fmt:message key="powerSix"/></td>
		<td><input type="text"  name="powerSix" id="powerSix" value="<c:out value="${row['SIX']}"/>"></td>
	</tr>
	<tr>
		<td><fmt:message key="powerSeven"/></td>
		<td><input type="text"  name="powerSeven" id="powerSeven" value="<c:out value="${row['SEVEN']}"/>"></td>
	</tr>
	<tr>
		<td><fmt:message key="powerEight"/></td>
		<td><input type="text"  name="powerEight" id="powerEight" value="<c:out value="${row['EIGHT']}"/>"></td>
	</tr>
	
</tbody>
</table>
<div class="form-actions nobg fluid">   
	<button type="button" onclick="save()" class="btn colors"><fmt:message key="Save"/></button>
   	<button type="button" onclick="window.location.href='list.jsp?objectName=OutsourceCity&objectEvent=Query&cityCode=<c:out value="${cityCode}"/>'" class="btn colors"><fmt:message key="Back"/></button>                              
</div>                              
</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script>
function save(){
		
	var rules = {
			formName:'form1',
  			powerOne:{minLength:1,maxLength:5,type:"int"},
  			powerTwo:{minLength:1,maxLength:5,type:"int"},
			powerThr:{minLength:1,maxLength:5,type:"int"},
			powerFour:{minLength:1,maxLength:5,type:"int"},
			powerFive:{minLength:1,maxLength:5,type:"int"},
			powerSix:{minLength:1,maxLength:5,type:"int"},
			powerSeven:{minLength:1,maxLength:5,type:"int"},
			powerEight:{minLength:1,maxLength:5,type:"int"}
  		};
  		
		validateForm(rules);
}
</script>